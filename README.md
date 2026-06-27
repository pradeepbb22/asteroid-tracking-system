# Asteroid Tracking and Alert System

> B.E. Software Design with UML — Academic Mini Project

A simple, self-contained asteroid monitoring simulation built with **Java** (no frameworks) and a **Vanilla HTML/CSS/JavaScript** frontend. All data is stored in-memory using Java collections. No database, no Spring Boot, no Node.js, no external libraries.

---

## Features

| Feature | Description |
|---|---|
| View Asteroids | List all tracked asteroids in a table |
| Add Asteroid | Add a new asteroid via the web form |
| Update Asteroid | Edit an existing asteroid's details |
| Delete Asteroid | Remove an asteroid from tracking |
| Search Asteroid | Search by name (partial match) |
| Threat Calculation | Auto-calculates LOW / MEDIUM / HIGH / CRITICAL threat |
| Alert Generation | Alerts are created when a dangerous asteroid is added/updated |
| Alert History | Full history of all generated alerts |

---

## Technology Stack

| Layer | Technology |
|---|---|
| Frontend | HTML5, CSS3, Vanilla JavaScript |
| Backend | Java Standard Library (`com.sun.net.httpserver`) |
| Storage | In-memory Java `ArrayList` |
| Build | `javac` / `java` (no Maven, no Gradle) |

**No Spring Boot. No React. No Node.js. No Bootstrap. No external JARs.**

---

## Folder Structure

```
asteroid-tracking-system/
├── src/
│   ├── Main.java                        ← Entry point; starts HTTP server
│   ├── config/
│   │   └── SystemConfiguration.java    ← Singleton pattern
│   ├── interfaces/
│   │   └── Trackable.java              ← Trackable interface
│   ├── model/
│   │   ├── SpaceObject.java            ← Abstract base class
│   │   ├── Asteroid.java               ← Extends SpaceObject, implements Trackable
│   │   ├── Alert.java                  ← Alert model
│   │   └── User.java                   ← User model
│   ├── factory/
│   │   └── AlertFactory.java           ← Factory pattern
│   ├── service/
│   │   ├── AsteroidManager.java        ← CRUD operations
│   │   ├── AlertManager.java           ← Alert history management
│   │   └── ThreatAnalyzer.java         ← Risk analysis
│   └── controller/
│       └── DashboardController.java    ← MVC controller; handles HTTP requests
├── web/
│   ├── index.html                      ← Main dashboard page
│   ├── style.css                       ← All styles (no Bootstrap)
│   └── app.js                          ← All JavaScript (no React)
├── compile.bat                         ← Windows compile script
├── run.bat                             ← Windows run script
├── compile.sh                          ← Linux/macOS/Replit compile script
├── run.sh                              ← Linux/macOS/Replit run script
└── README.md
```

---

## OOP Features Demonstrated

| Feature | Where |
|---|---|
| **Abstraction** | `SpaceObject` abstract class, `Trackable` interface |
| **Inheritance** | `Asteroid extends SpaceObject` |
| **Polymorphism** | `calculateThreatLevel()` and `getDetails()` overridden in `Asteroid` |
| **Encapsulation** | All fields private; accessed via getters/setters |

---

## Design Patterns Used

| Pattern | Class | Purpose |
|---|---|---|
| **Singleton** | `SystemConfiguration` | One global config instance |
| **Factory** | `AlertFactory` | Creates LOW/MEDIUM/HIGH/CRITICAL alerts |

---

## Architecture — MVC

```
Browser (HTML/JS)
      ↕  HTTP (REST API)
DashboardController  ← Controller
      ↕
AsteroidManager / AlertManager / ThreatAnalyzer  ← Service
      ↕
Asteroid / Alert / User / SpaceObject  ← Model
```

---

## REST API Endpoints

| Method | URL | Description |
|---|---|---|
| GET | `/api/asteroids` | Get all asteroids |
| POST | `/api/asteroids` | Add new asteroid |
| PUT | `/api/asteroids/{id}` | Update asteroid by ID |
| DELETE | `/api/asteroids/{id}` | Delete asteroid by ID |
| GET | `/api/asteroids/search?name=X` | Search by name |
| GET | `/api/alerts` | Get all alerts |
| POST | `/api/alerts` | Generate alert for asteroid |

---

## UML Diagrams List

The following UML diagrams can be derived from this project's structure:

1. **Use Case Diagram** — Actors: User, Alert System. Use cases: Login, Add Asteroid, Search Asteroid, View Asteroids, Analyze Threat, Generate Alert, View Alert History.
2. **Class Diagram** — Shows inheritance (`Asteroid → SpaceObject`), interface (`Trackable`), aggregation (`AsteroidManager → Asteroid`), dependency.
3. **Sequence Diagram** — Scenario: User searches asteroid → system analyzes threat → alert generated.
4. **Communication Diagram** — Same scenario as sequence diagram.
5. **Activity Diagram** — Start → Search Asteroid → Analyze Threat → Threat Found? → Generate Alert → Display Result → End.
6. **State Machine Diagram** — Asteroid states: `Tracked → Monitored → Warning → Critical → Archived`.
7. **Component Diagram** — Components: Frontend UI, Controller, Services, Models, Factory, Configuration.
8. **Deployment Diagram** — Node 1: User Browser; Node 2: Java HTTP Server; Node 3: In-Memory Storage.

---

## Installation & Execution

### Prerequisites

- **JDK 11 or newer** installed and available on your system PATH.
- Verify with: `java -version` and `javac -version`

---

### On Windows (VS Code / Command Prompt)

1. Open a terminal and navigate to the project folder:
   ```cmd
   cd asteroid-tracking-system
   ```

2. Compile:
   ```cmd
   compile.bat
   ```
   Or manually:
   ```cmd
   mkdir out
   javac -d out -sourcepath src src/Main.java src/config/SystemConfiguration.java src/interfaces/Trackable.java src/model/SpaceObject.java src/model/Asteroid.java src/model/Alert.java src/model/User.java src/factory/AlertFactory.java src/service/AsteroidManager.java src/service/AlertManager.java src/service/ThreatAnalyzer.java src/controller/DashboardController.java
   ```

3. Run:
   ```cmd
   run.bat
   ```
   Or manually:
   ```cmd
   java -cp out Main
   ```

4. Open browser: **http://localhost:8080**

---

### On Linux / macOS / Replit

1. Navigate to the project folder:
   ```bash
   cd asteroid-tracking-system
   ```

2. Make scripts executable and compile:
   ```bash
   chmod +x compile.sh run.sh
   bash compile.sh
   ```

3. Run:
   ```bash
   bash run.sh
   ```

4. Open browser: **http://localhost:8080**

---

## GitHub Upload Instructions

```bash
cd asteroid-tracking-system
git init
git add .
git commit -m "Initial commit: Asteroid Tracking and Alert System"
git branch -M main
git remote add origin https://github.com/<your-username>/<repo-name>.git
git push -u origin main
```

> Add `out/` to `.gitignore` to avoid committing compiled class files.

---

## Sample Asteroid Data (Pre-loaded)

| Name | Diameter (km) | Velocity (km/s) | Distance (km) | Threat |
|---|---|---|---|---|
| Apophis | 325 | 7.42 | 37,600,000 | MEDIUM |
| Bennu | 490 | 6.19 | 320,000,000 | LOW |
| 1950 DA | 1,300 | 12.00 | 3,200,000 | HIGH |
| Hermes | 700 | 8.50 | 1,000,000 | HIGH |
| Icarus | 1,400 | 28.90 | 6,400,000 | MEDIUM |
| 2023 BU | 4 | 9.30 | 3,600 | CRITICAL |

---

*This project is purely educational and simulates asteroid monitoring. No real NASA API is used.*
