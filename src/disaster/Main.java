package disaster;

import java.util.*;


public class Main {


    private static HistoricalDataStore dataStore;
    private static PredictionEngine    engine;
    private static AlertSystem         alertSystem;
    private static ReportGenerator     reporter;
    private static Logger              logger;
    private static AuthManager         auth;
    private static Scanner             sc = new Scanner(System.in);


    private static Map<DisasterType, Double> latestProbs = new LinkedHashMap<>();


    private static final String HISTORY_FOLDER = "data/historical";
    private static final String LOG_FOLDER     = "logs";

    public static void main(String[] args) {
        printBanner();
        initSystem();    // Step 1-3: Load CSVs, train models, log patterns
        loginLoop();     // Step 4-6: Login and menu
    }

    private static void initSystem() {
        System.out.println("\n[SYSTEM] Initialising Smart Disaster Alert System...");

  
        logger      = new Logger(LOG_FOLDER);
        auth        = new AuthManager();
        alertSystem = new AlertSystem();
        reporter    = new ReportGenerator();
        dataStore   = new HistoricalDataStore();
        engine      = new PredictionEngine();


        System.out.println("[SYSTEM] Loading historical CSV files from: " + HISTORY_FOLDER);
        try {
            dataStore.loadAll(HISTORY_FOLDER);
        } catch (DataFileException e) {
            System.err.println("[ERROR] Failed to load data file: " + e.getMessage());
            System.exit(1);
        } catch (InsufficientDataException e) {
            System.err.println("[ERROR] Insufficient historical data: " + e.getMessage());
            System.exit(1);
        }


        System.out.println("[SYSTEM] Training prediction models...");
        engine.initialise(dataStore);


        System.out.println("[SYSTEM] Logging historical patterns...");
        logger.logPatterns(dataStore.getAllStats());

        System.out.println("[SYSTEM] Initialisation complete.\n");
    }


    private static void loginLoop() {
        while (true) {
            System.out.println("══════════════════════════════════════════");
            System.out.println("  Demo Accounts:");
            System.out.println("  Username: admin   Password: admin123  (ADMIN)");
            System.out.println("  Username: staff1  Password: staff123  (STAFF)");
            System.out.println("  Username: viewer  Password: view123   (PUBLIC)");
            System.out.println("══════════════════════════════════════════");
            System.out.print("Username: ");
            String username = sc.nextLine().trim();
            System.out.print("Password: ");
            String password = sc.nextLine().trim();

            try {
                User user = auth.login(username, password);
                System.out.println("\n[LOGIN] Welcome, " + user + "!\n");
                showMenu(user);
                // After logout, loop back to login
                System.out.println("\n[SYSTEM] Logged out. Return to login.\n");
            } catch (AccessDeniedException e) {
                System.out.println("[AUTH ERROR] " + e.getMessage() + "\n");
            }
        }
    }

    private static void showMenu(User user) {
        boolean running = true;
        while (running) {
            printMenuOptions(user);
            System.out.print("Enter choice: ");
            String choice = sc.nextLine().trim();

            try {
                switch (choice) {
                    
                    case "1":
                        auth.requirePermission(user, "view alerts", user.canViewAlerts());
                        viewAlerts(user);
                        break;
                    case "2":
                        auth.requirePermission(user, "view stats", user.canViewStats());
                        viewStats(user);
                        break;

                 
                    case "3":
                        auth.requirePermission(user, "enter data", user.canEnterData());
                        enterDataAndAnalyse(user);
                        break;

                    case "4":
                        auth.requirePermission(user, "view logs", user.canViewLogs());
                        viewLog("patterns");
                        break;
                    case "5":
                        auth.requirePermission(user, "view logs", user.canViewLogs());
                        viewLog("input");
                        break;
                    case "6":
                        auth.requirePermission(user, "view logs", user.canViewLogs());
                        viewLog("alert");
                        break;
                    case "7":
                        auth.requirePermission(user, "view all reports", user.canViewLogs());
                        viewAllReports();
                        break;
                    case "8":
                        auth.requirePermission(user, "view model summaries", user.canViewLogs());
                        engine.printModelSummaries();
                        break;

                    case "0":
                        running = false;
                        break;
                    default:
                        System.out.println("  Invalid option. Try again.");
                }
            } catch (AccessDeniedException e) {
                System.out.println("\n  [ACCESS DENIED] " + e.getMessage());
            } catch (DataFileException e) {
                System.out.println("\n  [LOG ERROR] " + e.getMessage());
            }
        }
    }

    private static void printMenuOptions(User user) {
        System.out.println("\n══════════════════════════════════════════");
        System.out.println("  MENU  [" + user.getRole() + " — " + user.getUsername() + "]");
        System.out.println("══════════════════════════════════════════");
        System.out.println("  1. View current alerts");
        System.out.println("  2. View current risk statistics");
        if (user.canEnterData()) {
            System.out.println("  3. Enter sensor reading & run analysis");
        }
        if (user.canViewLogs()) {
            System.out.println("  4. View patterns log");
            System.out.println("  5. View input log");
            System.out.println("  6. View alert log");
            System.out.println("  7. View all reports (environmental, occurrence, risk)");
            System.out.println("  8. View trained model parameters");
        }
        System.out.println("  0. Logout");
        System.out.println("══════════════════════════════════════════");
    }


    private static void viewAlerts(User user) {
        List<Alert> history = alertSystem.getAlertHistory();
        if (history.isEmpty()) {
            System.out.println("\n  No alerts have been generated yet.");
            System.out.println("  (Use option 3 to enter a reading and trigger analysis.)");
        } else {
            System.out.println("\n  ── Alert History ── (" + history.size() + " total)");
            for (Alert a : history) System.out.println(a);
        }
    }

  
    private static void viewStats(User user) {
        if (latestProbs.isEmpty()) {
            System.out.println("\n  No analysis run yet. Enter a reading first (option 3).");
        } else {
            System.out.println(reporter.quickStatsView(latestProbs));
        }
    }

 
    private static void enterDataAndAnalyse(User user) {
        System.out.println("\n  Enter reading in format:");
        System.out.println("  <serial_no> <temp_avg> <rainfall_total> <seismic_max> <humidity_avg> <wind_max>");
        System.out.println("  Example: 1 25.3 45.0 0.8 78.5 42.0");
        System.out.print("  → ");
        String line = sc.nextLine().trim();

        EnvironmentalReading reading;
        try {
            reading = parseReading(line);   // throws InvalidInputException
        } catch (InvalidInputException e) {
            System.out.println("  [INPUT ERROR] " + e.getMessage());
            return;
        }

        System.out.println("\n  Reading: " + reading);

        
        latestProbs = engine.predict(reading);

        
        List<String> recommendations = engine.generateRecommendations(latestProbs);

        
        System.out.println(reporter.riskAssessmentReport(latestProbs, recommendations));

        
        List<Alert> alerts = alertSystem.evaluate(reading, latestProbs);
        alertSystem.printAll(alerts);

      
        reporter.recordAlerts(alerts);

        // Write all three logs
        logger.logInput(reading, latestProbs);
        logger.logAlerts(alerts);
    }

 
    private static void viewLog(String logType) throws DataFileException {
        System.out.println("\n  ── " + logType.toUpperCase() + " LOG ──");
        String content = logger.readLog(logType);
        System.out.println(content.isEmpty() ? "(empty)" : content);
    }

    private static void viewAllReports() {
        System.out.println(reporter.environmentalReport(dataStore));
        System.out.println(reporter.occurrenceSummary());
        if (!latestProbs.isEmpty()) {
            List<String> recs = engine.generateRecommendations(latestProbs);
            System.out.println(reporter.riskAssessmentReport(latestProbs, recs));
        } else {
            System.out.println("  (No live analysis yet. Enter a reading to see risk report.)");
        }
    }


    private static EnvironmentalReading parseReading(String line) throws InvalidInputException {
        if (line == null || line.isEmpty()) {
            throw new InvalidInputException("Input line is empty.");
        }
        String[] parts = line.trim().split("\\s+");
        if (parts.length != 6) {
            throw new InvalidInputException(
                "Expected 6 values (serial temp rain seismic humidity wind), got " + parts.length);
        }
        try {
            int    serial   = Integer.parseInt(parts[0]);   // Wrapper: Integer
            double temp     = Double.parseDouble(parts[1]); // Wrapper: Double
            double rain     = Double.parseDouble(parts[2]);
            double seismic  = Double.parseDouble(parts[3]);
            double humidity = Double.parseDouble(parts[4]);
            double wind     = Double.parseDouble(parts[5]);

            if (temp < -50 || temp > 60)
                throw new InvalidInputException("Temperature out of range (-50 to 60°C): " + temp);
            if (rain < 0 || rain > 500)
                throw new InvalidInputException("Rainfall out of range (0–500mm): " + rain);
            if (seismic < 0 || seismic > 10)
                throw new InvalidInputException("Seismic out of range (0–10): " + seismic);
            if (humidity < 0 || humidity > 100)
                throw new InvalidInputException("Humidity out of range (0–100%): " + humidity);
            if (wind < 0 || wind > 400)
                throw new InvalidInputException("Wind out of range (0–400km/h): " + wind);

            return new EnvironmentalReading(serial, temp, rain, seismic, humidity, wind);

        } catch (NumberFormatException e) {
            throw new InvalidInputException("Non-numeric value in input: " + e.getMessage());
        }
    }

    private static void printBanner() {
        System.out.println("╔══════════════════════════════════════════════════════════╗");
        System.out.println("║         SMART DISASTER ALERT SYSTEM                      ║");
        System.out.println("║         ECOM F213 — Object Oriented Programming         ║");
        System.out.println("╚══════════════════════════════════════════════════════════╝");
    }
}
