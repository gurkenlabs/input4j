package de.gurkenlabs.input4j.foreign.linux;

import java.util.List;

import de.gurkenlabs.input4j.InputComponent;
import de.gurkenlabs.input4j.components.Button;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class LinuxEventComponentTests {

  @Test
  public void testConvertValue() {
    LinuxEventComponent component = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4, -100, 100, 0, 0);

    // Test value within range
    assertEquals(0.0f, component.convertValue(0.0f));
    assertEquals(1.0f, component.convertValue(100.0f));
    assertEquals(-1.0f, component.convertValue(-100.0f));

    // Test value exceeding max
    assertEquals(1.0f, component.convertValue(150.0f));

    // Test value below min
    assertEquals(-1.0f, component.convertValue(-150.0f));

    // Test when min equals max
    LinuxEventComponent componentWithEqualMinMax = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4, 100, 100, 0, 0);
    assertEquals(0.0f, componentWithEqualMinMax.convertValue(100.0f));
  }

  @Test
  public void testIsRelative() {
    LinuxEventComponent relativeComponent = new LinuxEventComponent(LinuxComponentType.ABS_X, true, true, 3, 4);
    assertTrue(relativeComponent.isRelative());

    LinuxEventComponent absoluteComponent = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4);
    assertFalse(absoluteComponent.isRelative());
  }

  @Test
  public void testIsAnalog() {
    LinuxEventComponent analogComponent = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4);
    assertTrue(analogComponent.isAnalog());

    LinuxEventComponent digitalComponent = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 2);
    assertFalse(digitalComponent.isAnalog());
  }

  @Test
  public void testEquals() {
    LinuxEventComponent component1 = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4);
    LinuxEventComponent component2 = new LinuxEventComponent(LinuxComponentType.ABS_X, true, false, 3, 4);
    LinuxEventComponent component3 = new LinuxEventComponent(LinuxComponentType.ABS_Y, true, false, 3, 5);

    assertEquals(component1, component2);
    assertNotEquals(component1, component3);
  }

  @Test
  public void testGetIdentifier() {
    LinuxEventComponent component = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 2);
    InputComponent.ID id = component.getIdentifier();
    assertEquals(Button.BUTTON_0, id);
    assertEquals(2, id.nativeId);
  }

  @Test
  void getIdentifier_staysStableDuringRepeatedInputProcessing() {
    var button = new LinuxEventComponent(
        LinuxEventDevice.EV_KEY, LinuxComponentType.BTN_TRIGGER.getCode());
    var hat = new LinuxEventComponent(LinuxComponentType.ABS_HAT0X, true, false,
        LinuxEventDevice.EV_ABS, LinuxInputDefinitions.ABS_HAT0X, -1, 1, 0, 0);
    var event = new input_event();
    event.value = 1;
    var buttonId = button.getIdentifier();
    var hatId = hat.getIdentifier();
    LinuxEventDevicePlugin.normalizeInputValue(event, hat);
    int registeredIds = InputComponent.ID.getAll().size();

    for (int i = 0; i < 100; i++) {
      assertSame(buttonId, button.getIdentifier());
      assertSame(hatId, hat.getIdentifier());
      assertEquals(1f, LinuxEventDevicePlugin.normalizeInputValue(event, hat));
    }
    assertEquals(registeredIds, InputComponent.ID.getAll().size());
  }

  @Test
  void applyCircularDeadzones_keepsComponentRegistryStableAcrossFrames() {
    var button = new LinuxEventComponent(
        LinuxEventDevice.EV_KEY, LinuxComponentType.BTN_TRIGGER.getCode());
    var hat = new LinuxEventComponent(LinuxEventDevice.EV_ABS, LinuxInputDefinitions.ABS_HAT0X);
    var stickRange = new input_absinfo();
    stickRange.minimum = -100;
    stickRange.maximum = 100;
    stickRange.flat = 10;
    var components = List.of(button, hat,
        new LinuxEventComponent(LinuxEventDevice.EV_ABS, LinuxInputDefinitions.ABS_X, stickRange),
        new LinuxEventComponent(LinuxEventDevice.EV_ABS, LinuxInputDefinitions.ABS_Y, stickRange));
    int registeredIds = InputComponent.ID.getAll().size();

    for (int frame = 0; frame < 100; frame++) {
      float[] values = {1f, 1f, 0.06f, 0.07f};
      LinuxEventDevicePlugin.applyCircularDeadzones(components, values);
      assertArrayEquals(new float[] {1f, 1f, 0f, 0f}, values);
    }

    assertEquals(registeredIds, InputComponent.ID.getAll().size());
  }

  @Test
  public void testEqualsWithNonStandardCodes() {
    LinuxEventComponent component1 = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 999);
    LinuxEventComponent component2 = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 999);
    LinuxEventComponent component3 = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 888);

    assertEquals(component1, component2);
    assertNotEquals(component1, component3);
  }

  @Test
  public void testGetIdentifierWithNonStandardCodes() {
    LinuxEventComponent component = new LinuxEventComponent(LinuxComponentType.BTN_SOUTH, false, false, 1, 999);
    InputComponent.ID id = component.getIdentifier();

    assertEquals(Button.BUTTON_0, id);
    assertEquals(999, id.nativeId);
  }
}
