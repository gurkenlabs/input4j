package de.gurkenlabs.input4j.foreign.macos.iokit;

import de.gurkenlabs.input4j.AbstractInputDevicePlugin;
import de.gurkenlabs.input4j.BatteryInfo;
import de.gurkenlabs.input4j.BatteryType;
import de.gurkenlabs.input4j.ControllerDatabase;
import de.gurkenlabs.input4j.InputComponent;
import de.gurkenlabs.input4j.InputDevice;
import de.gurkenlabs.input4j.components.Axis;

import java.awt.Frame;
import java.lang.foreign.Arena;
import java.lang.foreign.FunctionDescriptor;
import java.lang.foreign.Linker;
import java.lang.foreign.MemorySegment;
import java.lang.invoke.MethodHandle;
import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.Collection;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import java.util.logging.Level;


import static java.lang.foreign.ValueLayout.ADDRESS;
import static java.lang.foreign.ValueLayout.JAVA_BYTE;
import static java.lang.foreign.ValueLayout.JAVA_INT;

/**
 * Plugin for managing IOHID devices on macOS.
 * This class handles the initialization, polling, and closing of IOHID devices.
 *
 * <p>IOHID (Input/Output Human Interface Device) is a framework in macOS that provides
 * support for communication with human interface devices such as keyboards, mice, game controllers,
 * and other input devices. This plugin leverages the IOHID framework to manage these devices.</p>
 *
 * <p>The class performs the following key functions:</p>
 * <ul>
 *   <li><b>Initialization:</b> Initializes the HID manager and retrieves the list of supported HID devices.</li>
 *   <li><b>Polling:</b> Polls the HID devices to read their current state and input values.</li>
 *   <li><b>Closing:</b> Properly closes the HID manager and releases resources when the plugin is no longer needed.</li>
 * </ul>
 */
public class IOKitPlugin extends AbstractInputDevicePlugin {
  private final Map<String, IOHIDDevice> nativeDevices = new ConcurrentHashMap<>();
  /**
   * Cookie-based reverse index used by {@link #hidInputValueCallback} to
   * resolve an incoming {@code IOHIDValue} to the {@link IOHIDElement} that
   * produced it. The outer key is the {@code IOHIDDeviceRef} address; the
   * inner key is the element's {@code IOHIDElementGetCookie} value. The
   * cookie is unique within a device, so this lookup is robust against any
   * ambiguity in raw {@code IOHIDElementRef} pointer comparison.
   */
  private final Map<Long, Map<Integer, IOHIDElement>> elementsByDeviceAndCookie = new ConcurrentHashMap<>();
  private Thread eventLoopThread;
  private volatile boolean stopRequested;
  private Arena batteryArena;

  private static final long STARTUP_TIMEOUT_MS = 3_000;
  private static final long SHUTDOWN_TIMEOUT_MS = 3_000;

  /** {@inheritDoc} */
  @Override
  public void internalInitDevices(Frame owner) {
    batteryArena = Arena.ofShared();
    var started = new CompletableFuture<Void>();

    try {
      eventLoopThread = new Thread(() -> runHIDManager(started), "input4j-IOKit");
      eventLoopThread.start();
      started.get(STARTUP_TIMEOUT_MS, TimeUnit.MILLISECONDS);
    } catch (InterruptedException e) {
      Thread.currentThread().interrupt();
      close();
      throw new IllegalStateException("IOKit initialization interrupted", e);
    } catch (TimeoutException e) {
      close();
      throw new IllegalStateException("IOKit initialization timed out", e);
    } catch (ExecutionException e) {
      close();
      throw new IllegalStateException("IOKit initialization failed", e.getCause());
    } catch (RuntimeException | Error e) {
      close();
      throw e;
    }
  }

  private void runHIDManager(CompletableFuture<Void> started) {
    try (var memoryArena = Arena.ofConfined()) {
      var manager = MacOS.initHIDManager(hidInputValueCallbackPointer(memoryArena));
      try {
        var discoveredDevices = MacOS.getSupportedHIDDevices(memoryArena, manager);
        synchronized (this) {
          if (stopRequested) {
            throw new IllegalStateException("IOKit was closed during initialization");
          }
          populateDevices(discoveredDevices);
        }

        if (!discoveredDevices.isEmpty()) {
          started.complete(null);
          MacOS.runEventLoop(memoryArena, manager, () -> stopRequested);
        }
      } finally {
        closeHIDManager(manager);
      }
      started.complete(null);
    } catch (Throwable e) {
      if (!started.completeExceptionally(e)) {
        log.log(Level.SEVERE, "IOKit event loop failed", e);
      }
    }
  }

  private synchronized void closeHIDManager(MemorySegment manager) {
    // Rumble and battery calls use the same lock while accessing native device references.
    clearNativeDevices();
    int result = MacOS.closeHIDManager(manager);
    if (result != IOReturn.kIOReturnSuccess) {
      log.log(Level.WARNING, "Failed to close IOHIDManager: " + IOReturn.toString(result));
    }
  }

  private void clearNativeDevices() {
    nativeDevices.clear();
    elementsByDeviceAndCookie.clear();
  }

  /**
   * Assembles {@link InputDevice} wrappers for the given discovered native
   * devices, attaches their components, runs virtual-component preparation,
   * registers the devices in {@link #nativeDevices} and publishes the
   * resulting {@link InputDevice}s via {@link #setDevices}.
   * <p>
   * Package-private for unit testing so that the FFM-bound discovery path
   * can be exercised on non-macOS hosts by passing in hand-built
   * {@link IOHIDDevice} fixtures.
   *
   * @param discoveredDevices the native devices returned by
   *                          {@link MacOS#getSupportedHIDDevices(Arena, MemorySegment)}.
   */
  void populateDevices(Collection<IOHIDDevice> discoveredDevices) {
    for (var ioHIDDevice : discoveredDevices) {
      log.log(Level.FINE, "Found HID device: " + ioHIDDevice.productName);
      String displayName = ControllerDatabase.getDisplayName(ioHIDDevice.vendorId, ioHIDDevice.productId);
      var inputDevice = new InputDevice(Long.toString(ioHIDDevice.address), ioHIDDevice.productName, ioHIDDevice.manufacturer + " (" + ioHIDDevice.transport + ")", ioHIDDevice.vendorId, ioHIDDevice.productId, displayName, this::pollIOHIDDevice, this::rumbleIOHIDDevice, this::getBatteryInfo);
      ioHIDDevice.inputDevice = inputDevice;

      var cookieIndex = new ConcurrentHashMap<Integer, IOHIDElement>();
      for (var element : ioHIDDevice.getElements()) {
        cookieIndex.put(element.cookie, element);
        if (element.getUsage() == IOHIDElementUsage.UNDEFINED) {
          continue;
        }

        var component = new InputComponent(inputDevice, element.getIdentifier(), element.getName());
        inputDevice.addComponent(component);
      }

      IOKitVirtualComponentHandler.prepareVirtualComponents(inputDevice, inputDevice.getComponents());
      nativeDevices.put(inputDevice.getID(), ioHIDDevice);
      elementsByDeviceAndCookie.put(ioHIDDevice.address, cookieIndex);
    }

    // Publish the device list before the worker completes the startup future.
    this.setDevices(this.nativeDevices.values().stream().map(d -> d.inputDevice).toList());
  }

  /**
   * Resolves an input value to its originating {@link IOHIDElement} using
   * the cookie-based lookup. Returns {@code null} if the device is not
   * registered or if the cookie is unknown.
   * <p>
   * Package-private for unit testing.
   */
  IOHIDElement findElement(long deviceAddress, int cookie) {
    var deviceMap = elementsByDeviceAndCookie.get(deviceAddress);
    if (deviceMap == null) {
      return null;
    }
    return deviceMap.get(cookie);
  }

  /** {@inheritDoc} */
  @Override
  public void close() {
    synchronized (this) {
      if (!stopRequested) {
        try {
          super.close();
        } finally {
          stopRequested = true;
          clearNativeDevices();
          if (batteryArena != null) {
            batteryArena.close();
            batteryArena = null;
          }
        }
      }
    }

    if (eventLoopThread != null) {
      try {
        eventLoopThread.join(SHUTDOWN_TIMEOUT_MS);
        if (eventLoopThread.isAlive()) {
          log.log(Level.WARNING, "Timed out waiting for the IOKit event thread to stop");
        }
      } catch (InterruptedException e) {
        Thread.currentThread().interrupt();
      }
    }
  }

  @Override
  protected Collection<InputDevice> refreshInputDevices() {
    // TODO: implement refresh support
    var devices = this.getDevices();
    return devices != null ? new java.util.ArrayList<>(devices) : java.util.Collections.emptyList();
  }

  static float normalizeInputValue(int elementValue, IOHIDElement element, boolean isAxis) {
    float value = elementValue;
    if (isAxis && element.usage != IOHIDElementUsage.HAT_SWITCH) {
      if (elementValue == 0) {
        return 0f;
      }
      if (element.min == element.max) {
        return 0f;
      }
      value = Math.max(element.min, Math.min(element.max, value));
      value = (value - element.min) / (float) (element.max - element.min) * 2 - 1;
    }

    if (element.type == IOHIDElementType.BUTTON) {
      value = value == 0 ? 0 : 1;
    }

    return value;
  }

  private float[] pollIOHIDDevice(InputDevice inputDevice) {
    log.log(Level.FINE, "Polling IOHIDDevice for input device: " + inputDevice.getName());
    var values = new float[inputDevice.getComponents().size()];

    // find native IOHIDDevice and poll elements
    var ioHIDDevice = this.nativeDevices.getOrDefault(inputDevice.getID(), null);
    if (ioHIDDevice == null) {
      log.log(Level.WARNING, "IOHIDDevice not found for input device " + inputDevice.getName());
      return values;
    }

    for (int i = 0; i < inputDevice.getComponents().size(); i++) {
      var component = inputDevice.getComponents().get(i);
      var element = ioHIDDevice.getElements().stream().filter(x -> x.getIdentifier() == component.getId()).findFirst().orElse(null);
      if (element == null) {
        log.log(Level.FINE, "Native element not found for component ID: " + component.getId());
        continue;
      }

      var elementValue = element.currentValue;
      log.log(Level.FINEST, "Element value for component ID " + component.getId() + ": " + elementValue);
      var value = normalizeInputValue(elementValue, element, component.isAxis());
      values[i] = value;
    }

    applyCircularDeadzone(values, inputDevice, ioHIDDevice, Axis.AXIS_X, Axis.AXIS_Y);
    applyCircularDeadzone(values, inputDevice, ioHIDDevice, Axis.AXIS_RX, Axis.AXIS_RY);

    return IOKitVirtualComponentHandler.handlePolledValues(inputDevice, values);
  }

  private static void applyCircularDeadzone(
      float[] values, InputDevice inputDevice, IOHIDDevice device,
      InputComponent.ID xAxis, InputComponent.ID yAxis) {
    var xIndex = findAxisIndex(inputDevice, xAxis);
    var yIndex = findAxisIndex(inputDevice, yAxis);
    if (xIndex < 0 || yIndex < 0) {
      return;
    }

    var xElement = findElement(inputDevice, device, xIndex);
    var yElement = findElement(inputDevice, device, yIndex);
    var xRange = Math.max(1, xElement.max - xElement.min);
    var yRange = Math.max(1, yElement.max - yElement.min);
    var deadzone = Math.max(4f / xRange, 4f / yRange);
    AbstractInputDevicePlugin.applyCircularDeadzone(values, xIndex, yIndex, deadzone);
  }

  private static int findAxisIndex(InputDevice device, InputComponent.ID axis) {
    for (int i = 0; i < device.getComponents().size(); i++) {
      if (axis.equals(device.getComponents().get(i).getId())) {
        return i;
      }
    }
    return -1;
  }

  private static IOHIDElement findElement(InputDevice inputDevice, IOHIDDevice device, int index) {
    var component = inputDevice.getComponents().get(index);
    return device.getElements().stream()
        .filter(element -> element.getIdentifier().equals(component.getId()))
        .findFirst()
        .orElseThrow();
  }

  /**
   * This is called out of native code when an IOHIDElement  provides a value.
   */
  private void hidInputValueCallback(
      MemorySegment context, int result, MemorySegment sender, MemorySegment ioHIDValueRef) {
    if (result != IOReturn.kIOReturnSuccess || sender.equals(MemorySegment.NULL)
        || ioHIDValueRef.equals(MemorySegment.NULL)) {
      return;
    }

    try {
      var element = MacOS.IOHIDValueGetElement(ioHIDValueRef);
      if (element.equals(MemorySegment.NULL)) {
        return;
      }

      // The sender is the device reference, and its cookie identifies the element.
      var deviceAddress = sender.address();
      int cookie = MacOS.IOHIDElementGetCookie(element);
      var ioHIDElement = findElement(deviceAddress, cookie);
      if (ioHIDElement == null) {
        log.log(Level.FINE, "IOHIDElement not found for device " + deviceAddress + " cookie " + cookie);
        return;
      }

      ioHIDElement.currentValue = MacOS.IOHIDValueGetIntegerValue(ioHIDValueRef);
    } catch (Throwable t) {
      // An exception escaping this FFM upcall would terminate the JVM.
      log.log(Level.WARNING, "Could not read the IOKit input value", t);
    }
  }

  MemorySegment hidInputValueCallbackPointer(Arena memoryArena) throws Throwable {
    // Create a method handle to the Java function as a callback
    MethodHandle enumDeviceMethodHandle = MethodHandles.lookup()
      .bind(this, "hidInputValueCallback", MethodType.methodType(void.class, MemorySegment.class, int.class, MemorySegment.class, MemorySegment.class));

    return Linker.nativeLinker().upcallStub(
      enumDeviceMethodHandle, FunctionDescriptor.ofVoid(ADDRESS, JAVA_INT, ADDRESS, ADDRESS), memoryArena);
  }

  /** Threshold below which rumble is stopped (values 0.0-1.0). */
  private static final float RUMBLE_THRESHOLD = 0.01f;

  /**
   * Determines if the given intensity values should trigger a rumble stop (are below threshold).
   * Package-private for testing.
   *
   * @param intensity The intensity values.
   * @return true if the intensity is null, empty, or all values are below threshold.
   */
  static boolean shouldStopRumble(float[] intensity) {
    return intensity == null || intensity.length == 0
        || (intensity.length > 0 && intensity[0] < RUMBLE_THRESHOLD
            && (intensity.length == 1 || intensity[1] < RUMBLE_THRESHOLD));
  }

  /**
   * Converts intensity values (0.0-1.0) to byte values (0-255).
   * Package-private for testing.
   *
   * @param leftMotor The left motor intensity.
   * @param rightMotor The right motor intensity.
   * @return int array with [0] = leftValue, [1] = rightValue.
   */
  static int[] intensityToBytes(float leftMotor, float rightMotor) {
    float left = Math.clamp(leftMotor, 0f, 1f);
    float right = Math.clamp(rightMotor, 0f, 1f);
    return new int[] {(int) (left * 255f), (int) (right * 255f)};
  }

  /**
   * Sets the rumble (haptic feedback) intensity for the IOHID device.
   *
   * @param inputDevice The input device.
   * @param intensity  The intensity values. intensity[0] is the left/strong motor,
   *               intensity[1] (optional) is the right/weak motor.
   *               Values should be in range 0.0 to 1.0.
   */
  private synchronized void rumbleIOHIDDevice(InputDevice inputDevice, float[] intensity) {
    if (stopRequested) {
      return;
    }
    var ioHIDDevice = this.nativeDevices.getOrDefault(inputDevice.getID(), null);
    if (ioHIDDevice == null) {
      log.log(Level.WARNING, "IOHIDDevice not found for input device " + inputDevice.getName());
      return;
    }

    // Get the controller-specific rumble profile
    var profile = ControllerRumbleProfile.fromVendorProduct(ioHIDDevice.vendorId, ioHIDDevice.productId);

    // Check if intensity is too low to bother
    if (shouldStopRumble(intensity)) {
      // Send stop rumble (all zeros)
      sendRumbleReport(ioHIDDevice.address, profile, 0, 0);
      return;
    }

    float leftMotor = intensity[0];
    float rightMotor = intensity.length > 1 ? intensity[1] : leftMotor;

    // Convert to unsigned byte values (0-255)
    int[] motorValues = intensityToBytes(leftMotor, rightMotor);

    sendRumbleReport(ioHIDDevice.address, profile, motorValues[0], motorValues[1]);
  }

  // Synthetic devices can override the native write while exercising the normal close path.
  void sendRumbleReport(
      long deviceAddress, ControllerRumbleProfile profile, int leftMotor, int rightMotor) {
    try (Arena arena = Arena.ofConfined()) {
      var report = arena.allocate(JAVA_BYTE, profile.getReportSize());

      // Set the report ID at the appropriate position (typically byte 0)
      report.set(JAVA_BYTE, 0, profile.getReportId());

      // Set left and right motor values at profile-specific offsets
      // Use & 0xFF to treat as unsigned byte (0-255)
      report.set(JAVA_BYTE, profile.getLeftMotorOffset(), (byte) (leftMotor & 0xFF));
      report.set(JAVA_BYTE, profile.getRightMotorOffset(), (byte) (rightMotor & 0xFF));

      int result = MacOS.IOHIDDeviceSetReport(deviceAddress, MacOS.kIOHIDReportTypeOutput,
          Byte.toUnsignedInt(profile.getReportId()), report, profile.getReportSize());
      if (result != IOReturn.kIOReturnSuccess) {
        log.log(Level.FINE, "Failed to send rumble report with error: " + IOReturn.toString(result));
      }
    } catch (LinkageError e) {
      log.log(Level.FINE, "Cannot send rumble report on non-macOS host", e);
    } catch (Exception e) {
      log.log(Level.WARNING, "Failed to send rumble report", e);
    }
  }

  private synchronized BatteryInfo getBatteryInfo(InputDevice inputDevice) {
    var ioHIDDevice = nativeDevices.get(inputDevice.getID());
    if (ioHIDDevice == null || batteryArena == null) {
      return null;
    }

    int batteryPercent = MacOS.getBatteryPercentage(ioHIDDevice, batteryArena);

    if (batteryPercent < 0) {
      return null;
    }

    return BatteryInfo.fromPercentage(BatteryType.UNKNOWN, false, batteryPercent);
  }
}
