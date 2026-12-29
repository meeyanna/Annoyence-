<p align="center">
  <img src="docs/logo.png" alt="Annoyance logo" width="160">
</p>

<h1 align="center">Annoyance</h1>

<p align="center">
  A client-side Fabric mod for Minecraft 1.21.11 that makes your controls slightly unreliable.<br>
  Still playable, always at a small disadvantage.
</p>

## What it does

While you're in the world (never in menus or chat):

- **Dead keys:** some key presses do nothing.
- **Dead clicks:** some mouse clicks do nothing.
- **Wrong direction:** W/A/S/D sometimes send you the opposite way until you let go.
- **Mouse glitches:** for a few seconds at a time the mouse is rotated (left looks up), mirrored, drifting, sluggish or twitchy.
- **Random jumps** and **hotbar slips** (your selected slot moves by one).

Escape and the F keys always work.

## Controls

| Key | Action |
|-----|--------|
| **F7** | Open the settings menu (on/off, levels 1-5, a slider for every effect) |
| **F8** | Quick on/off |

Moving any slider switches to **Custom**. A slider all the way to the left turns that effect off.

## Levels

| | 1 | 2 (default) | 3 | 4 | 5 |
|---|---|---|---|---|---|
| Keys fail | 2% | 6% | 10% | 16% | 25% |
| Clicks fail | 2% | 5% | 8% | 12% | 20% |
| Wrong direction | 4% | 10% | 18% | 28% | 40% |
| Mouse glitch every | 75s | 30s | 20s | 12s | 7s |
| Glitch length | 1.5s | 2.5s | 3s | 3.5s | 4s |
| Random jump every | 120s | 45s | 30s | 18s | 10s |
| Hotbar slip every | 180s | 60s | 40s | 22s | 12s |

Times are averages. Settings are saved to `config/annoyance.properties`.

## Install

1. Install [Fabric Loader](https://fabricmc.net/use/) for Minecraft **1.21.11** (Java 21).
2. Put `annoyance-1.4.1+1.21.11.jar` in your `.minecraft/mods` folder.

Fabric API is not required. The mod is client-only, so it works on servers without anything installed on the server side.

## Build from source

Needs only a JDK 21:

```sh
sh build.sh
```

This produces `annoyance-1.4.1+1.21.11.jar`. The `stubs/` folder holds compile-time placeholders for the game classes (never shipped), and the source uses Fabric's intermediary names (for example `class_309` is `Keyboard`).

## Notes

- It only changes your own input. Check a server's rules before using client mods there.
- Built against Fabric's intermediary mappings without launching the game in the build environment, so please open an issue with your `logs/latest.log` if something crashes.
