package au.com.stemmechanics.workshopplots;

final class ArrivalPolicy {
    enum TeleportAction { RESET_JOIN_WINDOW, CHECK_ARRIVAL, IGNORE }

    static TeleportAction teleport(boolean joining, boolean claiming, boolean destinationIsWorkshop) {
        if (joining) return TeleportAction.RESET_JOIN_WINDOW;
        if (claiming || !destinationIsWorkshop) return TeleportAction.IGNORE;
        return TeleportAction.CHECK_ARRIVAL;
    }

    private ArrivalPolicy() {}
}
