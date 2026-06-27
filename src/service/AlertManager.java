package service;

import factory.AlertFactory;
import model.Alert;
import model.Asteroid;
import java.util.ArrayList;
import java.util.List;

/**
 * AlertManager - Creates and manages the alert history.
 * Demonstrates service layer in MVC and use of Factory pattern.
 */
public class AlertManager {

    // In-memory alert history using ArrayList
    private List<Alert> alertList;

    public AlertManager() {
        this.alertList = new ArrayList<>();
    }

    /**
     * Create an alert for the given asteroid using the AlertFactory.
     * Alert severity is derived from the asteroid's threat level.
     */
    public Alert createAlert(Asteroid asteroid) {
        String severity = asteroid.getThreatLevel();
        Alert alert = AlertFactory.createAlert(severity, asteroid.getName(),
                                               asteroid.getDistanceFromEarth());
        alertList.add(alert);
        return alert;
    }

    /**
     * Create an alert with an explicit severity (used by controller).
     */
    public Alert createAlert(String asteroidName, String severity, double distanceKm) {
        Alert alert = AlertFactory.createAlert(severity, asteroidName, distanceKm);
        alertList.add(alert);
        return alert;
    }

    /**
     * Return the full alert history list.
     */
    public List<Alert> getAlertHistory() {
        return alertList;
    }

    /**
     * Serialize the alert history to a JSON array string.
     */
    public String getAlertHistoryJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < alertList.size(); i++) {
            sb.append(alertList.get(i).toJson());
            if (i < alertList.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
