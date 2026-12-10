---
layout: guide
title: input4j Documentation
description: Install input4j, add gamepad support to a Java game, and check controller compatibility across Windows, Linux, and macOS.
permalink: /docs/
sitemap: true
---

## Guides

- [Add gamepad support to a Java game]({{ '/docs/java-game-integration.html' | relative_url }}) for installation, polling, button events, and rumble.
- [Check controller and steering wheel compatibility]({{ '/docs/controller-compatibility.html' | relative_url }}) for backends, supported features, and reported hardware.
- [Use cross-platform Java input without JNI]({{ '/docs/cross-platform-java-input.html' | relative_url }}) for runtime and packaging differences.
- [Explore the FFM architecture]({{ '/docs/architecture-ffm-api.html' | relative_url }}) for native calls and platform implementations.
- [Migrate from JInput]({{ '/docs/litiengine-input4j-migration.html' | relative_url }}) for LITIENGINE’s dependency and packaging changes.

## Frequently asked questions

### What Java version does input4j require?

Java 22 or later. When input4j is on the classpath, pass `--enable-native-access=ALL-UNNAMED` to the JVM so it can call native input APIs through FFM.

### Why does Linux report permission denied for /dev/input/event*?

The process needs permission to read the controller’s event node. Check the device’s permissions and your distribution’s device-access rules. If your system uses the `input` group, check what other input devices the group can read before granting access.

### How do I detect when a controller connects or disconnects?

Register `onDeviceConnected` or `onDeviceDisconnected` on the plugin returned by `InputDevices.init()`. Callbacks are dispatched during polling. The [backend compatibility table]({{ '/docs/controller-compatibility.html' | relative_url }}) lists where device refresh is available.

### Can I use input4j with my game engine?

Yes. Poll input4j from your engine’s update loop. LITIENGINE already uses it for gamepad handling. If you use another framework, check which platforms your game targets and keep using the framework’s keyboard and mouse APIs.

## Reference

- [input4j {{ site.input4j_version }} Javadoc](https://javadoc.io/doc/de.gurkenlabs/input4j/{{ site.input4j_version }})
- [Maven Central](https://central.sonatype.com/artifact/de.gurkenlabs/input4j)
- [GitHub releases](https://github.com/gurkenlabs/input4j/releases)
