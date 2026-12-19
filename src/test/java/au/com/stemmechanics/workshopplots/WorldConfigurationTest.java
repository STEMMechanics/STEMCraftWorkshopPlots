package au.com.stemmechanics.workshopplots;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.fail;
import org.junit.jupiter.api.Test;

class WorldConfigurationTest {
    @Test void missingWorldWarnsWithoutLookingUpAreas() {
        String warning = WorldConfiguration.warning("typo", false, () -> fail("world is not loaded"))
            .orElseThrow();
        assertTrue(warning.contains("'typo' is not loaded"));
        assertTrue(warning.contains("plugins/STEMCraftWorkshopPlots/config.yml"));
    }

    @Test void existingWorldWithoutPlotsWarnsWithSetupAdvice() {
        String warning = WorldConfiguration.warning("world", true, () -> false).orElseThrow();
        assertTrue(warning.contains("'world' has no registered PlotSquared areas"));
        assertTrue(warning.contains("Set up a plot area"));
    }

    @Test void registeredPlotWorldIsQuiet() {
        assertTrue(WorldConfiguration.warning("world", true, () -> true).isEmpty());
    }
}
