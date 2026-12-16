package model;

import structures.LinkedList;
import java.util.Objects;

/**
 * Represents a transit passenger/commuter.
 * Uses a CustomLinkedList to maintain chronological trip history in O(1) append time.
 */
public class Passenger {

    private final String passengerId;
    private String name;
    private Stop currentStop;
    private Stop destinationStop;
    private final LinkedList<TripRecord> tripHistory;

    public Passenger(String passengerId, String name, Stop currentStop, Stop destinationStop) {
        if (passengerId == null || passengerId.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger ID cannot be null or empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name cannot be null or empty.");
        }
        if (currentStop == null || destinationStop == null) {
            throw new IllegalArgumentException("Current stop and destination stop cannot be null.");
        }

        this.passengerId = passengerId.trim().toUpperCase();
        this.name = name.trim();
        this.currentStop = currentStop;
        this.destinationStop = destinationStop;
        this.tripHistory = new LinkedList<>();
    }

    // --- Trip & Movement Operations ---

    /**
     * Records a completed route leg and updates the passenger's current stop.
     * Time: O(1) via CustomLinkedList.addLast()
     */
    public void completeLeg(Route route, String timestamp) {
        if (route == null) {
            throw new IllegalArgumentException("Route cannot be null.");
        }
        if (!route.getSource().equals(this.currentStop)) {
            throw new IllegalStateException("Passenger is at " + currentStop.getStopCode()
                    + ", cannot board route starting at " + route.getSource().getStopCode());
        }

        TripRecord record = new TripRecord(route, timestamp);
        tripHistory.addLast(record);
        this.currentStop = route.getDestination();
    }

    public boolean hasReachedDestination() {
        return currentStop.equals(destinationStop);
    }

    public int getCompletedLegsCount() {
        return tripHistory.size();
    }

    public double getTotalDistanceTraveled() {
        double total = 0.0;
        for (TripRecord record : tripHistory) {
            total += record.getDistanceKm();
        }
        return total;
    }

    public double getTotalTravelMinutes() {
        double total = 0.0;
        for (TripRecord record : tripHistory) {
            total += record.getDurationMinutes();
        }
        return total;
    }

    // --- Getters & Setters ---

    public String getPassengerId() {
        return passengerId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Passenger name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public Stop getCurrentStop() {
        return currentStop;
    }

    public void setCurrentStop(Stop currentStop) {
        if (currentStop == null) {
            throw new IllegalArgumentException("Current stop cannot be null.");
        }
        this.currentStop = currentStop;
    }

    public Stop getDestinationStop() {
        return destinationStop;
    }

    public void setDestinationStop(Stop destinationStop) {
        if (destinationStop == null) {
            throw new IllegalArgumentException("Destination stop cannot be null.");
        }
        this.destinationStop = destinationStop;
    }

    public LinkedList<TripRecord> getTripHistory() {
        return tripHistory;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Passenger)) return false;
        Passenger passenger = (Passenger) o;
        return passengerId.equals(passenger.passengerId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(passengerId);
    }

    @Override
    public String toString() {
        String status = hasReachedDestination() ? "ARRIVED" : "Heading to " + destinationStop.getStopCode();
        return String.format("%s - %s [At: %s | %s | Legs: %d]",
                passengerId, name, currentStop.getStopCode(), status, tripHistory.size());
    }
}
