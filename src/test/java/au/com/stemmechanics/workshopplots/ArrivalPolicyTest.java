package au.com.stemmechanics.workshopplots;

import static au.com.stemmechanics.workshopplots.ArrivalPolicy.TeleportAction.*;
import static org.junit.jupiter.api.Assertions.assertEquals;
import org.junit.jupiter.api.Test;

class ArrivalPolicyTest {
    @Test void loginTeleportsResetTheWindowRegardlessOfDestination() {
        assertEquals(RESET_JOIN_WINDOW, ArrivalPolicy.teleport(true, false, true));
        assertEquals(RESET_JOIN_WINDOW, ArrivalPolicy.teleport(true, false, false));
    }
    @Test void successfulWorkshopArrivalAfterLoginTriggersAPlotCheck() {
        assertEquals(CHECK_ARRIVAL, ArrivalPolicy.teleport(false, false, true));
    }
    @Test void hubAndPlotSquaredsOwnClaimTeleportDoNotReenterTheFlow() {
        assertEquals(IGNORE, ArrivalPolicy.teleport(false, false, false));
        assertEquals(IGNORE, ArrivalPolicy.teleport(false, true, true));
    }
}
