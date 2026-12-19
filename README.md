# STEMCraft Workshop Plots

A small companion plugin targeting Paper 26.3 and PlotSquared 7.6.1. It does not require or inspect the main STEMCraft plugin.

## Build and setup

1. With Java 25 and Gradle, run `gradle clean build`. The plugin JAR is in `build/libs/`.
2. Install PlotSquared and its supported WorldEdit or FAWE dependency. Configure the creative workshop world as a full PlotSquared world. On a fresh server that can be the default world named `world`; do not point the helper at the hub.
3. Put the [helper JAR](https://github.com/STEMMechanics/STEMCraftWorkshopPlots/releases/latest) in `plugins/` and start the server. See [Configuration](#configuration) if your plot world is not named `world`.
4. Give ordinary workshop players PlotSquared's `plots.auto`, `plots.plot.1` and `plots.home` permissions in the workshop context. The helper runs PlotSquared's auto command as the player and does not grant operator access. Operators bypass the helper by default; test with a non-op account. Keep PlotSquared's own login-to-plot option off so existing owners are not moved by PlotSquared on login.

## Configuration

On the first successful startup, the plugin creates `plugins/STEMCraftWorkshopPlots/config.yml` if it does not already exist. You do not need to create a file yourself. An existing file is kept.

```yaml
# Must already be a PlotSquared world. This plugin never generates or resets worlds.
world: world
# The grace period restarts after each non-cancelled teleport during login.
join-quiet-seconds: 3
# Empty text disables the tip.
existing-plot-message: 'Use /plot home to visit your plot.'
```

- `world`: The exact name of the existing PlotSquared world. Keep `world` if that is already your plot world; otherwise change it. The helper does not turn a normal world into a plot world. Players must arrive inside a PlotSquared area in the configured world.
- `join-quiet-seconds`: How long to wait after login or the last successful login teleport. Defaults to 3 seconds; values are limited to 1–30.
- `existing-plot-message`: Plain-text tip for players who already own a plot. Set it to `''` to turn the tip off.

Restart the server after editing the file. After startup, the helper logs one warning if the configured world is not loaded or has no registered PlotSquared areas. The warning includes the world name and where to fix the setting. Plot handling stays inactive until the player arrives in a valid area.

## Expected behaviour

- Login starts a three-second quiet window. Every successful teleport within that window resets it. At expiry the helper consults the player's actual world; hub arrivals are untouched.
- Later teleports into the configured world trigger a check, including same-world teleports, after the move is applied. A pending auto-claim briefly suppresses duplicate work from its resulting teleport.
- Existing owners are not moved. The optional message tells them how to visit their plot. First-time players get PlotSquared's own automatic claim and teleport. Plot ownership is per player UUID and world.
- If no plot area is present at the player's destination, no claim is attempted. A full workshop or absent permission is handled by PlotSquared.

## Workshop acceptance checks

On Paper 26.3 with the PlotSquared build you plan to run, use two non-op accounts: fresh login in `world`, return with an existing plot, verify no duplicate claim, log out during the grace period, two successive log-in teleports to a hub, and a later teleport into `world`. Also confirm players cannot edit each other's plots.
