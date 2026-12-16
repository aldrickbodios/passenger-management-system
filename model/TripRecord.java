package model;

/**
 * Represents a single completed travel leg in a passenger's trip history.
 */
public class TripRecord {

    private final String routeCode;
    private final String lineName;
    private final String originStopCode;
    private final String destinationStopCode;
    private final double distanceKm;
    private final double durationMinutes;
    private final String timestamp;

    public TripRecord(Route route, String timestamp) {
        if (route == null) {
            throw new IllegalArgumentException("Route cannot be null.");
        }
        this.routeCode = route.getRouteCode();
        this.lineName = route.getLineName();
        this.originStopCode = route.getSource().getStopCode();
        this.destinationStopCode = route.getDestination().getStopCode();
        this.distanceKm = route.getDistanceKm();
        this.durationMinutes = route.getTravelTimeMinutes();
        this.timestamp = (timestamp == null || timestamp.trim().isEmpty()) ? "N/A" : timestamp.trim();
    }

    public TripRecord(String routeCode, String lineName, String originStopCode,
                      String destinationStopCode, double distanceKm,
                      double durationMinutes, String timestamp) {
        if (routeCode == null || routeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }
        if (originStopCode == null || destinationStopCode == null) {
            throw new IllegalArgumentException("Origin and destination stop codes cannot be null.");
        }
        this.routeCode = routeCode.trim().toUpperCase();
        this.lineName = (lineName == null) ? "General Line" : lineName.trim();
        this.originStopCode = originStopCode.trim().toUpperCase();
        this.destinationStopCode = destinationStopCode.trim().toUpperCase();
        this.distanceKm = distanceKm;
        this.durationMinutes = durationMinutes;
        this.timestamp = (timestamp == null || timestamp.trim().isEmpty()) ? "N/A" : timestamp.trim();
    }

    // --- Getters ---

    public String getRouteCode() {
        return routeCode;
    }

    public String getLineName() {
        return lineName;
    }

    public String getOriginStopCode() {
        return originStopCode;
    }

    public String getDestinationStopCode() {
        return destinationStopCode;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public double getDurationMinutes() {
        return durationMinutes;
    }

    public String getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s (%s): %s -> %s (%.1f km, %.0f min)",
                timestamp, routeCode, lineName, originStopCode,
                destinationStopCode, distanceKm, durationMinutes);
    }
}
