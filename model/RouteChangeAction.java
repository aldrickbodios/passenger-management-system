package model;

/**
 * Represents a reversible network modification pushed onto CustomStack
 * to support "Undo Last Route Change" operations.
 */
public class RouteChangeAction {

    public enum ActionType {
        ADD_STOP,
        REMOVE_STOP,
        ADD_ROUTE,
        REMOVE_ROUTE,
        UPDATE_ROUTE_WEIGHTS,
        TOGGLE_ROUTE_STATUS
    }

    private final ActionType actionType;
    private final Stop affectedStop;
    private final Route affectedRoute;
    private final double previousDistanceKm;
    private final double previousTravelTimeMinutes;
    private final boolean previousOperationalState;

    private RouteChangeAction(ActionType actionType, Stop affectedStop, Route affectedRoute,
                              double previousDistanceKm, double previousTravelTimeMinutes,
                              boolean previousOperationalState) {
        this.actionType = actionType;
        this.affectedStop = affectedStop;
        this.affectedRoute = affectedRoute;
        this.previousDistanceKm = previousDistanceKm;
        this.previousTravelTimeMinutes = previousTravelTimeMinutes;
        this.previousOperationalState = previousOperationalState;
    }

    // --- Factory Methods for Clean Action Creation ---

    public static RouteChangeAction forStopChange(ActionType type, Stop stop) {
        if (type != ActionType.ADD_STOP && type != ActionType.REMOVE_STOP) {
            throw new IllegalArgumentException("Invalid ActionType for Stop change.");
        }
        if (stop == null) {
            throw new IllegalArgumentException("Affected stop cannot be null.");
        }
        return new RouteChangeAction(type, stop, null, 0, 0, stop.isActive());
    }

    public static RouteChangeAction forRouteChange(ActionType type, Route route) {
        if (type != ActionType.ADD_ROUTE && type != ActionType.REMOVE_ROUTE) {
            throw new IllegalArgumentException("Invalid ActionType for Route change.");
        }
        if (route == null) {
            throw new IllegalArgumentException("Affected route cannot be null.");
        }
        return new RouteChangeAction(type, null, route,
                route.getDistanceKm(), route.getTravelTimeMinutes(), route.isOperational());
    }

    public static RouteChangeAction forWeightUpdate(Route route, double oldDistanceKm, double oldTravelTimeMinutes) {
        if (route == null) {
            throw new IllegalArgumentException("Affected route cannot be null.");
        }
        return new RouteChangeAction(ActionType.UPDATE_ROUTE_WEIGHTS, null, route,
                oldDistanceKm, oldTravelTimeMinutes, route.isOperational());
    }

    public static RouteChangeAction forStatusToggle(Route route, boolean previousStatus) {
        if (route == null) {
            throw new IllegalArgumentException("Affected route cannot be null.");
        }
        return new RouteChangeAction(ActionType.TOGGLE_ROUTE_STATUS, null, route,
                route.getDistanceKm(), route.getTravelTimeMinutes(), previousStatus);
    }

    // --- Getters ---

    public ActionType getActionType() {
        return actionType;
    }

    public Stop getAffectedStop() {
        return affectedStop;
    }

    public Route getAffectedRoute() {
        return affectedRoute;
    }

    public double getPreviousDistanceKm() {
        return previousDistanceKm;
    }

    public double getPreviousTravelTimeMinutes() {
        return previousTravelTimeMinutes;
    }

    public boolean isPreviousOperationalState() {
        return previousOperationalState;
    }

    @Override
    public String toString() {
        String target = (affectedStop != null)
                ? affectedStop.getStopCode()
                : affectedRoute.getRouteCode();
        return String.format("%s (%s)", actionType, target);
    }
}
