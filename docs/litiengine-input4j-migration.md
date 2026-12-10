---
layout: guide
title: Migrating from JInput to input4j in LITIENGINE
description: How LITIENGINE 0.11.0 replaced JInput with input4j and removed the separate native packaging step for gamepad support.
permalink: /docs/litiengine-input4j-migration.html
breadcrumbs: true
sitemap: true
---

<span id="background"></span>

**LITIENGINE 0.11.0 was the first tagged release in the 0.11 series to use input4j for gamepad input.** The engine replaced its JInput-backed controller implementation, kept gamepad handling behind `Input.gamepads()`, and dropped the separate JInput native packaging step. The [migration PR](https://github.com/gurkenlabs/litiengine/pull/922) and [0.11.0 dependency configuration](https://github.com/gurkenlabs/litiengine/blob/0.11.0/gradle/libs.versions.toml) show the change.

<span id="benefits"></span>

## Dependency and packaging changes {#migration}

| Concern | JInput setup | LITIENGINE’s input4j setup |
| --- | --- | --- |
| Dependencies | JInput’s Java artifact and a native binaries artifact or equivalent setup. | LITIENGINE declares `de.gurkenlabs:input4j` in its version catalog and resolves it from Maven Central. |
| Packaging | The application needs the JInput native binaries for its target platforms and must make them available to the JVM. | The input4j JAR calls system input APIs through Java FFM. There are no separate JNI binaries to ship for controllers. |
| Runtime | The application sets up the native library path when using separately extracted JInput binaries. | Use a Java runtime supported by your LITIENGINE version and pass `--enable-native-access=ALL-UNNAMED` when running on the classpath. |

Sources: [JInput setup](https://jinput.github.io/jinput/), [Maven Central dependency change](https://github.com/gurkenlabs/litiengine/commit/672af78e703e0a36ee45eadf434e0d1d53a086df), and [LITIENGINE gamepad documentation](https://docs.litiengine.com/player-input/gamepad-input/).

<span id="code-examples"></span>

## What changed in the polling loop? {#how-litiengine-uses-input4j}

JInput applications get controllers from `ControllerEnvironment`, call `Controller.poll()`, and read values from components or drain an event queue. With input4j, initialize a plugin with `InputDevices.init()`, enumerate controllers with `getAll()`, and call `InputDevice.poll()`. Polling updates component values and dispatches input4j’s registered callbacks.

LITIENGINE puts that work in its [gamepad manager](https://github.com/gurkenlabs/litiengine/blob/0.11.0/litiengine/src/main/java/de/gurkenlabs/litiengine/input/GamepadManager.java). LITIENGINE games can continue using the engine’s `Input.gamepads()` API. For a standalone example, see [Java game integration]({{ '/docs/java-game-integration.html' | relative_url }}).

## What should you retest when migrating?

Check how each controller maps its buttons and axes, verify hot-plug behavior on the backend you ship, and test rumble separately from input detection. The [compatibility guide]({{ '/docs/controller-compatibility.html' | relative_url }}) lists these by platform.
