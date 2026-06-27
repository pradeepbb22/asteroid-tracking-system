package model;

import interfaces.Trackable;

/**
 * Asteroid - Subclass of SpaceObject, implements Trackable.
 * Demonstrates inheritance, encapsulation, polymorphism.
 */
public class Asteroid extends SpaceObject implements Trackable {

    private double distanceFromEarth;  // in km
    private String threatLevel;        // LOW, MEDIUM, HIGH, CRITICAL
    private String status;             // Tracked, Monitored, Warning, Critical, Archived

    public Asteroid(String asteroidId, String name, double diameter,
                    double velocity, double distanceFromEarth) {
        super(asteroidId, name, diameter, velocity);
        this.distanceFromEarth = distanceFromEarth;
        this.status = "Tracked";
        this.threatLevel = calculateThreatLevel();
    }

    /**
     * Calculates threat level based on distance from Earth.
     * Overrides abstract method from SpaceObject (polymorphism).
     */
    @Override
    public String calculateThreatLevel() {
        if (distanceFromEarth < 500000) {
            return "CRITICAL";
        } else if (distanceFromEarth < 2000000) {
            return "HIGH";
        } else if (distanceFromEarth < 10000000) {
            return "MEDIUM";
        } else {
            return "LOW";
        }
    }

    /**
     * Returns a formatted detail string for this asteroid.
     * Overrides abstract method from SpaceObject.
     */
    @Override
    public String getDetails() {
        return "Asteroid[" + objectId + "] " + name
                + " | Diameter: " + diameter + " km"
                + " | Velocity: " + velocity + " km/s"
                + " | Distance: " + distanceFromEarth + " km"
                + " | Threat: " + threatLevel
                + " | Status: " + status;
    }

    // --- Trackable interface implementation ---

    @Override
    public void track() {
        System.out.println("Tracking asteroid: " + name);
        this.status = "Monitored";
    }

    @Override
    public void updatePosition(double newDistance) {
        this.distanceFromEarth = newDistance;
        this.threatLevel = calculateThreatLevel();

        // Update status based on new threat level
        if ("CRITICAL".equals(threatLevel)) {
            this.status = "Critical";
        } else if ("HIGH".equals(threatLevel)) {
            this.status = "Warning";
        } else {
            this.status = "Monitored";
        }
    }

    // --- Getters and Setters (Encapsulation) ---

    public String getAsteroidId() { return objectId; }

    public double getDistanceFromEarth() { return distanceFromEarth; }
    public void setDistanceFromEarth(double distanceFromEarth) {
        this.distanceFromEarth = distanceFromEarth;
        this.threatLevel = calculateThreatLevel();
    }

    public String getThreatLevel() { return threatLevel; }
    public void setThreatLevel(String threatLevel) { this.threatLevel = threatLevel; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    /**
     * Serialize this asteroid to a JSON string (no external library needed).
     */
    public String toJson() {
        return "{"
            + "\"asteroidId\":\"" + objectId + "\","
            + "\"name\":\"" + name + "\","
            + "\"diameter\":" + diameter + ","
            + "\"velocity\":" + velocity + ","
            + "\"distanceFromEarth\":" + distanceFromEarth + ","
            + "\"threatLevel\":\"" + threatLevel + "\","
            + "\"status\":\"" + status + "\""
            + "}";
    }
}
