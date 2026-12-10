package de.gurkenlabs.input4j.foreign.linux;

import de.gurkenlabs.input4j.ComponentType;
import de.gurkenlabs.input4j.InputComponent;
import de.gurkenlabs.input4j.components.Axis;
import de.gurkenlabs.input4j.components.Button;

import java.util.Optional;
import java.util.logging.Level;
import java.util.logging.Logger;

final class LinuxEventComponent {
  private static final Logger log = Logger.getLogger(LinuxEventComponent.class.getName());

  static final String ID_DPAD_LEFT_RIGHT = "DPAD_LEFT_RIGHT";
  static final String ID_DPAD_UP_DOWN = "DPAD_UP_DOWN";

  final LinuxComponentType linuxComponentType;
  final ComponentType componentType;
  final boolean axis;
  final boolean relative;
  final int min;
  final int max;
  final int flat;
  final int fuzz;
  final int nativeType;
  final int nativeCode;

  final int vendorId;
  final int productId;
  final String deviceName;

  // The public component and polling must use the same mapping for this connection.
  private final InputComponent.ID identifier;

  InputComponent inputComponent;

  LinuxEventComponent(LinuxComponentType linuxComponentType, boolean axis, boolean relative, int nativeType, int nativeCode, int vendorId, int productId, String deviceName) {
    this(linuxComponentType, axis, relative, nativeType, nativeCode, Integer.MIN_VALUE, Integer.MAX_VALUE, 0, 0, vendorId, productId, deviceName);
  }

  LinuxEventComponent(LinuxComponentType linuxComponentType, boolean axis, boolean relative, int nativeType, int nativeCode) {
    this(linuxComponentType, axis, relative, nativeType, nativeCode, Integer.MIN_VALUE, Integer.MAX_VALUE, 0, 0, -1, -1, null);
  }

  LinuxEventComponent(LinuxComponentType linuxComponentType, boolean axis, boolean relative, int nativeType, int nativeCode, int min, int max, int flat, int fuzz) {
    this(linuxComponentType, axis, relative, nativeType, nativeCode, min, max, flat, fuzz, -1, -1, null);
  }

  LinuxEventComponent(LinuxComponentType linuxComponentType, boolean axis, boolean relative, int nativeType, int nativeCode, int min, int max, int flat, int fuzz, int vendorId, int productId, String deviceName) {
    this.linuxComponentType = linuxComponentType;
    this.axis = axis;
    this.relative = relative;
    this.componentType = linuxComponentType.getComponentType(nativeCode, this.axis, this.relative);

    this.nativeType = nativeType;
    this.nativeCode = nativeCode;

    this.min = min;
    this.max = max;
    this.flat = flat;
    this.fuzz = fuzz;
    this.vendorId = vendorId;
    this.productId = productId;
    this.deviceName = deviceName;
    this.identifier = computeIdentifier();
  }

  LinuxEventComponent(int nativeType, int nativeCode, int vendorId, int productId, String deviceName) {
    this(LinuxComponentType.fromCode(nativeCode, nativeType == LinuxEventDevice.EV_ABS, nativeType == LinuxEventDevice.EV_REL),
            nativeType == LinuxEventDevice.EV_ABS,
            nativeType == LinuxEventDevice.EV_REL,
            nativeType,
            nativeCode,
            vendorId,
            productId,
            deviceName);
  }

  LinuxEventComponent(int nativeType, int nativeCode, input_absinfo absInfo, int vendorId, int productId, String deviceName) {
    this(LinuxComponentType.fromCode(nativeCode, nativeType == LinuxEventDevice.EV_ABS, nativeType == LinuxEventDevice.EV_REL),
            nativeType == LinuxEventDevice.EV_ABS,
            nativeType == LinuxEventDevice.EV_REL,
            nativeType,
            nativeCode,
            absInfo.minimum,
            absInfo.maximum,
            absInfo.flat,
            absInfo.fuzz,
            vendorId,
            productId,
            deviceName);
  }

  LinuxEventComponent(int nativeType, int nativeCode) {
    this(nativeType, nativeCode, -1, -1, null);
  }

  LinuxEventComponent(int nativeType, int nativeCode, input_absinfo absInfo) {
    this(nativeType, nativeCode, absInfo, -1, -1, null);
  }

  @Override
  public boolean equals(Object obj) {
    if (obj instanceof LinuxEventComponent component) {
      return component.nativeType == this.nativeType && component.nativeCode == this.nativeCode;
    }
    return false;
  }

  boolean isRelative() {
    return relative;
  }

  boolean isAnalog() {
    return linuxComponentType.isAxis() && !this.isRelative();
  }

  boolean isOneSided() {
    return min >= 0 && (linuxComponentType == LinuxComponentType.ABS_Z
        || linuxComponentType == LinuxComponentType.ABS_RZ);
  }

  float convertValue(float value) {
    if (linuxComponentType.isAxis() && !relative) {
      if (min == max) {
        return 0;
      }
      if (value > max) {
        value = max;
      } else if (value < min) {
        value = min;
      }
      return 2 * (value - min) / (max - min) - 1;
    } else {
      return value;
    }
  }

  float normalizedDeadzone() {
    if (!isAnalog() || min == max) {
      return 0f;
    }
    var range = max - min;
    var deadzone = Math.abs(flat) / (float) range;
    return Math.clamp(isOneSided() ? deadzone : deadzone * 2f, 0f, 1f);
  }

  public InputComponent.ID getIdentifier() {
    return this.identifier;
  }

  private InputComponent.ID computeIdentifier() {
    if (deviceName != null) {
      if (componentType == ComponentType.BUTTON || componentType == ComponentType.AXIS) {
        Optional<InputComponent.ID> mappedId;
        if (componentType == ComponentType.BUTTON) {
          mappedId = LinuxInputMappings.getButtonMapping(vendorId, productId, deviceName, nativeCode);
        } else {
          mappedId = LinuxInputMappings.getAxisMapping(vendorId, productId, deviceName, nativeCode);
        }
        if (mappedId.isPresent()) {
          return mappedId.get();
        }
      }
    }

    return switch (linuxComponentType) {
      case BTN_SOUTH -> new InputComponent.ID(Button.BUTTON_0, this.nativeCode);
      case BTN_EAST -> new InputComponent.ID(Button.BUTTON_1, this.nativeCode);
      case BTN_NORTH -> new InputComponent.ID(Button.BUTTON_2, this.nativeCode);
      case BTN_WEST -> new InputComponent.ID(Button.BUTTON_3, this.nativeCode);
      case BTN_TL -> new InputComponent.ID(Button.BUTTON_4, this.nativeCode);
      case BTN_TR -> new InputComponent.ID(Button.BUTTON_5, this.nativeCode);
      case BTN_SELECT -> new InputComponent.ID(Button.BUTTON_6, this.nativeCode);
      case BTN_START -> new InputComponent.ID(Button.BUTTON_7, this.nativeCode);
      case BTN_MODE -> new InputComponent.ID(Button.BUTTON_10, this.nativeCode);
      case BTN_THUMBL -> new InputComponent.ID(Button.BUTTON_8, this.nativeCode);
      case BTN_THUMBR -> new InputComponent.ID(Button.BUTTON_9, this.nativeCode);
      case BTN_TRIGGER_HAPPY1 -> new InputComponent.ID(Button.DPAD_LEFT, this.nativeCode);
      case BTN_TRIGGER_HAPPY2 -> new InputComponent.ID(Button.DPAD_RIGHT, this.nativeCode);
      case BTN_TRIGGER_HAPPY3 -> new InputComponent.ID(Button.DPAD_UP, this.nativeCode);
      case BTN_TRIGGER_HAPPY4 -> new InputComponent.ID(Button.DPAD_DOWN, this.nativeCode);
      case ABS_X -> new InputComponent.ID(Axis.AXIS_X, this.nativeCode);
      case ABS_Y -> new InputComponent.ID(Axis.AXIS_Y, this.nativeCode);
      case ABS_Z -> new InputComponent.ID(Axis.AXIS_Z, this.nativeCode);
      case ABS_RX -> new InputComponent.ID(Axis.AXIS_RX, this.nativeCode);
      case ABS_RY -> new InputComponent.ID(Axis.AXIS_RY, this.nativeCode);
      case ABS_RZ -> new InputComponent.ID(Axis.AXIS_RZ, this.nativeCode);
      case ABS_HAT0X ->
              new InputComponent.ID(ComponentType.AXIS, InputComponent.ID.getNextAxisId(), ID_DPAD_LEFT_RIGHT, this.nativeCode);
      case ABS_HAT0Y ->
              new InputComponent.ID(ComponentType.AXIS, InputComponent.ID.getNextAxisId(), ID_DPAD_UP_DOWN, this.nativeCode);
      default -> {
        var name = this.linuxComponentType.name();
        var id = switch (this.componentType) {
          case AXIS ->
                  new InputComponent.ID(ComponentType.AXIS, InputComponent.ID.getNextAxisId(), name, this.nativeCode);
          case BUTTON ->
                  new InputComponent.ID(ComponentType.BUTTON, InputComponent.ID.getNextButtonId(), name, this.nativeCode);
          case KEY ->
                  new InputComponent.ID(ComponentType.KEY, InputComponent.ID.getNextId(ComponentType.KEY, 0), name, this.nativeCode);
          default ->
                  new InputComponent.ID(ComponentType.UNKNOWN, InputComponent.ID.getNextId(ComponentType.UNKNOWN, 0), name, this.nativeCode);
        };
        log.log(Level.FINE, "No mapping for device {0} (VID={1}, PID={2}) event code {3} ({4}), using dynamic ID: {5}",
            new Object[] {deviceName != null ? deviceName : "unknown", vendorId, productId, nativeCode, linuxComponentType.name(), id.toString()});
        yield id;
      }
    };
  }
}
