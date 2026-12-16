package model;

import java.util.Objects;

/**
 * Represents a scheduled vehicle departure at a specific stop along a route.
 * Default Comparable ordering sorts chronologically by departureMinutes, then by routeCode.
 */
public class TimetableRecord implements Comparable<TimetableRecord> {

    private final String scheduleId;
    private final String routeCode;
    private final String stopCode;
    private final String destinationName;
    private final int departureMinutes; // Minutes from 00:00 (e.g., 450 = 07:30)
    private final int durationMinutes;

    public TimetableRecord(String scheduleId, String routeCode, String stopCode,
                           String destinationName, int departureMinutes, int durationMinutes) {
        if (scheduleId == null || scheduleId.trim().isEmpty()) {
            throw new IllegalArgumentException("Schedule ID cannot be null or empty.");
        }
        if (routeCode == null || routeCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Route code cannot be null or empty.");
        }
        if (stopCode == null || stopCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Stop code cannot be null or empty.");
        }
        if (departureMinutes < 0 || departureMinutes >= 1440) {
            throw new IllegalArgumentException("Departure minutes must be between 0 and 1439.");
        }
        if (durationMinutes <= 0) {
            throw new IllegalArgumentException("Duration must be positive.");
        }

        this.scheduleId = scheduleId.trim().toUpperCase();
        this.routeCode = routeCode.trim().toUpperCase();
        this.stopCode = stopCode.trim().toUpperCase();
        this.destinationName = (destinationName == null || destinationName.trim().isEmpty())
                ? "Unknown" : destinationName.trim();
        this.departureMinutes = departureMinutes;
        this.durationMinutes = durationMinutes;
    }

    /**
     * Converts HH:MM (24-hour format) into minutes from midnight.
     */
    public static int parseTimeToMinutes(String hhmm) {
        if (hhmm == null || !hhmm.matches("\\d{1,2}:\\d{2}")) {
            throw new IllegalArgumentException("Time must be in HH:MM format.");
        }
        String[] parts = hhmm.split(":");
        int hours = Integer.parseInt(parts[0]);
        int mins = Integer.parseInt(parts[1]);
        if (hours < 0 || hours > 23 || mins < 0 || mins > 59) {
            throw new IllegalArgumentException("Invalid 24-hour time: " + hhmm);
        }
        return hours * 60 + mins;
    }

    public String getFormattedDepartureTime() {
        int hours = departureMinutes / 60;
        int mins = departureMinutes % 60;
        return String.format("%02d:%02d", hours, mins);
    }

    // --- Getters ---

    public String getScheduleId() {
        return scheduleId;
    }

    public String getRouteCode() {
        return routeCode;
    }

    public String getStopCode() {
        return stopCode;
    }

    public String getDestinationName() {
        return destinationName;
    }

    public int getDepartureMinutes() {
        return departureMinutes;
    }

    public int getDurationMinutes() {
        return durationMinutes;
    }

    @Override
    public int compareTo(TimetableRecord other) {
        int timeCmp = Integer.compare(this.departureMinutes, other.departureMinutes);
        if (timeCmp != 0) {
            return timeCmp;
        }
        return this.routeCode.compareTo(other.routeCode);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof TimetableRecord)) return false;
        TimetableRecord that = (TimetableRecord) o;
        return scheduleId.equals(that.scheduleId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(scheduleId);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | Departs %s from %s -> %s (%d min)",
                scheduleId, routeCode, getFormattedDepartureTime(),
                stopCode, destinationName, durationMinutes);
    }
}
