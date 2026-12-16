package model;

import java.util.Objects;

/**
 * Represents a transit disruption or service advisory.
 * Implements Comparable so CustomMinHeap prioritizes lowest severity number first
 * (1 = CRITICAL, 2 = MAJOR, 3 = MINOR).
 */
public class ServiceAlert implements Comparable<ServiceAlert> {

    public static final int SEVERITY_CRITICAL = 1;
    public static final int SEVERITY_MAJOR = 2;
    public static final int SEVERITY_MINOR = 3;

    private static long sequenceCounter = 0;

    private final String alertId;
    private final int severity;
    private final String targetCode; // Affected Stop code or Route code
    private final String description;
    private final double delayPenaltyMinutes;
    private final boolean blocksTraffic;
    private final long sequenceNumber;

    public ServiceAlert(String alertId, int severity, String targetCode,
                        String description, double delayPenaltyMinutes, boolean blocksTraffic) {
        if (alertId == null || alertId.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert ID cannot be null or empty.");
        }
        if (severity < SEVERITY_CRITICAL || severity > SEVERITY_MINOR) {
            throw new IllegalArgumentException("Severity must be 1 (Critical), 2 (Major), or 3 (Minor).");
        }
        if (targetCode == null || targetCode.trim().isEmpty()) {
            throw new IllegalArgumentException("Target stop/route code cannot be null or empty.");
        }
        if (description == null || description.trim().isEmpty()) {
            throw new IllegalArgumentException("Alert description cannot be null or empty.");
        }
        if (delayPenaltyMinutes < 0) {
            throw new IllegalArgumentException("Delay penalty cannot be negative.");
        }

        this.alertId = alertId.trim().toUpperCase();
        this.severity = severity;
        this.targetCode = targetCode.trim().toUpperCase();
        this.description = description.trim();
        this.delayPenaltyMinutes = delayPenaltyMinutes;
        this.blocksTraffic = blocksTraffic;
        this.sequenceNumber = ++sequenceCounter;
    }

    public String getSeverityLabel() {
        switch (severity) {
            case SEVERITY_CRITICAL: return "CRITICAL";
            case SEVERITY_MAJOR: return "MAJOR";
            default: return "MINOR";
        }
    }

    // --- Getters ---

    public String getAlertId() {
        return alertId;
    }

    public int getSeverity() {
        return severity;
    }

    public String getTargetCode() {
        return targetCode;
    }

    public String getDescription() {
        return description;
    }

    public double getDelayPenaltyMinutes() {
        return delayPenaltyMinutes;
    }

    public boolean isBlocksTraffic() {
        return blocksTraffic;
    }

    @Override
    public int compareTo(ServiceAlert other) {
        if (other == null) {
            throw new IllegalArgumentException("Cannot compare to null ServiceAlert.");
        }
        int severityCmp = Integer.compare(this.severity, other.severity);
        if (severityCmp != 0) {
            return severityCmp;
        }
        // FIFO tie-breaker: earlier alerts with equal severity come first
        return Long.compare(this.sequenceNumber, other.sequenceNumber);
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof ServiceAlert)) return false;
        ServiceAlert that = (ServiceAlert) o;
        return alertId.equals(that.alertId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(alertId);
    }

    @Override
    public String toString() {
        String impact = blocksTraffic ? "BLOCKED" : String.format("+%.0f min penalty", delayPenaltyMinutes);
        return String.format("[%s | %s] Target: %s - %s (%s)",
                alertId, getSeverityLabel(), targetCode, description, impact);
    }
}
