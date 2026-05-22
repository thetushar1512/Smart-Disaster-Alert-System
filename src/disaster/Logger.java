package disaster;

import java.io.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


public class Logger {

    private static final DateTimeFormatter FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String patternsLogPath;
    private final String inputLogPath;
    private final String alertLogPath;


    public Logger(String logFolder) {
        this.patternsLogPath = logFolder + "/patterns_log.txt";
        this.inputLogPath    = logFolder + "/input_log.txt";
        this.alertLogPath    = logFolder + "/alert_log.txt";
    }


    public Logger() {
        this("logs");
    }


    public void logPatterns(Map<DisasterType, HistoricalDataStore.ParameterStats> allStats) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(patternsLogPath, true))) {
            bw.write("═══════════════════════════════════════════════════════\n");
            bw.write("PATTERNS LOG — Generated: " + now() + "\n");
            bw.write("═══════════════════════════════════════════════════════\n");
            for (Map.Entry<DisasterType, HistoricalDataStore.ParameterStats> e : allStats.entrySet()) {
                bw.write("\nDisaster Type: " + e.getKey() + "\n");
                bw.write(e.getValue().toString() + "\n");
            }
            bw.write("\n");
        } catch (IOException e) {
            System.err.println("Warning: Could not write patterns log: " + e.getMessage());
        }
    }

    public void logInput(EnvironmentalReading reading, Map<DisasterType, Double> probs) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(inputLogPath, true))) {
            bw.write("[" + now() + "] INPUT RECEIVED\n");
            bw.write("  Reading: " + reading + "\n");
            bw.write("  Computed Probabilities:\n");
            for (Map.Entry<DisasterType, Double> e : probs.entrySet()) {
                bw.write(String.format("    %-12s : %.2f%%\n", e.getKey(), e.getValue()));
            }
            bw.write("\n");
        } catch (IOException e) {
            System.err.println("Warning: Could not write input log: " + e.getMessage());
        }
    }


    public void logAlerts(List<Alert> alerts) {
        if (alerts.isEmpty()) return;
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(alertLogPath, true))) {
            for (Alert a : alerts) {
                bw.write("[" + now() + "] ALERT\n");
                bw.write("  Type    : " + a.getType() + "\n");
                bw.write("  Severity: " + a.getSeverity() + "\n");
                bw.write("  Prob    : " + String.format("%.2f%%", a.getProbability()) + "\n");
                bw.write("  Message : " + a.getMessage() + "\n\n");
            }
        } catch (IOException e) {
            System.err.println("Warning: Could not write alert log: " + e.getMessage());
        }
    }


    public String readLog(String logType) throws DataFileException {
        String path;
        switch (logType.toLowerCase()) {
            case "patterns": path = patternsLogPath; break;
            case "input":    path = inputLogPath;    break;
            case "alert":    path = alertLogPath;    break;
            default: throw new DataFileException("Unknown log type: " + logType);
        }
        File f = new File(path);
        if (!f.exists()) return "(Log file not yet created: " + path + ")";

        StringBuilder sb = new StringBuilder();
        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line;
            while ((line = br.readLine()) != null) sb.append(line).append("\n");
        } catch (IOException e) {
            throw new DataFileException("Cannot read log: " + path, e);
        }
        return sb.toString();
    }


    public void logAlerts(Alert alert) {
        logAlerts(Collections.singletonList(alert));
    }

    private String now() {
        return LocalDateTime.now().format(FMT);
    }
}
