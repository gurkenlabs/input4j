---
layout: guide
title: Add Gamepad Support to a Java Game
description: Set up input4j, read gamepad axes and buttons in your game loop, and register input callbacks or rumble.
permalink: /docs/java-game-integration.html
breadcrumbs: true
sitemap: true
code_examples: [java, gradle]
icon: gamepad-2
sections:
  - { id: setup, title: "Install and run" }
  - { id: initialization, title: "Initialize the plugin" }
  - { id: game-loop, title: "Update the game loop" }
  - { id: listen-for-button-and-axis-changes, title: "Input events" }
  - { id: controller-mapping, title: "Controller mapping" }
  - { id: rumble, title: "Rumble" }
---

<h2 id="setup">Install input4j and read a controller</h2>

{% include quickstart.html %}

<h2 id="initialization">Initialize the plugin</h2>

Create the plugin once when the game starts, then close it when the game exits. `InputDevices.init()` selects the default backend for the operating system. Pass an `InputDevices.InputLibrary` value to select a specific backend, such as DirectInput on Windows.

<div class="admonition">
  <p class="admonition-title">No controller at startup</p>
  <p>An empty device list is normal with nothing connected. Check for a <code>null</code> result if the backend fails to initialize. Handle both cases before reading input.</p>
</div>

<span id="polling"></span>

<h2 id="game-loop">Poll controllers in your game loop</h2>

<div class="guide-card-grid">
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="refresh-cw" %}</span>
    <h3>Continuous input</h3>
    <p>Poll the controller and read the current axis or button value for movement, aiming, or acceleration.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="radio" %}</span>
    <h3>One-shot actions</h3>
    <p>Register callbacks for actions such as jumping or opening a menu. Polling tells the library when a value has changed.</p>
  </div>
</div>

Call `device.poll()` in your update loop before reading component values. An axis or button can be absent, so `getComponent()` returns an `Optional`.

{% capture poll_example %}
import de.gurkenlabs.input4j.InputComponent;
import de.gurkenlabs.input4j.components.Axis;

device.poll();
float movementX = device.getComponent(Axis.AXIS_X)
    .map(InputComponent::getData)
    .orElse(0.0f);
{% endcapture %}
{% include guide-code.html title="Read an axis after polling" code=poll_example %}

Read `devices.getAll()` periodically to refresh the connected device list on backends that support it. Keep polling the active controller between list refreshes. See the [compatibility guide]({{ '/docs/controller-compatibility.html' | relative_url }}) for backend limits.

<h2 id="listen-for-button-and-axis-changes">Listen for button and axis changes</h2>

Register handlers once per device when your game attaches to it. Button and axis callbacks run on the thread that calls `device.poll()`.

{% capture event_example %}
import de.gurkenlabs.input4j.components.Axis;
import de.gurkenlabs.input4j.components.Button;

device.onButtonPressed(Button.BUTTON_0, () -> System.out.println("Pressed"));
device.onAxisChanged(Axis.AXIS_X, value -> System.out.println("X axis " + value));
{% endcapture %}
{% include guide-code.html title="Register callbacks on a controller" code=event_example %}

For connection and disconnection events, register `onDeviceConnected(...)` and `onDeviceDisconnected(...)` on the **plugin**. Those listeners fire when a supported backend refreshes its device list.

<h2 id="controller-mapping">Map buttons and axes</h2>

Use standard component IDs for generic gameplay controls, and check the components exposed by your controller before assuming a layout.

<div class="comparison-table" role="region" aria-labelledby="controller-mapping" tabindex="0">
  <table>
    <thead><tr><th scope="col">Mapping</th><th scope="col">Examples</th></tr></thead>
    <tbody>
      <tr><th scope="row">Standard components</th><td><code>Axis.AXIS_X</code>, <code>Button.BUTTON_0</code></td></tr>
      <tr><th scope="row">Named controller IDs</th><td><code>XInput.A</code>, <code>XInput.LEFT_THUMB_X</code>, and IDs in <code>DualShock4</code></td></tr>
    </tbody>
  </table>
</div>

<h2 id="rumble">Use rumble</h2>

On a backend and controller that support it, pass motor intensities from 0 to 1. Pass zeros to stop the effect.

{% capture rumble_example %}
device.rumble(0.5f, 0.25f);
// Stop it when your game's effect ends.
device.rumble(0.0f, 0.0f);
{% endcapture %}
{% include guide-code.html title="Start and stop rumble" code=rumble_example %}

See [rumble and hot-plug by backend]({{ '/docs/controller-compatibility.html' | relative_url }}) and the [input4j Javadoc](https://javadoc.io/doc/de.gurkenlabs/input4j/{{ site.input4j_version }}).
