# STEMCraft Workshop Plots

A small companion plugin targeting Paper 26.3 and PlotSquared 7.6.1. It does not require or inspect the main STEMCraft plugin. Geyser is only needed for Bedrock connections. The workshop’s GeyserOfflineShim, where used, is a separate plugin and is not a dependency of Workshop Plots.

## Build and setup

1. With Java 25 and Gradle, run `gradle clean build`. The plugin JAR is in `build/libs/`.
2. Install PlotSquared and its supported WorldEdit or FAWE dependency. Configure the creative workshop world as a full PlotSquared world. On a fresh Manunda server that can be the default world named `world`; do not point the helper at the hub.
3. Install the helper JAR. Its `config.yml` defaults to `world`, a three-second join settle window, and the `/plot home` tip for existing plot owners. Leave the message blank to hide it. Restart after edits.
4. Give ordinary workshop players PlotSquared's `plots.auto`, `plots.plot.1` and `plots.home` permissions in the workshop context. The helper runs PlotSquared's auto command as the player and does not grant operator access. Operators bypass the helper by default; test with a non-op account. Keep PlotSquared's own login-to-plot option off so existing owners are not moved by PlotSquared on login.

## Expected behaviour

- Login starts a three-second quiet window. Every successful teleport within that window resets it. At expiry the helper consults the player's actual world; hub arrivals are untouched.
- Later teleports into the configured world trigger a check, including same-world teleports, after the move is applied. A pending auto-claim briefly suppresses duplicate work from its resulting teleport.
- Existing owners are not moved. The optional message tells them how to visit their plot. First-time players get PlotSquared's own automatic claim and teleport. Plot ownership is per player UUID and world.
- If no plot area is present at the player's destination, no claim is attempted. A full workshop or absent permission is handled by PlotSquared.

## Workshop acceptance checks

On Paper 26.3 with the same Bedrock connection stack and PlotSquared build you will run, use two non-op accounts: fresh login in `world`, return with an existing plot, verify no duplicate claim, log out during the grace period, two successive log-in teleports to a hub, and a later teleport into `world`. Also confirm the two iPads cannot edit each other's plots.
