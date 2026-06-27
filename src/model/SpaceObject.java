package model;

/**
 * SpaceObject - Abstract base class for all space objects.
 * Demonstrates abstraction and inheritance (OOP principle).
 */
public abstract class SpaceObject {

    protected String objectId;
    protected String name;
    protected double diameter;  // in km
    protected double velocity;  // in km/s

    public SpaceObject(String objectId, String name, double diameter, double velocity) {
        this.objectId = objectId;
        this.name = name;
        this.diameter = diameter;
        this.velocity = velocity;
    }

    // Abstract method - must be implemented by subclasses (polymorphism)
    public abstract String getDetails();

    // Abstract method - each space object calculates threat differently
    public abstract String calculateThreatLevel();

    // --- Getters and Setters (Encapsulation) ---

    public String getObjectId() { return objectId; }
    public void setObjectId(String objectId) { this.objectId = objectId; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public double getDiameter() { return diameter; }
    public void setDiameter(double diameter) { this.diameter = diameter; }

    public double getVelocity() { return velocity; }
    public void setVelocity(double velocity) { this.velocity = velocity; }
}
