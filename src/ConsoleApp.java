import config.SystemConfiguration;
import model.Alert;
import model.Asteroid;
import service.AlertManager;
import service.AsteroidManager;
import service.ThreatAnalyzer;

import java.util.List;
import java.util.Scanner;

/**
 * ConsoleApp — Interactive terminal menu for the Asteroid Tracking System.
 *
 * Called from Main.java with shared service objects so that data entered
 * here is instantly visible on the web page (http://localhost:8080).
 *
 * Can also run standalone (no web server) via run-console.bat.
 */
public class ConsoleApp {

    private static AsteroidManager asteroidManager;
    private static AlertManager    alertManager;
    private static ThreatAnalyzer  threatAnalyzer;
    private static final Scanner   sc = new Scanner(System.in);

    /**
     * Called by Main.java — uses shared service instances so web page
     * and terminal stay in sync.
     */
    public static void run(AsteroidManager am, AlertManager alm, ThreatAnalyzer ta) {
        asteroidManager = am;
        alertManager    = alm;
        threatAnalyzer  = ta;
        menuLoop();
    }

    /**
     * Standalone entry point — starts its own empty services (no web server).
     */
    public static void main(String[] args) {
        asteroidManager = new AsteroidManager(false);
        alertManager    = new AlertManager();
        threatAnalyzer  = new ThreatAnalyzer();
        SystemConfiguration config = SystemConfiguration.getInstance();
        System.out.println("=================================================");
        System.out.println("  " + config.getSystemName() + " [Console Only]");
        System.out.println("=================================================");
        System.out.println();
        menuLoop();
        sc.close();
    }

    // ─────────────────────────────────────────────────────────────
    // Menu loop
    // ─────────────────────────────────────────────────────────────

    private static void menuLoop() {
        boolean running = true;
        while (running) {
            printMenu();
            String choice = sc.nextLine().trim();
            System.out.println();
            switch (choice) {
                case "1" -> addAsteroid();
                case "2" -> listAsteroids();
                case "3" -> searchAsteroid();
                case "4" -> generateAlert();
                case "5" -> viewAlerts();
                case "6" -> analyzeThreats();
                case "7" -> updatePosition();
                case "8" -> deleteAsteroid();
                case "9" -> { System.out.println("  Exiting. Goodbye!"); running = false; }
                default  -> System.out.println("  Invalid option. Enter 1-9.");
            }
            if (running) pause();
        }
    }

    // ─────────────────────────────────────────────────────────────
    // Options
    // ─────────────────────────────────────────────────────────────

    private static void addAsteroid() {
        System.out.println("=== ADD ASTEROID ===");
        System.out.print("  Name                     : ");
        String name = sc.nextLine().trim();
        if (name.isEmpty()) { System.out.println("  Name cannot be empty."); return; }

        double diameter = readDouble("  Diameter (km)            : ", 0.001, 100_000);
        double velocity = readDouble("  Velocity (km/s)          : ", 0.01,  200);
        double distance = readDouble("  Distance from Earth (km) : ", 1,     1_000_000_000);

        Asteroid a = asteroidManager.addAsteroid(name, diameter, velocity, distance);

        System.out.println();
        System.out.println("  Asteroid added successfully!");
        System.out.println("  +---------------------------------------------");
        System.out.println("  | ID       : " + a.getAsteroidId());
        System.out.println("  | Name     : " + a.getName());
        System.out.println("  | Diameter : " + a.getDiameter() + " km");
        System.out.println("  | Velocity : " + a.getVelocity() + " km/s");
        System.out.println("  | Distance : " + String.format("%,.0f", a.getDistanceFromEarth()) + " km");
        System.out.println("  | Threat   : " + a.getThreatLevel());
        System.out.println("  | Status   : " + a.getStatus());
        System.out.println("  +---------------------------------------------");
        System.out.println("  Refresh the webpage to see this asteroid.");

        if (!"LOW".equals(a.getThreatLevel())) {
            Alert alert = alertManager.createAlert(a);
            System.out.println("  Auto-alert -> " + alert.getSeverity()
                    + " | " + alert.getAlertMessage());
        }
    }

    private static void listAsteroids() {
        System.out.println("=== ALL TRACKED ASTEROIDS ===");
        List<Asteroid> list = asteroidManager.getAllAsteroids();
        if (list.isEmpty()) {
            System.out.println("  No asteroids yet. Use option 1 to add one.");
            return;
        }
        printAsteroidTable(list);
        System.out.println("  Total: " + list.size());
    }

    private static void searchAsteroid() {
        System.out.println("=== SEARCH ===");
        System.out.print("  Keyword : ");
        String keyword = sc.nextLine().trim();
        List<Asteroid> results = asteroidManager.searchAsteroid(keyword);
        if (results.isEmpty()) {
            System.out.println("  No match for \"" + keyword + "\".");
        } else {
            System.out.println("  Found " + results.size() + " result(s):");
            printAsteroidTable(results);
        }
    }

    private static void generateAlert() {
        System.out.println("=== GENERATE ALERT [Factory Pattern] ===");
        List<Asteroid> list = asteroidManager.getAllAsteroids();
        if (list.isEmpty()) { System.out.println("  No asteroids yet."); return; }
        printAsteroidTable(list);
        System.out.print("  Enter Asteroid ID : ");
        String id = sc.nextLine().trim().toUpperCase();
        Asteroid a = asteroidManager.findById(id);
        if (a == null) { System.out.println("  Not found: " + id); return; }

        Alert alert = alertManager.createAlert(a);
        System.out.println();
        System.out.println("  Alert generated!");
        System.out.println("  +---------------------------------------------");
        System.out.println("  | Alert ID  : " + alert.getAlertId());
        System.out.println("  | Asteroid  : " + alert.getAsteroidName());
        System.out.println("  | Severity  : " + alert.getSeverity());
        System.out.println("  | Message   : " + alert.getAlertMessage());
        System.out.println("  | Time      : " + alert.getAlertTime());
        System.out.println("  +---------------------------------------------");
    }

    private static void viewAlerts() {
        System.out.println("=== ALERT HISTORY ===");
        List<Alert> alerts = alertManager.getAlertHistory();
        if (alerts.isEmpty()) { System.out.println("  No alerts yet."); return; }
        System.out.printf("  %-12s %-16s %-10s %s%n", "Alert ID", "Asteroid", "Severity", "Message");
        System.out.println("  " + "-".repeat(72));
        for (Alert al : alerts) {
            System.out.printf("  %-12s %-16s %-10s %s%n",
                    al.getAlertId(), al.getAsteroidName(),
                    al.getSeverity(), al.getAlertMessage());
        }
        System.out.println("  Total: " + alerts.size());
    }

    private static void analyzeThreats() {
        System.out.println("=== THREAT ANALYSIS ===");
        List<Asteroid> list = asteroidManager.getAllAsteroids();
        if (list.isEmpty()) { System.out.println("  No asteroids yet."); return; }
        System.out.printf("  %-10s %-16s %-10s %s%n", "ID", "Name", "Threat", "Risk Score (0-100)");
        System.out.println("  " + "-".repeat(56));
        for (Asteroid a : list) {
            double score = threatAnalyzer.calculateRiskScore(a);
            System.out.printf("  %-10s %-16s %-10s %.2f%n",
                    a.getAsteroidId(), a.getName(), a.getThreatLevel(), score);
        }
        Asteroid worst = threatAnalyzer.findMostDangerous(list);
        if (worst != null) {
            System.out.println();
            System.out.println("  Most dangerous: " + worst.getName()
                    + " (Risk = " + String.format("%.2f", threatAnalyzer.calculateRiskScore(worst)) + ")");
        }
    }

    private static void updatePosition() {
        System.out.println("=== UPDATE POSITION [Trackable.updatePosition()] ===");
        List<Asteroid> list = asteroidManager.getAllAsteroids();
        if (list.isEmpty()) { System.out.println("  No asteroids yet."); return; }
        printAsteroidTable(list);
        System.out.print("  Enter Asteroid ID : ");
        String id = sc.nextLine().trim().toUpperCase();
        Asteroid a = asteroidManager.findById(id);
        if (a == null) { System.out.println("  Not found: " + id); return; }

        System.out.println("  Current distance : " + String.format("%,.0f", a.getDistanceFromEarth()) + " km  |  Threat: " + a.getThreatLevel());
        double newDist = readDouble("  New distance (km): ", 1, 1_000_000_000);
        String oldThreat = a.getThreatLevel();
        a.updatePosition(newDist);
        System.out.println("  Threat: " + oldThreat + " -> " + a.getThreatLevel() + "  |  Status: " + a.getStatus());
        if (!a.getThreatLevel().equals(oldThreat) && !"LOW".equals(a.getThreatLevel())) {
            Alert alert = alertManager.createAlert(a);
            System.out.println("  Threat escalated! Alert -> " + alert.getSeverity());
        }
        System.out.println("  Refresh the webpage to see the updated threat level.");
    }

    private static void deleteAsteroid() {
        System.out.println("=== DELETE ASTEROID ===");
        List<Asteroid> list = asteroidManager.getAllAsteroids();
        if (list.isEmpty()) { System.out.println("  No asteroids yet."); return; }
        printAsteroidTable(list);
        System.out.print("  Enter Asteroid ID : ");
        String id = sc.nextLine().trim().toUpperCase();
        boolean deleted = asteroidManager.deleteAsteroid(id);
        System.out.println(deleted
                ? "  Asteroid " + id + " deleted. Refresh webpage to confirm."
                : "  Not found: " + id);
    }

    // ─────────────────────────────────────────────────────────────
    // Helpers
    // ─────────────────────────────────────────────────────────────

    private static void printMenu() {
        System.out.println("------------------------------------------------------------");
        System.out.println("  MAIN MENU  (webpage: http://localhost:8080)");
        System.out.println("------------------------------------------------------------");
        System.out.println("  1. Add Asteroid           [Inheritance + Factory]");
        System.out.println("  2. List All Asteroids     [Encapsulation]");
        System.out.println("  3. Search Asteroid        [Service Layer]");
        System.out.println("  4. Generate Alert         [Factory Pattern]");
        System.out.println("  5. View All Alerts        [AlertManager]");
        System.out.println("  6. Analyze Threats        [ThreatAnalyzer]");
        System.out.println("  7. Update Position        [Trackable Interface]");
        System.out.println("  8. Delete Asteroid        [AsteroidManager]");
        System.out.println("  9. Exit");
        System.out.println("------------------------------------------------------------");
        System.out.print("  Enter choice (1-9) : ");
    }

    private static void printAsteroidTable(List<Asteroid> list) {
        System.out.printf("  %-10s %-16s %-13s %-14s %-18s %-10s%n",
                "ID", "Name", "Diameter(km)", "Velocity(km/s)", "Distance(km)", "Threat");
        System.out.println("  " + "-".repeat(85));
        for (Asteroid a : list) {
            System.out.printf("  %-10s %-16s %-13.2f %-14.2f %-18s %-10s%n",
                    a.getAsteroidId(), a.getName(),
                    a.getDiameter(), a.getVelocity(),
                    String.format("%,.0f", a.getDistanceFromEarth()),
                    a.getThreatLevel());
        }
    }

    private static double readDouble(String prompt, double min, double max) {
        while (true) {
            System.out.print(prompt);
            try {
                double val = Double.parseDouble(sc.nextLine().trim());
                if (val >= min && val <= max) return val;
                System.out.println("  Must be between " + min + " and " + max + ".");
            } catch (NumberFormatException e) {
                System.out.println("  Enter a valid number.");
            }
        }
    }

    private static void pause() {
        System.out.println();
        System.out.print("  Press ENTER to return to menu...");
        sc.nextLine();
        System.out.println();
    }
}
