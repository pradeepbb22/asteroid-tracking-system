package model;

/**
 * User - Represents a user of the system.
 * Demonstrates encapsulation.
 */
public class User {

    private String userId;
    private String username;
    private String passwordHash;   // stored as plain text for academic demo
    private String role;           // "admin" or "analyst"
    private boolean loggedIn;

    public User(String userId, String username, String password, String role) {
        this.userId       = userId;
        this.username     = username;
        this.passwordHash = password;
        this.role         = role;
        this.loggedIn     = false;
    }

    /**
     * Validate credentials and log the user in.
     * @param enteredUsername  The username supplied by the user.
     * @param enteredPassword  The password supplied by the user.
     * @return true if credentials match, false otherwise.
     */
    public boolean login(String enteredUsername, String enteredPassword) {
        if (this.username.equals(enteredUsername)
                && this.passwordHash.equals(enteredPassword)) {
            this.loggedIn = true;
            System.out.println("User '" + username + "' (" + role + ") logged in.");
            return true;
        }
        return false;
    }

    /** Log out this user. */
    public void logout() {
        this.loggedIn = false;
        System.out.println("User '" + username + "' logged out.");
    }

    /** Print that user is viewing asteroids. */
    public void viewAsteroids() {
        System.out.println(username + " is viewing asteroid list.");
    }

    /** Print that user is viewing alerts. */
    public void viewAlerts() {
        System.out.println(username + " is viewing alert history.");
    }

    // --- Getters and Setters (Encapsulation) ---

    public String getUserId()   { return userId; }
    public String getUsername() { return username; }
    public String getRole()     { return role; }
    public boolean isLoggedIn() { return loggedIn; }
    public void setLoggedIn(boolean loggedIn) { this.loggedIn = loggedIn; }
}
