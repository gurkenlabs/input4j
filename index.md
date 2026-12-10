---
layout: default
title: Java Gamepad and Joystick Library
description: Add gamepad and joystick input to Java 22+ applications on Windows, Linux, and macOS without bundling native binaries.
permalink: /
sitemap: true
---

<div class="hero">
  <div class="container">
    <img src="{{ '/assets/input4j_logo_x256.png' | relative_url }}" alt="input4j logo" class="hero-logo">
    <h1 class="hero-title">input<span class="logo-accent">4j</span><span class="sr-only"> - Java Gamepad and Controller Input Library</span></h1>
    <p class="hero-subtitle">Read gamepads and joysticks on Windows, Linux, and macOS from Java 22+.</p>
    <div class="hero-badges">
      <span class="badge" aria-label="Windows">{% include icon.html name="windows" %} Windows</span>
      <span class="badge" aria-label="Linux">{% include icon.html name="linux" %} Linux</span>
      <span class="badge" aria-label="macOS">{% include icon.html name="apple" %} macOS</span>
      <br>
      <span class="badge" aria-label="Java 22+">Java 22+</span>
      <span class="badge" aria-label="No Bundled Native Binaries">No Bundled Native Binaries</span>
      <span class="badge" aria-label="MIT License">MIT License</span>
    </div>
    <div class="hero-actions">
      <a href="#quickstart" class="btn btn-primary">Get Started</a>
      <a href="https://github.com/gurkenlabs/input4j" class="btn btn-secondary" target="_blank" rel="noopener">View on GitHub</a>
      <a href="{{ '/docs/' | relative_url }}" class="btn btn-ghost">Read Docs</a>
    </div>
  </div>
</div>

<div class="section">
  <div class="container">
    <p>input4j uses Java’s Foreign Function &amp; Memory API to call XInput, DirectInput, evdev, and IOKit. Add the JAR, poll controllers in your game loop, and read axes and buttons through one API.</p>
  </div>
</div>

<div class="section section-alt" id="quickstart">
  <div class="container">
    <h2 class="section-title">Quick Start</h2>
    {% include quickstart.html %}
  </div>
</div>

<div class="section section-alt" id="features">
  <div class="container">
    <h2 class="section-title">Features</h2>
    <div class="stats">
      <div class="stat-card">
        <div class="stat-value">100%</div>
        <div class="stat-label">Java Native</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">0</div>
        <div class="stat-label">Native Dependencies</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">3</div>
        <div class="stat-label">Platforms</div>
      </div>
      <div class="stat-card">
        <div class="stat-value">MIT</div>
        <div class="stat-label">Open Source</div>
      </div>
    </div>
  </div>
</div>

<div class="section">
  <div class="container">
    <h2 class="section-title">Why Use input4j?</h2>
    <div class="cards">
      <div class="card">
        <div class="card-icon" aria-label="Cross-Platform">{% include icon.html name="globe" %}</div>
        <h3 class="card-title">Cross-Platform</h3>
        <p class="card-text">Use one polling API across Windows, Linux, and macOS. Device support depends on the platform and driver.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="Modern Java API">{% include icon.html name="zap" %}</div>
        <h3 class="card-title">Modern Java API</h3>
        <p class="card-text">Calls the operating system’s input APIs through Java 22’s Foreign Function &amp; Memory API.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="Unified Input API">{% include icon.html name="gamepad-2" %}</div>
        <h3 class="card-title">Unified Input API</h3>
        <p class="card-text">Read button and axis values through a shared device and component API.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="No Bundled Native Binaries">{% include icon.html name="package" %}</div>
        <h3 class="card-title">No Bundled Native Binaries</h3>
        <p class="card-text">The library uses system APIs without shipping JNI libraries with your application.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="Event-Based & Polling">{% include icon.html name="radio" %}</div>
        <h3 class="card-title">Event-Based &amp; Polling</h3>
        <p class="card-text">Read the current state or register callbacks that fire when polling detects a change.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="Lightweight">{% include icon.html name="sparkles" %}</div>
        <h3 class="card-title">Lightweight</h3>
        <p class="card-text">Minimal footprint with no external dependencies. Designed for games, simulations, and applications.</p>
      </div>
    </div>
  </div>
</div>

<div class="section">
  <div class="container">
    <h2 class="section-title">Supported Platforms</h2>
    <p><a href="{{ '/docs/controller-compatibility.html' | relative_url }}">See controller compatibility, hot-plug, and rumble by platform</a>.</p>
    <div class="cards">
      <div class="card">
        <div class="card-icon" aria-label="Windows">{% include icon.html name="windows" %}</div>
        <h3 class="card-title">Windows</h3>
        <p class="card-text">XInput is the default. Choose DirectInput for devices that expose a DirectInput mode.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="Linux">{% include icon.html name="linux" %}</div>
        <h3 class="card-title">Linux</h3>
        <p class="card-text">Reads gamepad and joystick events through evdev. The process needs access to the relevant device node.</p>
      </div>
      <div class="card">
        <div class="card-icon" aria-label="macOS">{% include icon.html name="apple" %}</div>
        <h3 class="card-title">macOS</h3>
        <p class="card-text">Uses IOKit to discover HID gamepads and joysticks at startup.</p>
      </div>
    </div>
  </div>
</div>
