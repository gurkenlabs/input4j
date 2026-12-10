---
layout: guide
title: Java Gamepad and Steering Wheel Compatibility
description: Check input4j controller, steering wheel, hot-plug, and rumble support on Windows, Linux, and macOS.
permalink: /docs/controller-compatibility.html
breadcrumbs: true
sitemap: true
icon: sliders
sections:
  - { id: backend-support, title: "Support by backend" }
  - { id: can-i-use-a-steering-wheel, title: "Steering wheels" }
  - { id: hardware-reports, title: "Hardware reports" }
  - { id: troubleshoot, title: "Troubleshooting" }
---

<h2 id="backend-support">Support by backend</h2>

input4j {{ site.input4j_version }} supports game controllers through the operating system's input APIs. Detection, input mapping, and rumble depend on the backend, driver, and controller mode.

<div class="comparison-table" role="region" aria-labelledby="backend-support" tabindex="0">
  <table>
    <thead><tr><th scope="col">Backend</th><th scope="col">Detection</th><th scope="col">Hot-plug</th><th scope="col">Rumble</th></tr></thead>
    <tbody>
      <tr>
        <th scope="row">Windows · XInput</th>
        <td>Default. Reads devices exposed by the XInput driver, including Xbox-compatible gamepads.</td>
        <td>Refreshes through <code>getAll()</code> at the configured interval.</td>
        <td>Uses the device’s XInput vibration motors when available.</td>
      </tr>
      <tr>
        <th scope="row">Windows · DirectInput</th>
        <td>Select <code>WIN_DIRECTINPUT</code> for devices that expose DirectInput axes or buttons.</td>
        <td>Devices are discovered at startup.</td>
        <td>Effect support is incomplete and varies by device and driver.</td>
      </tr>
      <tr>
        <th scope="row">Linux · evdev</th>
        <td>Detects controllers based on capabilities reported by <code>/dev/input/event*</code> devices.</td>
        <td>Refreshes through <code>getAll()</code> at the configured interval.</td>
        <td>Requires write access and <code>FF_RUMBLE</code> or <code>FF_SINE</code> support.</td>
      </tr>
      <tr>
        <th scope="row">macOS · IOKit</th>
        <td>Discovers HID gamepads and joysticks at startup.</td>
        <td>Recreate the plugin after changing connected devices.</td>
        <td>Uses controller-specific HID output reports where supported.</td>
      </tr>
    </tbody>
  </table>
</div>

<h2 id="can-i-use-a-steering-wheel">Can I use a steering wheel?</h2>

Some wheels work for steering, pedals, and buttons. Test steering and each pedal separately.

<div class="guide-card-grid">
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="windows" %}</span>
    <h3>Windows</h3>
    <p>Try <code>InputDevices.init(InputDevices.InputLibrary.WIN_DIRECTINPUT)</code> if your wheel supports DirectInput. A wheel in XInput mode can expose steering and pedals through standard stick and trigger axes.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="linux" %}</span>
    <h3>Linux</h3>
    <p>evdev recognizes wheel, throttle, and brake axis codes when the driver reports them.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="apple" %}</span>
    <h3>macOS</h3>
    <p>The wheel must expose itself as a HID gamepad or joystick to pass the device filter.</p>
  </div>
</div>

<div class="admonition warning">
  <p class="admonition-title">Wheel force feedback</p>
  <p>Force feedback depends on the driver and available effects. The library’s rumble API does not provide a general steering-torque or centering-spring API.</p>
</div>

[See the steering-wheel compatibility discussion](https://github.com/gurkenlabs/input4j/issues/92).

<h2 id="hardware-reports">Hardware reports</h2>

These reports describe specific test setups. Results can vary with driver, connection mode, and operating system.

<div class="comparison-table" role="region" aria-labelledby="hardware-reports" tabindex="0">
  <table>
    <thead><tr><th scope="col">Hardware</th><th scope="col">Report</th></tr></thead>
    <tbody>
      <tr><th scope="row">Wired Xbox 360 Afterglow controller</th><td>Detected at startup on Fedora 44 and Ubuntu 26.04 in <a href="https://github.com/gurkenlabs/input4j/issues/79">the Linux hot-plug report</a>.</td></tr>
      <tr><th scope="row">THEC64 USB Joystick (<code>1c59:0023</code>)</th><td>Buttons and axes were observed on Arch Linux in <a href="https://github.com/gurkenlabs/input4j/issues/85">the polling regression report</a>. The polling fix is included in {{ site.input4j_version }}.</td></tr>
      <tr><th scope="row">GameSir controllers</th><td><a href="https://github.com/gurkenlabs/input4j/issues/51">A Linux mapping report</a> documents mapping differences between two GameSir controllers.</td></tr>
    </tbody>
  </table>
</div>

<h2 id="troubleshoot">Troubleshoot a missing controller</h2>

1. Check that the operating system recognizes the controller and note the connection mode.
2. Check the backend selection. On Linux, check whether your application can read the device’s event node.
3. Run the [polling example]({{ '/docs/java-game-integration.html' | relative_url }}#setup) and note which inputs work.

If the problem persists, [open an issue](https://github.com/gurkenlabs/input4j/issues) with the controller model, operating system, driver mode, backend, and the inputs that do show up.
