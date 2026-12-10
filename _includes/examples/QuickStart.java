import de.gurkenlabs.input4j.InputDevices;
import de.gurkenlabs.input4j.components.Axis;
import de.gurkenlabs.input4j.components.Button;

public class QuickStart {
  public static void main(String[] args) throws Exception {
    try (var devices = InputDevices.init()) {
      if (devices == null) {
        throw new IllegalStateException("Could not initialize input4j");
      }

      var controller = devices.getAll().stream().findFirst().orElse(null);
      if (controller == null) {
        System.out.println("No controller detected. Connect one and run this again.");
        return;
      }

      System.out.println("Polling " + controller.getName() + " for 10 seconds");
      controller.onButtonPressed(Button.BUTTON_0, () -> System.out.println("Button 0 pressed"));
      controller.onAxisChanged(Axis.AXIS_X, value -> System.out.println("X axis " + value));

      long end = System.nanoTime() + 10_000_000_000L;
      while (System.nanoTime() < end) {
        controller.poll();
        Thread.sleep(16);
      }
    }
  }
}
