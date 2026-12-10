---
layout: guide
title: How input4j Uses the Java FFM API
description: See how input4j uses native calls, memory layouts, and platform backends to turn controller input into Java component values.
permalink: /docs/architecture-ffm-api.html
breadcrumbs: true
sitemap: true
---

## Architecture overview {#overview}

`InputDevices.init()` selects a backend using the operating system by default. You can also select a backend explicitly. The plugin exposes `InputDevice` instances, which report axes and buttons as `InputComponent` values.

## Native calls {#ffm-basics}

The Foreign Function & Memory API became permanent in Java 22. input4j resolves native symbols, describes their signatures with `FunctionDescriptor`, and uses a `Linker` to create downcall method handles. macOS also uses an upcall stub so IOKit can report input values to Java. See [JEP 454](https://openjdk.org/jeps/454) and [input4j’s native lookup helper](https://github.com/gurkenlabs/input4j/blob/{{ site.input4j_version }}/src/main/java/de/gurkenlabs/input4j/foreign/NativeHelper.java).

## Native memory {#memory}

The backends use `MemoryLayout` to describe native structures and `MemorySegment` to access them. Where a backend allocates temporary native buffers in a confined arena, closing the arena releases those buffers. The layout must match the operating system ABI. See the [XInput state layout](https://github.com/gurkenlabs/input4j/blob/{{ site.input4j_version }}/src/main/java/de/gurkenlabs/input4j/foreign/windows/xinput/XINPUT_STATE.java) for a concrete example.

## Platform backends {#platform-layer}

### Windows {#windows}

The XInput backend calls `XInputGetState` for controller state and `XInputSetState` for supported vibration motors. The DirectInput backend enumerates game controllers through `IDirectInput8` and reads the axes, buttons, and POV controls reported by each device.

### Linux {#linux}

The evdev backend reads events from `/dev/input/event*`. It maps kernel event codes to input4j components and normalizes raw axes using the ranges reported by the driver.

### macOS {#macos}

The IOKit backend discovers supported HID devices and registers an input-value callback with the HID manager. An event loop receives the native updates, which the Java device exposes when polled.

For an application example, see [Java game integration]({{ '/docs/java-game-integration.html' | relative_url }}). For feature limits, see [controller compatibility]({{ '/docs/controller-compatibility.html' | relative_url }}).
