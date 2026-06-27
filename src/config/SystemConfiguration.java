package config;

/**
 * SystemConfiguration - Singleton pattern.
 * Ensures only one instance of system settings exists at runtime.
 */
public class SystemConfiguration {

    // The single instance (Singleton)
    private static SystemConfiguration instance = null;

    // System settings
    private int serverPort;
    private double criticalDistanceKm;
    private double highDistanceKm;
    private double mediumDistanceKm;
    private String systemName;

    /**
     * Private constructor prevents external instantiation.
     */
    private SystemConfiguration() {
        this.serverPort = 8080;
        this.systemName = "Asteroid Tracking and Alert System";
        this.criticalDistanceKm = 500_000;
        this.highDistanceKm = 2_000_000;
        this.mediumDistanceKm = 10_000_000;
    }

    /**
     * Global access point to the single instance.
     * Thread-safe using synchronized keyword.
     */
    public static synchronized SystemConfiguration getInstance() {
        if (instance == null) {
            instance = new SystemConfiguration();
        }
        return instance;
    }

    // --- Getters and Setters ---

    public int getServerPort() { return serverPort; }
    public void setServerPort(int serverPort) { this.serverPort = serverPort; }

    public double getCriticalDistanceKm() { return criticalDistanceKm; }
    public double getHighDistanceKm() { return highDistanceKm; }
    public double getMediumDistanceKm() { return mediumDistanceKm; }

    public String getSystemName() { return systemName; }
    public void setSystemName(String systemName) { this.systemName = systemName; }

    @Override
    public String toString() {
        return "SystemConfiguration{"
            + "port=" + serverPort
            + ", name='" + systemName + "'"
            + ", criticalDist=" + criticalDistanceKm + " km"
            + "}";
    }
}
