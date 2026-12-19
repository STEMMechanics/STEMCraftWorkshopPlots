package au.com.stemmechanics.workshopplots;

import java.util.Optional;
import java.util.function.BooleanSupplier;

final class WorldConfiguration {
    private static final String CONFIG = "plugins/STEMCraftWorkshopPlots/config.yml";

    static Optional<String> warning(String world, boolean loaded, BooleanSupplier hasPlotArea) {
        if (!loaded) {
            return Optional.of("Configured workshop world '%s' is not loaded. Load it or check 'world' in %s."
                .formatted(world, CONFIG));
        }
        if (!hasPlotArea.getAsBoolean()) {
            return Optional.of("Configured workshop world '%s' has no registered PlotSquared areas. "
                .concat("Set up a plot area or check 'world' in %s.").formatted(world, CONFIG));
        }
        return Optional.empty();
    }

    private WorldConfiguration() {}
}
