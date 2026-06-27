package service;

import model.Asteroid;
import java.util.List;

/**
 * ThreatAnalyzer - Analyzes threat level and risk score of asteroids.
 * Demonstrates single-responsibility in the service layer.
 */
public class ThreatAnalyzer {

    /**
     * Analyze the threat of a single asteroid.
     * @return A human-readable threat assessment string.
     */
    public String analyzeThreat(Asteroid asteroid) {
        double riskScore = calculateRiskScore(asteroid);
        String level = asteroid.calculateThreatLevel();

        String analysis = "Asteroid: " + asteroid.getName()
                + " | Threat: " + level
                + " | Risk Score: " + String.format("%.2f", riskScore);

        System.out.println("[ThreatAnalyzer] " + analysis);
        return analysis;
    }

    /**
     * Calculate a numeric risk score (0–100) based on distance,
     * diameter, and velocity.
     *
     * Formula (simple academic model):
     *   - Closer distance → higher score
     *   - Larger diameter → higher score
     *   - Higher velocity → higher score
     */
    public double calculateRiskScore(Asteroid asteroid) {
        double distance = asteroid.getDistanceFromEarth();
        double diameter = asteroid.getDiameter();
        double velocity = asteroid.getVelocity();

        // Distance score: 0–50 (closer = higher)
        double distanceScore = 0;
        if (distance < 500_000) {
            distanceScore = 50;
        } else if (distance < 2_000_000) {
            distanceScore = 40;
        } else if (distance < 10_000_000) {
            distanceScore = 25;
        } else {
            distanceScore = 10;
        }

        // Diameter score: 0–30 (larger = higher)
        double diameterScore = Math.min(30, diameter / 200.0);

        // Velocity score: 0–20 (faster = higher)
        double velocityScore = Math.min(20, velocity / 2.0);

        double total = distanceScore + diameterScore + velocityScore;
        return Math.min(100, total);  // cap at 100
    }

    /**
     * Find the most dangerous asteroid in a list.
     * @return The asteroid with the highest risk score, or null if list is empty.
     */
    public Asteroid findMostDangerous(List<Asteroid> asteroids) {
        Asteroid worst = null;
        double highestScore = -1;
        for (Asteroid a : asteroids) {
            double score = calculateRiskScore(a);
            if (score > highestScore) {
                highestScore = score;
                worst = a;
            }
        }
        return worst;
    }
}
