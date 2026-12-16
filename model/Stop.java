package model;

import structures.Queue;
import java.util.Objects;

/**
 * Represents a transit stop or terminal (a vertex in the transit graph).
 * Manages an internal FIFO boarding queue of waiting passengers.
 */
public class Stop {

    private final String stopCode;
    private String name;
    private double x;
    private double y;
    private boolean active;
    private final Queue<Passenger> boardingQueue;

    public Stop(String stopCode, String name, double x, double y) {
        if (stopCode == null || stopCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Stop code cannot be null or empty.");
        }
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Stop name cannot be null or empty.");
        }

        this.stopCode = stopCode.trim().toUpperCase();
        this.name = name.trim();
        this.x = x;
        this.y = y;
        this.active = true;
        this.boardingQueue = new Queue<>();
    }

    // --- Boarding Queue Operations ---

    public void enqueuePassenger(Passenger passenger) {
        if (passenger == null) {
            throw new IllegalArgumentException("Cannot enqueue a null passenger.");
        }
        boardingQueue.enqueue(passenger);
    }

    public Passenger dequeuePassenger() {
        return boardingQueue.dequeue();
    }

    public Passenger peekNextPassenger() {
        return boardingQueue.peek();
    }

    public int getWaitingCount() {
        return boardingQueue.size();
    }

    public boolean hasWaitingPassengers() {
        return !boardingQueue.isEmpty();
    }

    // --- Heuristic Distance Helper (for A* / Route Recommender) ---

    /**
     * Computes straight-line Euclidean distance to another stop.
     */
    public double distanceTo(Stop other) {
        if (other == null) {
            throw new IllegalArgumentException("Target stop cannot be null.");
        }
        double dx = this.x - other.x;
        double dy = this.y - other.y;
        return Math.hypot(dx, dy);
    }

    // --- Getters & Setters ---

    public String getStopCode() {
        return stopCode;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Stop name cannot be null or empty.");
        }
        this.name = name.trim();
    }

    public double getX() {
        return x;
    }

    public void setX(double x) {
        this.x = x;
    }

    public double getY() {
        return y;
    }

    public void setY(double y) {
        this.y = y;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Queue<Passenger> getBoardingQueue() {
        return boardingQueue;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Stop)) return false;
        Stop stop = (Stop) o;
        return stopCode.equals(stop.stopCode);
    }

    @Override
    public int hashCode() {
        return Objects.hash(stopCode);
    }

    @Override
    public String toString() {
        return String.format("%s (%s) [Waiting: %d%s]",
                stopCode, name, boardingQueue.size(), active ? "" : " - CLOSED");
    }
}
