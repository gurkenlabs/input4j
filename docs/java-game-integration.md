---
layout: guide
title: Add Gamepad Support to a Java Game
description: Set up input4j, read gamepad axes and buttons in your game loop, and register input callbacks or rumble.
permalink: /docs/java-game-integration.html
breadcrumbs: true
sitemap: true
code_examples: true
---

## Install input4j and read a controller {#setup}

<span id="initialization"></span>

{% include quickstart.html %}

<span id="polling"></span>

## Poll controllers in your game loop {#game-loop}

Keep the plugin returned by `InputDevices.init()` open for the life of your game and close it on shutdown. Call `device.poll()` in your update loop before reading component values. An axis or button can be absent, so `getComponent()` returns an `Optional`.

```java
import de.gurkenlabs.input4j.InputComponent;
import de.gurkenlabs.input4j.components.Axis;

device.poll();
float movementX = device.getComponent(Axis.AXIS_X)
    .map(InputComponent::getData)
    .orElse(0.0f);
```

If you iterate over all controllers each frame, read `devices.getAll()` inside the loop so the game sees device-list changes on backends that support them. The [compatibility guide]({{ '/docs/controller-compatibility.html' | relative_url }}) explains where those changes are detected.

## Listen for button and axis changes

Register handlers when you attach a controller. Callbacks run during polling on the same thread that calls `device.poll()`.

```java
import de.gurkenlabs.input4j.components.Axis;
import de.gurkenlabs.input4j.components.Button;

device.onButtonPressed(Button.BUTTON_0, () -> System.out.println("Pressed"));
device.onAxisChanged(Axis.AXIS_X, value -> System.out.println("X axis " + value));
```

Use `devices.onDeviceConnected(...)` and `devices.onDeviceDisconnected(...)` for device-list changes. These listeners belong to the plugin, while axis and button listeners belong to each device.

## Map buttons and axes {#controller-mapping}

`Axis.AXIS_X` and `Button.BUTTON_0` are standard component IDs. The `XInput` and `DualShock4` classes provide named IDs, such as `XInput.A` and `XInput.LEFT_THUMB_X`. Check the detected components before relying on a particular mapping for a controller.

## Use rumble {#rumble}

On a backend and controller that support it, pass motor intensities from 0 to 1. Pass zeros to stop the effect.

```java
device.rumble(0.5f, 0.25f);
// Stop it when your game's effect ends.
device.rumble(0.0f, 0.0f);
```

See [rumble and hot-plug by backend]({{ '/docs/controller-compatibility.html' | relative_url }}) and the [input4j Javadoc](https://javadoc.io/doc/de.gurkenlabs/input4j/{{ site.input4j_version }}).
