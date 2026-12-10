---
layout: guide
title: How input4j Uses the Java FFM API
description: See how input4j uses native calls, memory layouts, and platform backends to turn controller input into Java component values.
permalink: /docs/architecture-ffm-api.html
breadcrumbs: true
sitemap: true
code_examples: [java]
icon: layers
sections:
  - { id: overview, title: "Architecture overview" }
  - { id: ffm-basics, title: "Native calls" }
  - { id: memory, title: "Native memory" }
  - { id: platform-layer, title: "Platform backends" }
---

<h2 id="overview">Architecture overview</h2>

`InputDevices.init()` selects a backend using the operating system by default. You can also select a backend explicitly. The plugin exposes `InputDevice` instances, which report axes and buttons as `InputComponent` values.

<ol class="architecture-diagram guide-flow" aria-label="Controller input path">
  <li class="diagram-layer">
    <h3 class="layer-header">Game update loop</h3>
    <p class="layer-content">The application polls an <code>InputDevice</code> and reads controls or reacts to changes.</p>
  </li>
  <li class="diagram-layer">
    <h3 class="layer-header">input4j</h3>
    <p class="layer-content">The device compares current and previous component values to update state and dispatch callbacks.</p>
  </li>
  <li class="diagram-layer">
    <h3 class="layer-header">Platform backend</h3>
    <p class="layer-content">XInput, DirectInput, evdev, or IOKit reads native state and maps it to input4j components.</p>
  </li>
</ol>

<h2 id="ffm-basics">Native calls</h2>

The Foreign Function &amp; Memory API became permanent in Java 22. input4j resolves native symbols, describes their signatures with `FunctionDescriptor`, and uses a `Linker` to create downcall method handles. macOS also uses an upcall stub so IOKit can report input values to Java.

{% capture xinput_example %}
xInputGetState = NativeHelper.downcallHandle(
    "XInputGetState",
    FunctionDescriptor.of(ValueLayout.JAVA_INT, ValueLayout.JAVA_INT, ValueLayout.ADDRESS)
);
{% endcapture %}
{% include guide-code.html title="From XInputPlugin.java" code=xinput_example %}

The descriptor matches the native return value, controller index, and state pointer. See [JEP 454](https://openjdk.org/jeps/454) and [input4j's native lookup helper](https://github.com/gurkenlabs/input4j/blob/{{ site.input4j_version }}/src/main/java/de/gurkenlabs/input4j/foreign/NativeHelper.java).

<h2 id="memory">Native memory</h2>

The backends use `MemoryLayout` to describe native structures and `MemorySegment` to access them. Where a backend allocates temporary native buffers in a confined arena, closing the arena releases those buffers. The layout must match the operating system ABI. See the [XInput state layout](https://github.com/gurkenlabs/input4j/blob/{{ site.input4j_version }}/src/main/java/de/gurkenlabs/input4j/foreign/windows/xinput/XINPUT_STATE.java) for a concrete example.

<div class="admonition">
  <p class="admonition-title">Native buffer lifetime</p>
  <p>XInput keeps its state buffer in a shared arena owned by the plugin. Close the plugin when your application stops using it.</p>
</div>

<h2 id="platform-layer">Platform backends</h2>

<div class="guide-card-grid">
  <div class="guide-detail" id="windows">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="windows" %}</span>
    <h3>Windows</h3>
    <p>XInput calls <code>XInputGetState</code> and <code>XInputSetState</code>. DirectInput enumerates game controllers through <code>IDirectInput8</code> and reads their axes, buttons, and POV controls.</p>
  </div>
  <div class="guide-detail" id="linux">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="linux" %}</span>
    <h3>Linux</h3>
    <p>evdev reads events from <code>/dev/input/event*</code>, maps kernel event codes to components, and normalizes axes using ranges reported by the driver.</p>
  </div>
  <div class="guide-detail" id="macos">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="apple" %}</span>
    <h3>macOS</h3>
    <p>IOKit discovers supported HID devices and registers an input-value callback. A native event loop receives updates that the Java device exposes when polled.</p>
  </div>
</div>

For an application example, see [Java game integration]({{ '/docs/java-game-integration.html' | relative_url }}). For feature limits, see [controller compatibility]({{ '/docs/controller-compatibility.html' | relative_url }}).
