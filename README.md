# VEIL Client

A Fabric client-side project for Minecraft **1.21.11** (Java 21).

## Current status

This is the initial buildable project foundation. It currently registers a small module-state registry, provides `/veil list` and `/veil toggle <module>`, and persists enabled states in `.minecraft/config/veil/default.json`.

**The planned modules are not all implemented yet.** The GUI, actual feature renderers, waypoint storage and navigation, explored-area map, zoom behaviour, entity display, storage notes, HUD editor, macro editor and multi-profile import/export still need to be built and tested in-game. Module entries currently represent planned features, not completed functionality.

## Build

GitHub Actions builds on pushes to `main` and manual workflow dispatch. Download the remapped JAR from the workflow Artifacts section.

## Scope

VEIL is limited to ordinary client-side exploration and quality-of-life features. It will not include hidden-block X-ray, server-data exploitation, teleport exploits, anti-cheat bypasses or stealth features.
