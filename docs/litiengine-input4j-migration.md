---
layout: guide
title: Migrating from JInput to input4j in LITIENGINE
description: How LITIENGINE 0.11.0 replaced JInput with input4j and removed the separate native packaging step for gamepad support.
permalink: /docs/litiengine-input4j-migration.html
breadcrumbs: true
sitemap: true
code_examples: [java]
icon: git-fork
sections:
  - { id: background, title: "What changed" }
  - { id: migration, title: "Dependencies and deployment" }
  - { id: code-examples, title: "Polling before and after" }
  - { id: how-litiengine-uses-input4j, title: "Engine integration" }
  - { id: what-should-you-retest-when-migrating, title: "What to retest" }
---

<h2 id="background">What changed in LITIENGINE 0.11.0?</h2>

**LITIENGINE 0.11.0 was the first tagged release in the 0.11 series to use input4j for gamepad input.** The engine replaced its JInput-backed controller implementation, kept gamepad handling behind `Input.gamepads()`, and dropped the separate JInput native packaging step.

<div class="guide-card-grid">
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="package" %}</span>
    <h3>Simpler controller packaging</h3>
    <p>Applications need the Java artifact and the operating system’s input libraries. There are no separate JNI binaries to ship for controllers.</p>
  </div>
  <div class="guide-detail">
    <span class="guide-icon" aria-hidden="true">{% include icon.html name="gamepad-2" %}</span>
    <h3>Same engine entry point</h3>
    <p>LITIENGINE manages the input backend behind <code>Input.gamepads()</code>.</p>
  </div>
</div>

See the [migration PR](https://github.com/gurkenlabs/litiengine/pull/922) and [0.11.0 dependency configuration](https://github.com/gurkenlabs/litiengine/blob/0.11.0/gradle/libs.versions.toml).

<span id="benefits"></span>

<h2 id="migration">Dependency and packaging changes</h2>

<div class="comparison-table" role="region" aria-labelledby="migration" tabindex="0">
  <table>
    <thead><tr><th scope="col">Concern</th><th scope="col">JInput setup</th><th scope="col">LITIENGINE’s input4j setup</th></tr></thead>
    <tbody>
      <tr>
        <th scope="row">Dependencies</th>
        <td>JInput’s Java artifact and a native binaries artifact or equivalent setup.</td>
        <td>LITIENGINE declares <code>de.gurkenlabs:input4j</code> in its version catalog and resolves it from Maven Central.</td>
      </tr>
      <tr>
        <th scope="row">Packaging</th>
        <td>Package the JInput native binaries for each target platform and make them available to the JVM.</td>
        <td>The input4j JAR calls system input APIs through Java FFM.</td>
      </tr>
      <tr>
        <th scope="row">Runtime</th>
        <td>Configure a native library path when using separately extracted JInput binaries.</td>
        <td>Use the Java runtime supported by your LITIENGINE version and pass <code>--enable-native-access=ALL-UNNAMED</code> when running on the classpath.</td>
      </tr>
    </tbody>
  </table>
</div>

See [JInput setup](https://jinput.github.io/jinput/) and LITIENGINE’s [Maven Central dependency configuration change](https://github.com/gurkenlabs/litiengine/commit/672af78e703e0a36ee45eadf434e0d1d53a086df).

<h2 id="code-examples">Polling before and after</h2>

JInput gets controllers from `ControllerEnvironment`. With input4j, create the plugin once, poll its devices during the game loop, and close the plugin when the application exits.

{% capture jinput_example %}
import net.java.games.input.ControllerEnvironment;

for (var controller : ControllerEnvironment.getDefaultEnvironment().getControllers()) {
    controller.poll();
}
{% endcapture %}
{% include guide-code.html title="JInput · discover and poll" code=jinput_example %}

{% capture input4j_example %}
import de.gurkenlabs.input4j.InputDevices;

try (var devices = InputDevices.init()) {
    if (devices != null) {
        for (var controller : devices.getAll()) {
            controller.poll();
        }
    }
}
{% endcapture %}
{% include guide-code.html title="input4j · one polling pass" code=input4j_example %}

After polling, input4j exposes current component values and dispatches any changed inputs to registered listeners. See [Java game integration]({{ '/docs/java-game-integration.html' | relative_url }}#game-loop) for a continuous loop.

<h2 id="how-litiengine-uses-input4j">How LITIENGINE uses input4j</h2>

LITIENGINE puts discovery and polling in its [gamepad manager](https://github.com/gurkenlabs/litiengine/blob/0.11.0/litiengine/src/main/java/de/gurkenlabs/litiengine/input/GamepadManager.java). LITIENGINE games can continue using the engine’s `Input.gamepads()` API. See the [LITIENGINE gamepad documentation](https://docs.litiengine.com/player-input/gamepad-input/) for application examples.

<h2 id="what-should-you-retest-when-migrating">What should you retest when migrating?</h2>

- Check the mapping for each controller’s buttons and axes.
- Verify hot-plug behavior on the backend you ship.
- Test rumble separately from input detection.

The [compatibility guide]({{ '/docs/controller-compatibility.html' | relative_url }}) lists these by platform.
