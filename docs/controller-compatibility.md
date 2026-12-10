---
layout: guide
title: Java Gamepad and Steering Wheel Compatibility
description: Check input4j controller, steering wheel, hot-plug, and rumble support on Windows, Linux, and macOS.
permalink: /docs/controller-compatibility.html
breadcrumbs: true
sitemap: true
---

input4j {{ site.input4j_version }} supports game controllers through the operating system’s input APIs. Detection, input mapping, and rumble depend on the backend, driver, and controller mode.

| Platform and backend | Devices and detection | Hot-plug in {{ site.input4j_version }} | Rumble in {{ site.input4j_version }} |
| --- | --- | --- | --- |
| Windows XInput | Default on Windows. Reads devices exposed by the XInput driver, including Xbox-compatible gamepads. | Refreshes the device list during polling. | Uses the device’s XInput vibration motors when available. |
| Windows DirectInput | Select `WIN_DIRECTINPUT` for devices that expose DirectInput axes or buttons. | Devices are discovered at startup. | Effect support is incomplete. Check your device and driver before relying on it. |
| Linux evdev | Detects controllers based on the capabilities reported by `/dev/input/event*` devices. | Refreshes the device list during polling. | Requires write access and `FF_RUMBLE` or `FF_SINE` support. |
| macOS IOKit | Discovers HID gamepads and joysticks at startup. | Device-list refresh is unimplemented. Recreate the plugin after changing connected devices. | Uses controller-specific HID output reports. Support depends on the device. |

## Can I use a steering wheel?

Some wheels work for steering, pedals, and buttons. On Windows, try `InputDevices.init(InputDevices.InputLibrary.WIN_DIRECTINPUT)` if your wheel supports DirectInput. A wheel in XInput mode can expose steering and pedals through standard stick and trigger axes. On Linux, evdev recognizes wheel, throttle, and brake axis codes when the driver reports them. On macOS, the wheel must expose itself as a HID gamepad or joystick to pass the device filter.

Test steering and each pedal separately. Wheel force feedback depends on the driver and available effects. The library’s rumble API does not provide a general steering-torque or centering-spring API.

[See the steering-wheel compatibility discussion](https://github.com/gurkenlabs/input4j/issues/92).

## Hardware reports

These reports describe specific test setups. Results can vary with driver, connection mode, and operating system.

| Hardware | Report |
| --- | --- |
| Wired Xbox 360 Afterglow controller | Detected at startup on Fedora 44 and Ubuntu 26.04 in [the Linux hot-plug report](https://github.com/gurkenlabs/input4j/issues/79). |
| THEC64 USB Joystick (`1c59:0023`) | Buttons and axes were observed on Arch Linux in [the polling regression report](https://github.com/gurkenlabs/input4j/issues/85). The polling fix is included in {{ site.input4j_version }}. |
| GameSir controllers | [A Linux mapping report](https://github.com/gurkenlabs/input4j/issues/51) documents mapping differences between two GameSir controllers. |

If a device is missing, include its model, OS and driver mode, backend, and the inputs that do show up when you [open an issue](https://github.com/gurkenlabs/input4j/issues). For setup and a minimal polling example, see [Java game integration]({{ '/docs/java-game-integration.html' | relative_url }}).
