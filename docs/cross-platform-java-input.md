---
layout: guide
title: Cross-platform Java Input Without JNI
description: Use Java FFM for gamepad and joystick input and understand what changes when you distribute your application.
permalink: /docs/cross-platform-java-input.html
breadcrumbs: true
sitemap: true
icon: globe
sections:
  - { id: traditional-approaches, title: "Java input options" }
  - { id: foreign-function-memory-api, title: "How Java FFM works" }
  - { id: platform-support, title: "Platform support" }
  - { id: performance-comparison, title: "JNI and FFM packaging" }
  - { id: getting-started, title: "Getting started" }
---

input4j calls operating system input APIs through the Foreign Function &amp; Memory API in Java 22 and later. Your application includes the input4j JAR, and the OS supplies the native APIs and device drivers.

<h2 id="traditional-approaches">Java input options</h2>

<div class="comparison-table" role="region" aria-labelledby="traditional-approaches" tabindex="0">
  <table>
    <thead><tr><th scope="col">Option</th><th scope="col">Use it for</th><th scope="col">Deployment</th></tr></thead>
    <tbody>
      <tr>
        <th scope="row">Java AWT or your engine’s input API</th>
        <td>Keyboard and mouse events exposed by your UI toolkit or game engine.</td>
        <td>Uses the integration already supplied by your toolkit.</td>
      </tr>
      <tr>
        <th scope="row">A JNI-backed library such as JInput</th>
        <td>Controllers supported by the library’s native plugins.</td>
        <td>Supply native binaries for the target OS and architecture.</td>
      </tr>
      <tr>
        <th scope="row">input4j</th>
        <td>Gamepads and joysticks supported by its Windows, Linux, and macOS backends.</td>
        <td>Add the Java artifact, use Java 22 or later, and enable native access for your application.</td>
      </tr>
    </tbody>
  </table>
</div>

<span id="implementation-details"></span>

<h2 id="foreign-function-memory-api">How Java FFM works</h2>

The [Foreign Function &amp; Memory API](https://openjdk.org/jeps/454) lets Java call native functions and read or write native memory. input4j uses it to interface with existing input APIs directly.

<div class="guide-card-grid">
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="cpu" %}</span>
    <h3>Native calls</h3>
    <p>The backend resolves functions in the system input libraries and calls them using method handles.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="hard-drive" %}</span>
    <h3>Native state</h3>
    <p>Memory layouts describe the data exchanged with the operating system. The backend maps it to buttons and axes.</p>
  </div>
</div>

See the [FFM architecture guide]({{ '/docs/architecture-ffm-api.html' | relative_url }}) for symbol lookup and buffer lifetime.

<h2 id="platform-support">Platform support</h2>

<div class="guide-card-grid">
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="windows" %}</span>
    <h3>Windows</h3>
    <p>XInput by default, with DirectInput as an explicit option.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="linux" %}</span>
    <h3>Linux</h3>
    <p>evdev through the device nodes exposed by the kernel.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="apple" %}</span>
    <h3>macOS</h3>
    <p>IOKit for HID gamepads and joysticks.</p>
  </div>
</div>

See the [controller compatibility table]({{ '/docs/controller-compatibility.html' | relative_url }}) for detection, hot-plug, and rumble limits.

<h2 id="performance-comparison">Deployment with JNI and FFM</h2>

A JNI-backed input library needs a native library for each OS and architecture it supports. input4j uses the platform APIs directly, so you distribute the Java artifact and use the device drivers already available on the target system. For a concrete example, see how [LITIENGINE replaced JInput]({{ '/docs/litiengine-input4j-migration.html' | relative_url }}).

<div class="admonition">
  <p class="admonition-title">Running from the classpath?</p>
  <p>Pass <code>--enable-native-access=ALL-UNNAMED</code> to the JVM. On Linux, also check whether the application can read the controller’s event node.</p>
</div>

<h2 id="getting-started">Getting started</h2>

Use the [Java game integration guide]({{ '/docs/java-game-integration.html' | relative_url }}) to install input4j and run the polling example.
