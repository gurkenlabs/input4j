---
layout: default
title: Java Gamepad and Joystick Library
description: Add gamepad and joystick input to Java 22+ applications on Windows, Linux, and macOS without bundling native binaries.
permalink: /
sitemap: true
code_examples: [java, gradle]
---

<div class="hero">
  <div class="container">
    <img src="{{ '/assets/input4j_logo_x256.webp' | relative_url }}" alt="" class="hero-logo"
      width="256" height="256" fetchpriority="high">
    <h1 class="hero-title">input<span class="logo-accent">4j</span><span class="sr-only"> – Java Gamepad and Joystick Library</span></h1>
    <p class="hero-subtitle">Gamepad and joystick input for Java 22+ games and desktop applications.</p>
    <div class="hero-badges">
      <span class="badge"><span aria-hidden="true">{% include icon.html name="windows" %}</span> Windows</span>
      <span class="badge"><span aria-hidden="true">{% include icon.html name="linux" %}</span> Linux</span>
      <span class="badge"><span aria-hidden="true">{% include icon.html name="apple" %}</span> macOS</span>
    </div>
    <div class="hero-actions">
      <a href="#quickstart" class="btn btn-primary">Quick Start</a>
      <a href="{{ '/docs/' | relative_url }}" class="btn btn-secondary">Read the docs</a>
      <a href="https://github.com/gurkenlabs/input4j" class="btn btn-ghost" target="_blank" rel="noopener">View on GitHub</a>
    </div>
  </div>
</div>

<section class="section section-alt" id="quickstart" aria-labelledby="quickstart-title">
  <div class="container">
    <h2 class="section-title" id="quickstart-title">Quick Start</h2>
    {% include quickstart.html %}
  </div>
</section>

<section class="section" id="features" aria-labelledby="features-title">
  <div class="container">
    <h2 class="section-title" id="features-title">Controller input for Java 22+</h2>
    <p class="section-subtitle">input4j is an MIT-licensed library for gamepads and joysticks. It uses Java's
      Foreign Function &amp; Memory API to call the operating system's input APIs.</p>
    <div class="cards">
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="globe" %}</div>
        <h3 class="card-title">One controller API</h3>
        <p class="card-text">Discover connected controllers and read buttons and analog axes through the same
          API on Windows, Linux, and macOS. Check the components each controller exposes before mapping it.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="radio" %}</div>
        <h3 class="card-title">Polling and event callbacks</h3>
        <p class="card-text">Poll each frame for continuous controls such as movement and register callbacks
          for actions such as jumping. Callbacks run when polling detects a change.
          <a href="{{ '/docs/java-game-integration.html' | relative_url }}#game-loop">See the Java game-loop example</a>.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="package" %}</div>
        <h3 class="card-title">No bundled native libraries</h3>
        <p class="card-text">Add the JAR from Maven Central and use the controller drivers supplied by the
          operating system. <a href="{{ '/docs/cross-platform-java-input.html' | relative_url }}">See what changes
          when deploying without JNI</a>.</p>
      </div>
    </div>

    <aside class="admonition" aria-labelledby="migration-note-title">
      <h3 class="admonition-title" id="migration-note-title">Switching from JInput?</h3>
      <p>LITIENGINE moved to input4j in 0.11.0 and removed the separate JInput native packaging step.
        Its games still access controllers through <code>Input.gamepads()</code>.
        <a href="{{ '/docs/litiengine-input4j-migration.html' | relative_url }}">Read the LITIENGINE migration case study</a>.</p>
    </aside>
  </div>
</section>

<section class="section section-alt" aria-labelledby="platforms-title">
  <div class="container">
    <h2 class="section-title" id="platforms-title">Supported Platforms</h2>
    <div class="cards">
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="windows" %}</div>
        <h3 class="card-title">Windows</h3>
        <p class="card-text">Uses XInput by default for Xbox-compatible controllers. Choose the DirectInput
          backend when your device exposes a DirectInput mode.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="linux" %}</div>
        <h3 class="card-title">Linux</h3>
        <p class="card-text">Reads controller events through evdev. Your application needs permission to
          read the controller's <code>/dev/input/event*</code> device node.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-hidden="true">{% include icon.html name="apple" %}</div>
        <h3 class="card-title">macOS</h3>
        <p class="card-text">Uses IOKit to discover HID gamepads and joysticks at startup. Reinitialize
          the plugin after changing connected devices.</p>
      </div>
    </div>
    <div class="platform-actions">
      <p>Steering wheel input, hot-plug, and rumble vary by backend and controller.</p>
      <a class="btn btn-secondary" href="{{ '/docs/controller-compatibility.html' | relative_url }}">Compare controller support by platform</a>
    </div>
  </div>
</section>
