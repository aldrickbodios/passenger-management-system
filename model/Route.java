package model;

import java.util.Objects;

public class Route {

    private final String routeCode;
    private final Stop source;
    private final Stop destination;
    private double distanceKm;
    private double travelTimeMinutes;
    private String lineName;
    private boolean operational;

    public Route(String routeCode, Stop source, Stop destination,
                 double distanceKm, double travelTimeMinutes, String lineName) {
        if (routeCode == null || routeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }
        if (source == null || destination == null) {
            throw new IllegalArgumentException("Source and destination stops cannot be null.");
        }
        if (source.equals(destination)) {
            throw new IllegalArgumentException("Source and destination stops must be different.");
        }
        if (distanceKm <= 0 || travelTimeMinutes <= 0) {
            throw new IllegalArgumentException("Distance and travel time must be positive.");
        }

        this.routeCode = routeCode.trim().toUpperCase();
        this.source = source;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.travelTimeMinutes = travelTimeMinutes;
        this.lineName = (lineName == null || lineName.trim().isEmpty()) ? "General Line" : lineName.trim();
        this.operational = true;
    }

    // --- Getters & Setters ---

    public String getRouteCode() {
        return routeCode;
    }

    public Stop getSource() {
        return source;
    }

    public Stop getDestination() {
        return destination;
    }

    public double getDistanceKm() {
        return distanceKm;
    }

    public void setDistanceKm(double distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Distance must be positive.");
        }
        this.distanceKm = distanceKm;
    }

    public double getTravelTimeMinutes() {
        return travelTimeMinutes;
    }

    public void setTravelTimeMinutes(double travelTimeMinutes) {
        if (travelTimeMinutes <= 0) {
            throw new IllegalArgumentException("Travel time must be positive.");
        }
        this.travelTimeMinutes = travelTimeMinutes;
    }

    public String getLineName() {
        return lineName;
    }

    public void setLineName(String lineName) {
        if (lineName == null || lineName.trim().isEmpty()) {
            throw new IllegalArgumentException("Line name cannot be null or empty.");
        }
        this.lineName = lineName.trim();
    }

    public boolean isOperational() {
        return operational && source.isActive() && destination.isActive();
    }

    public void setOperational(boolean operational) {
        this.operational = operational;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Route)) return false;
        Route route = (Route) o;
        return routeCode.equals(route.routeCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(routeCode);
    }

    @Override
    public String toString() {
        return String.format("%s [%s]: %s -> %s (%.1f km, %.0f min)%s",
                routeCode,
                lineName,
                source.getStopCode(),
                destination.getStopCode(),
                distanceKm,
                travelTimeMinutes,
                isOperational() ? "" : " [SUSPENDED]");
    }
}
