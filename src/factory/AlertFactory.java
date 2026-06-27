package factory;

import model.Alert;

/**
 * AlertFactory - Factory Pattern.
 * Creates Alert objects of different severity levels.
 * Hides object creation details from the caller.
 */
public class AlertFactory {

    private static int alertCounter = 1;

    /**
     * Factory method: creates the correct Alert type based on severity string.
     * @param severity  "LOW", "MEDIUM", "HIGH", or "CRITICAL"
     * @param asteroidName  Name of the asteroid triggering the alert.
     * @param distanceKm    Current distance from Earth in km.
     * @return  A new Alert object.
     */
    public static Alert createAlert(String severity, String asteroidName, double distanceKm) {
        String alertId = "ALT-" + String.format("%03d", alertCounter++);
        String message = buildMessage(severity, asteroidName, distanceKm);
        Alert alert = new Alert(alertId, asteroidName, severity, message);
        alert.generateAlert();
        return alert;
    }

    /** Convenience method: creates a LOW severity alert. */
    public static Alert createLowAlert(String asteroidName, double distanceKm) {
        return createAlert("LOW", asteroidName, distanceKm);
    }

    /** Convenience method: creates a MEDIUM severity alert. */
    public static Alert createMediumAlert(String asteroidName, double distanceKm) {
        return createAlert("MEDIUM", asteroidName, distanceKm);
    }

    /** Convenience method: creates a HIGH severity alert. */
    public static Alert createHighAlert(String asteroidName, double distanceKm) {
        return createAlert("HIGH", asteroidName, distanceKm);
    }

    /** Convenience method: creates a CRITICAL severity alert. */
    public static Alert createCriticalAlert(String asteroidName, double distanceKm) {
        return createAlert("CRITICAL", asteroidName, distanceKm);
    }

    /**
     * Build a human-readable alert message based on severity.
     */
    private static String buildMessage(String severity, String asteroidName, double distanceKm) {
        String dist = String.format("%,.0f", distanceKm);
        switch (severity) {
            case "LOW":
                return asteroidName + " is at " + dist + " km. Routine monitoring active.";
            case "MEDIUM":
                return asteroidName + " is at " + dist + " km. Increased monitoring required.";
            case "HIGH":
                return asteroidName + " is at " + dist + " km. HIGH RISK — immediate observation needed!";
            case "CRITICAL":
                return asteroidName + " is at " + dist + " km. CRITICAL — emergency protocols initiated!";
            default:
                return asteroidName + " detected at " + dist + " km.";
        }
    }
}
