---
layout: guide
title: Cross-platform Java Input Without JNI
description: Use Java FFM for gamepad and joystick input and understand what changes when you distribute your application.
permalink: /docs/cross-platform-java-input.html
breadcrumbs: true
sitemap: true
---

input4j calls operating system input APIs through the Foreign Function & Memory API in Java 22 and later. Your application includes the input4j JAR, and the OS supplies the native APIs and device drivers.

## Java input options {#traditional-approaches}

| Option | Use it for | Deployment |
| --- | --- | --- |
| Java AWT or your engine’s input API | Keyboard and mouse events exposed by your UI toolkit or game engine. | Uses the platform integration already supplied by your toolkit. |
| A JNI-backed library such as JInput | Controllers supported by the library’s native plugins. | Supply native binaries for the target OS and architecture. |
| input4j | Gamepads and joysticks supported by its Windows, Linux, and macOS backends. | Add the Java artifact, use Java 22 or later, and enable native access for your application. |

<span id="implementation-details"></span>

## How Java FFM works {#foreign-function-memory-api}

The [Foreign Function & Memory API](https://openjdk.org/jeps/454) lets Java call native functions and read or write native memory. input4j uses it to interface with existing input APIs directly. The [FFM architecture guide]({{ '/docs/architecture-ffm-api.html' | relative_url }}) explains how the backends resolve symbols and represent native structures.

## Platform support {#platform-support}

| Platform | Input APIs |
| --- | --- |
| Windows | XInput by default, with DirectInput as an explicit option. |
| Linux | evdev through the device nodes exposed by the kernel. |
| macOS | IOKit for HID gamepads and joysticks. |

See the [controller compatibility table]({{ '/docs/controller-compatibility.html' | relative_url }}) for detection, hot-plug, and rumble limits.

## Deployment with JNI and FFM {#performance-comparison}

A JNI-backed input library needs a native library for each OS and architecture it supports. input4j uses the platform APIs directly, so you distribute the Java artifact and use the device drivers already available on the target system. For a concrete example, see how [LITIENGINE replaced JInput]({{ '/docs/litiengine-input4j-migration.html' | relative_url }}).

## Getting started {#getting-started}

Use the [Java game integration guide]({{ '/docs/java-game-integration.html' | relative_url }}) to install input4j and run the polling example.
