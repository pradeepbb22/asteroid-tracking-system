import com.sun.net.httpserver.HttpServer;
import config.SystemConfiguration;
import controller.DashboardController;
import service.AlertManager;
import service.AsteroidManager;
import service.ThreatAnalyzer;

import java.net.InetSocketAddress;
import java.nio.file.Paths;

/**
 * Main - Entry point of the Asteroid Tracking and Alert System.
 *
 * Starts the HTTP web server (background) and the interactive console
 * menu (foreground) sharing the SAME in-memory data.
 *
 * - Entries added in the terminal appear instantly on the webpage.
 * - The webpage starts empty — no pre-loaded data.
 *
 * Run: java -cp out Main
 */
public class Main {

    public static void main(String[] args) throws Exception {

        // Singleton pattern
        SystemConfiguration config = SystemConfiguration.getInstance();
        int port = config.getServerPort();
        if (args.length > 0) {
            try { port = Integer.parseInt(args[0]); }
            catch (NumberFormatException ignored) {}
        }

        // Shared services — NO seed data (false = start empty)
        AsteroidManager asteroidManager = new AsteroidManager(false);
        AlertManager    alertManager    = new AlertManager();
        ThreatAnalyzer  threatAnalyzer  = new ThreatAnalyzer();

        // Resolve web/ folder
        String webRoot = Paths.get("web").toAbsolutePath().toString();

        // Start HTTP server in the background (non-blocking)
        HttpServer server = HttpServer.create(new InetSocketAddress(port), 0);
        server.createContext("/", new DashboardController(
                asteroidManager, alertManager, threatAnalyzer, webRoot));
        server.setExecutor(null);
        server.start();

        System.out.println("=================================================");
        System.out.println("  " + config.getSystemName());
        System.out.println("=================================================");
        System.out.println("  Web server running  : http://localhost:" + port);
        System.out.println("  Webpage starts EMPTY — add data via this menu.");
        System.out.println("  Entries here appear instantly on the webpage.");
        System.out.println("=================================================");
        System.out.println();

        // Run console menu in main thread — shares the same service objects
        // so any asteroid added here is immediately visible on the webpage.
        ConsoleApp.run(asteroidManager, alertManager, threatAnalyzer);

        // Console exited — stop the server cleanly
        server.stop(0);
    }
}
