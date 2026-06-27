package controller;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;
import model.Asteroid;
import model.User;
import service.AlertManager;
import service.AsteroidManager;
import service.ThreatAnalyzer;

import java.io.*;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;

/**
 * DashboardController - MVC Controller layer.
 * Handles all HTTP requests from the browser frontend.
 * Routes API calls to the appropriate service (AsteroidManager, AlertManager).
 * Also manages user login / logout via the User model.
 */
public class DashboardController implements HttpHandler {

    private final AsteroidManager asteroidManager;
    private final AlertManager alertManager;
    private final ThreatAnalyzer threatAnalyzer;
    private final String webRoot;

    // Registered users (hardcoded for academic demo)
    private final List<User> users;

    // Active session tokens: token -> username
    private final Map<String, String> sessions     = new HashMap<>();
    // Session roles:        token -> role ("admin" | "analyst")
    private final Map<String, String> sessionRoles = new HashMap<>();

    public DashboardController(AsteroidManager asteroidManager,
                                AlertManager alertManager,
                                ThreatAnalyzer threatAnalyzer,
                                String webRoot) {
        this.asteroidManager = asteroidManager;
        this.alertManager    = alertManager;
        this.threatAnalyzer  = threatAnalyzer;
        this.webRoot         = webRoot;

        // Seed demo users (username, password, role)
        this.users = new ArrayList<>();
        this.users.add(new User("USR-001", "admin",   "admin123", "admin"));
        this.users.add(new User("USR-002", "analyst", "space456", "analyst"));
    }

    // ─────────────────────────────────────────────
    // HttpHandler entry point
    // ─────────────────────────────────────────────

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String method = exchange.getRequestMethod();
        String path   = exchange.getRequestURI().getPath();

        System.out.println("[" + method + "] " + path);

        // CORS headers
        exchange.getResponseHeaders().add("Access-Control-Allow-Origin",  "*");
        exchange.getResponseHeaders().add("Access-Control-Allow-Methods", "GET, POST, PUT, DELETE, OPTIONS");
        exchange.getResponseHeaders().add("Access-Control-Allow-Headers", "Content-Type, Authorization");

        if ("OPTIONS".equals(method)) { sendResponse(exchange, 200, ""); return; }

        processRequests(exchange, method, path);
    }

    // ─────────────────────────────────────────────
    // Request routing
    // ─────────────────────────────────────────────

    public void processRequests(HttpExchange exchange, String method, String path)
            throws IOException {
        try {
            // Public endpoints (no auth required)
            if (path.equals("/api/login")  && "POST".equals(method)) { handleLogin(exchange);  return; }
            if (path.equals("/api/logout") && "POST".equals(method)) { handleLogout(exchange); return; }

            // Static files (no auth required — login.html must be accessible)
            if (!path.startsWith("/api/")) { serveStaticFile(exchange, path); return; }

            // All other /api/* routes require a valid session
            if (!isAuthenticated(exchange)) {
                sendJsonResponse(exchange, 401, "{\"error\":\"Unauthorized. Please log in.\"}");
                return;
            }

            // Asteroid endpoints — read operations open to all roles
            if      (path.equals("/api/asteroids")              && "GET".equals(method))    handleGetAllAsteroids(exchange);
            else if (path.startsWith("/api/asteroids/search")   && "GET".equals(method))    handleSearchAsteroid(exchange);

            // Write operations — admin only
            else if (path.equals("/api/asteroids")              && "POST".equals(method))   { if (requireAdmin(exchange)) handleAddAsteroid(exchange); }
            else if (path.startsWith("/api/asteroids/")         && "PUT".equals(method))    { if (requireAdmin(exchange)) handleUpdateAsteroid(exchange, path); }
            else if (path.startsWith("/api/asteroids/")         && "DELETE".equals(method)) { if (requireAdmin(exchange)) handleDeleteAsteroid(exchange, path); }

            // Alert endpoints — GET open to all, POST (manual trigger) admin only
            else if (path.equals("/api/alerts")                 && "GET".equals(method))    handleGetAlerts(exchange);
            else if (path.equals("/api/alerts")                 && "POST".equals(method))   { if (requireAdmin(exchange)) handleCreateAlert(exchange); }

            else sendJsonResponse(exchange, 404, "{\"error\":\"Not found\"}");

        } catch (Exception e) {
            e.printStackTrace();
            sendJsonResponse(exchange, 500, "{\"error\":\"" + e.getMessage() + "\"}");
        }
    }

    /** Load dashboard — returns all asteroid data. */
    public String loadDashboard() { return asteroidManager.getAllAsteroidsJson(); }

    // ─────────────────────────────────────────────
    // Auth handlers
    // ─────────────────────────────────────────────

    private void handleLogin(HttpExchange exchange) throws IOException {
        String body = readBody(exchange);
        Map<String, String> data = parseSimpleJson(body);

        String username = data.getOrDefault("username", "").trim();
        String password = data.getOrDefault("password", "");

        for (User user : users) {
            if (user.login(username, password)) {
                // Generate a simple session token
                String token = UUID.randomUUID().toString();
                sessions.put(token, user.getUsername());
                sessionRoles.put(token, user.getRole());

                String json = "{"
                    + "\"success\":true,"
                    + "\"username\":\"" + user.getUsername() + "\","
                    + "\"userId\":\""   + user.getUserId()   + "\","
                    + "\"role\":\""     + user.getRole()     + "\","
                    + "\"token\":\""    + token              + "\""
                    + "}";
                sendJsonResponse(exchange, 200, json);
                return;
            }
        }

        // No matching user found
        sendJsonResponse(exchange, 401, "{\"error\":\"Invalid username or password.\"}");
    }

    private void handleLogout(HttpExchange exchange) throws IOException {
        String token = getToken(exchange);
        if (token != null) {
            String username = sessions.remove(token);
            sessionRoles.remove(token);
            if (username != null) {
                for (User u : users) {
                    if (u.getUsername().equals(username)) { u.setLoggedIn(false); break; }
                }
                System.out.println("Session removed for: " + username);
            }
        }
        sendJsonResponse(exchange, 200, "{\"success\":true}");
    }

    // ─────────────────────────────────────────────
    // Asteroid handlers
    // ─────────────────────────────────────────────

    private void handleGetAllAsteroids(HttpExchange exchange) throws IOException {
        sendJsonResponse(exchange, 200, asteroidManager.getAllAsteroidsJson());
    }

    private void handleSearchAsteroid(HttpExchange exchange) throws IOException {
        String query   = exchange.getRequestURI().getQuery();
        String keyword = "";
        if (query != null && query.startsWith("name=")) {
            keyword = URLDecoder.decode(query.substring(5), StandardCharsets.UTF_8);
        }
        sendJsonResponse(exchange, 200, asteroidManager.toJson(asteroidManager.searchAsteroid(keyword)));
    }

    private void handleAddAsteroid(HttpExchange exchange) throws IOException {
        Map<String, String> data = parseSimpleJson(readBody(exchange));

        String name     = data.getOrDefault("name", "Unknown");
        double diameter = parseDouble(data.get("diameter"), 100);
        double velocity = parseDouble(data.get("velocity"), 10);
        double distance = parseDouble(data.get("distanceFromEarth"), 5_000_000);

        Asteroid asteroid = asteroidManager.addAsteroid(name, diameter, velocity, distance);
        if (!"LOW".equals(asteroid.getThreatLevel())) {
            alertManager.createAlert(asteroid);
        }
        sendJsonResponse(exchange, 201, asteroid.toJson());
    }

    private void handleUpdateAsteroid(HttpExchange exchange, String path) throws IOException {
        String id   = path.replace("/api/asteroids/", "");
        Map<String, String> data = parseSimpleJson(readBody(exchange));

        String name     = data.getOrDefault("name", "Unknown");
        double diameter = parseDouble(data.get("diameter"), 100);
        double velocity = parseDouble(data.get("velocity"), 10);
        double distance = parseDouble(data.get("distanceFromEarth"), 5_000_000);

        boolean updated = asteroidManager.updateAsteroid(id, name, diameter, velocity, distance);
        if (updated) {
            Asteroid asteroid = asteroidManager.findById(id);
            if (asteroid != null && !"LOW".equals(asteroid.getThreatLevel())) {
                alertManager.createAlert(asteroid);
            }
            sendJsonResponse(exchange, 200, asteroid != null ? asteroid.toJson() : "{\"success\":true}");
        } else {
            sendJsonResponse(exchange, 404, "{\"error\":\"Asteroid not found\"}");
        }
    }

    private void handleDeleteAsteroid(HttpExchange exchange, String path) throws IOException {
        String id = path.replace("/api/asteroids/", "");
        if (asteroidManager.deleteAsteroid(id)) {
            sendJsonResponse(exchange, 200, "{\"success\":true}");
        } else {
            sendJsonResponse(exchange, 404, "{\"error\":\"Asteroid not found\"}");
        }
    }

    // ─────────────────────────────────────────────
    // Alert handlers
    // ─────────────────────────────────────────────

    private void handleGetAlerts(HttpExchange exchange) throws IOException {
        sendJsonResponse(exchange, 200, alertManager.getAlertHistoryJson());
    }

    private void handleCreateAlert(HttpExchange exchange) throws IOException {
        Map<String, String> data = parseSimpleJson(readBody(exchange));
        Asteroid asteroid = asteroidManager.findById(data.getOrDefault("asteroidId", ""));
        if (asteroid != null) {
            alertManager.createAlert(asteroid);
            sendJsonResponse(exchange, 201, "{\"success\":true}");
        } else {
            sendJsonResponse(exchange, 404, "{\"error\":\"Asteroid not found\"}");
        }
    }

    // ─────────────────────────────────────────────
    // Static file serving
    // ─────────────────────────────────────────────

    private void serveStaticFile(HttpExchange exchange, String path) throws IOException {
        if (path.equals("/") || path.isEmpty()) path = "/index.html";

        File file = new File(webRoot, path.replace("/", File.separator));
        if (!file.exists() || file.isDirectory()) {
            file = new File(webRoot, "index.html");
        }
        if (!file.exists()) { sendResponse(exchange, 404, "404 Not Found"); return; }

        byte[] bytes = Files.readAllBytes(file.toPath());
        exchange.getResponseHeaders().set("Content-Type", getContentType(path));
        exchange.sendResponseHeaders(200, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }

    private String getContentType(String path) {
        if (path.endsWith(".html")) return "text/html; charset=UTF-8";
        if (path.endsWith(".css"))  return "text/css; charset=UTF-8";
        if (path.endsWith(".js"))   return "application/javascript; charset=UTF-8";
        if (path.endsWith(".json")) return "application/json";
        return "text/plain";
    }

    // ─────────────────────────────────────────────
    // Session helpers
    // ─────────────────────────────────────────────

    /**
     * Check whether the request carries a valid session token.
     * The client sends: Authorization: Bearer <token>
     * (token also accepted as query param ?token=... for simplicity)
     */
    private boolean isAuthenticated(HttpExchange exchange) {
        String token = getToken(exchange);
        return token != null && sessions.containsKey(token);
    }

    /**
     * Returns true if the caller is an admin.
     * If not, sends a 403 Forbidden response and returns false.
     * Callers must check the return value and skip handler logic when false.
     */
    private boolean requireAdmin(HttpExchange exchange) throws IOException {
        String token = getToken(exchange);
        String role  = token != null ? sessionRoles.get(token) : null;
        if ("admin".equals(role)) return true;
        sendJsonResponse(exchange, 403,
            "{\"error\":\"Forbidden. Admin role required for this action.\"}");
        System.out.println("[RBAC] 403 — non-admin attempted write operation.");
        return false;
    }

    /**
     * Returns the role of the caller, or null if unauthenticated.
     */
    private String getCallerRole(HttpExchange exchange) {
        String token = getToken(exchange);
        return token != null ? sessionRoles.get(token) : null;
    }

    private String getToken(HttpExchange exchange) {
        // Try Authorization header first
        String auth = exchange.getRequestHeaders().getFirst("Authorization");
        if (auth != null && auth.startsWith("Bearer ")) {
            return auth.substring(7).trim();
        }
        // Fallback: query parameter ?token=...
        String query = exchange.getRequestURI().getQuery();
        if (query != null) {
            for (String part : query.split("&")) {
                if (part.startsWith("token=")) return part.substring(6);
            }
        }
        return null;
    }

    // ─────────────────────────────────────────────
    // Utility helpers
    // ─────────────────────────────────────────────

    private String readBody(HttpExchange exchange) throws IOException {
        try (InputStream is = exchange.getRequestBody()) {
            return new String(is.readAllBytes(), StandardCharsets.UTF_8);
        }
    }

    /** Very simple flat-JSON parser — handles {"key":"value","key2":123}. */
    private Map<String, String> parseSimpleJson(String json) {
        Map<String, String> map = new HashMap<>();
        if (json == null || json.isBlank()) return map;
        json = json.trim();
        if (json.startsWith("{")) json = json.substring(1);
        if (json.endsWith("}"))   json = json.substring(0, json.length() - 1);

        String[] pairs = json.split(",(?=(?:[^\"]*\"[^\"]*\")*[^\"]*$)");
        for (String pair : pairs) {
            pair = pair.trim();
            int colon = pair.indexOf(':');
            if (colon < 0) continue;
            String key   = pair.substring(0, colon).trim().replace("\"", "");
            String value = pair.substring(colon + 1).trim().replace("\"", "");
            map.put(key, value);
        }
        return map;
    }

    private double parseDouble(String s, double def) {
        if (s == null || s.isBlank()) return def;
        try { return Double.parseDouble(s.trim()); } catch (NumberFormatException e) { return def; }
    }

    private void sendJsonResponse(HttpExchange exchange, int status, String json) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "application/json; charset=UTF-8");
        sendResponse(exchange, status, json);
    }

    private void sendResponse(HttpExchange exchange, int status, String body) throws IOException {
        byte[] bytes = body.getBytes(StandardCharsets.UTF_8);
        exchange.sendResponseHeaders(status, bytes.length);
        try (OutputStream os = exchange.getResponseBody()) { os.write(bytes); }
    }
}
