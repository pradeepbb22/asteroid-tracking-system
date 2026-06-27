package model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 * Alert - Represents a system alert when an asteroid is dangerous.
 * Demonstrates encapsulation.
 */
public class Alert {

    private String alertId;
    private String alertMessage;
    private String alertTime;
    private String severity;    // LOW, MEDIUM, HIGH, CRITICAL
    private String asteroidName;

    public Alert(String alertId, String asteroidName, String severity, String alertMessage) {
        this.alertId = alertId;
        this.asteroidName = asteroidName;
        this.severity = severity;
        this.alertMessage = alertMessage;
        this.alertTime = LocalDateTime.now()
                .format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss"));
    }

    /**
     * Generate and print the alert to console.
     */
    public void generateAlert() {
        System.out.println("=== ALERT GENERATED ===");
        System.out.println("ID      : " + alertId);
        System.out.println("Asteroid: " + asteroidName);
        System.out.println("Severity: " + severity);
        System.out.println("Message : " + alertMessage);
        System.out.println("Time    : " + alertTime);
        System.out.println("=======================");
    }

    /**
     * Display a short summary of this alert.
     */
    public void displayAlert() {
        System.out.println("[" + severity + "] " + alertMessage + " (" + alertTime + ")");
    }

    /**
     * Serialize this alert to a JSON string.
     */
    public String toJson() {
        return "{"
            + "\"alertId\":\"" + alertId + "\","
            + "\"asteroidName\":\"" + asteroidName + "\","
            + "\"severity\":\"" + severity + "\","
            + "\"alertMessage\":\"" + escapeJson(alertMessage) + "\","
            + "\"alertTime\":\"" + alertTime + "\""
            + "}";
    }

    /** Escape double quotes inside a JSON string value. */
    private String escapeJson(String s) {
        return s == null ? "" : s.replace("\"", "\\\"");
    }

    // --- Getters and Setters (Encapsulation) ---

    public String getAlertId() { return alertId; }
    public String getAlertMessage() { return alertMessage; }
    public void setAlertMessage(String alertMessage) { this.alertMessage = alertMessage; }
    public String getAlertTime() { return alertTime; }
    public String getSeverity() { return severity; }
    public void setSeverity(String severity) { this.severity = severity; }
    public String getAsteroidName() { return asteroidName; }
}
