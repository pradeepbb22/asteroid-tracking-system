package service;

import model.Asteroid;
import java.util.ArrayList;
import java.util.List;

/**
 * AsteroidManager - Manages the list of tracked asteroids.
 * Demonstrates encapsulation and service layer in MVC.
 */
public class AsteroidManager {

    // In-memory storage using ArrayList (no database needed)
    private List<Asteroid> asteroidList;
    private int idCounter;

    /** Web mode — starts with pre-loaded sample asteroids. */
    public AsteroidManager() {
        this(true);
    }

    /**
     * @param seedData  true = load sample asteroids (web mode),
     *                  false = start empty (console mode).
     */
    public AsteroidManager(boolean seedData) {
        this.asteroidList = new ArrayList<>();
        this.idCounter = 1;
        if (seedData) loadSampleData();
    }

    /**
     * Load sample asteroid data for demonstration.
     */
    private void loadSampleData() {
        addAsteroid("Apophis",        325,   7.42,  37_600_000);
        addAsteroid("Bennu",          490,   6.19,  320_000_000);
        addAsteroid("1950 DA",        1_300, 12.00, 3_200_000);
        addAsteroid("Hermes",         700,   8.50,  1_000_000);
        addAsteroid("Icarus",         1_400, 28.90, 6_400_000);
        addAsteroid("Florence",       4_900, 13.40, 7_000_000);
        addAsteroid("Phaethon",       5_800, 32.00, 10_200_000);
        addAsteroid("Nereus",         330,   5.60,  1_200_000);
        addAsteroid("Ryugu",          900,   7.83,  95_000_000);
        addAsteroid("2023 BU",        4,     9.30,  3_600);
    }

    /**
     * Add a new asteroid to the tracking list.
     */
    public Asteroid addAsteroid(String name, double diameter,
                                 double velocity, double distanceFromEarth) {
        String id = "AST-" + String.format("%03d", idCounter++);
        Asteroid asteroid = new Asteroid(id, name, diameter, velocity, distanceFromEarth);
        asteroidList.add(asteroid);
        System.out.println("Asteroid added: " + asteroid.getDetails());
        return asteroid;
    }

    /**
     * Update an existing asteroid's details by ID.
     * @return true if found and updated, false otherwise.
     */
    public boolean updateAsteroid(String asteroidId, String name, double diameter,
                                   double velocity, double distanceFromEarth) {
        for (Asteroid a : asteroidList) {
            if (a.getAsteroidId().equals(asteroidId)) {
                a.setName(name);
                a.setDiameter(diameter);
                a.setVelocity(velocity);
                a.setDistanceFromEarth(distanceFromEarth);
                System.out.println("Asteroid updated: " + a.getDetails());
                return true;
            }
        }
        System.out.println("Asteroid not found: " + asteroidId);
        return false;
    }

    /**
     * Delete an asteroid from the list by ID.
     * @return true if found and removed, false otherwise.
     */
    public boolean deleteAsteroid(String asteroidId) {
        for (int i = 0; i < asteroidList.size(); i++) {
            if (asteroidList.get(i).getAsteroidId().equals(asteroidId)) {
                System.out.println("Asteroid deleted: " + asteroidList.get(i).getName());
                asteroidList.remove(i);
                return true;
            }
        }
        System.out.println("Asteroid not found: " + asteroidId);
        return false;
    }

    /**
     * Search for an asteroid by name (case-insensitive partial match).
     * @return List of matching asteroids.
     */
    public List<Asteroid> searchAsteroid(String keyword) {
        List<Asteroid> results = new ArrayList<>();
        String lower = keyword.toLowerCase();
        for (Asteroid a : asteroidList) {
            if (a.getName().toLowerCase().contains(lower)) {
                results.add(a);
            }
        }
        return results;
    }

    /**
     * Get the asteroid with the given ID, or null if not found.
     */
    public Asteroid findById(String asteroidId) {
        for (Asteroid a : asteroidList) {
            if (a.getAsteroidId().equals(asteroidId)) {
                return a;
            }
        }
        return null;
    }

    /**
     * Return all tracked asteroids.
     */
    public List<Asteroid> getAllAsteroids() {
        return asteroidList;
    }

    /**
     * Serialize the full asteroid list to a JSON array string.
     */
    public String getAllAsteroidsJson() {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < asteroidList.size(); i++) {
            sb.append(asteroidList.get(i).toJson());
            if (i < asteroidList.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }

    /**
     * Serialize a list of asteroids to a JSON array string.
     */
    public String toJson(List<Asteroid> list) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < list.size(); i++) {
            sb.append(list.get(i).toJson());
            if (i < list.size() - 1) sb.append(",");
        }
        sb.append("]");
        return sb.toString();
    }
}
