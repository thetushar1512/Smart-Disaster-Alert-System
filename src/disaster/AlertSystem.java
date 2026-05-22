package disaster;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;


enum SeverityLevel {
    NONE, LOW, MODERATE, HIGH, CRITICAL;

    /** Converts a probability % to a severity level for a given disaster. */
    static SeverityLevel fromProbability(double probability, DisasterType type) {
        
        double[] thresholds = getThresholds(type); // [LOW, MODERATE, HIGH, CRITICAL]
        if (probability >= thresholds[3]) return CRITICAL;
        if (probability >= thresholds[2]) return HIGH;
        if (probability >= thresholds[1]) return MODERATE;
        if (probability >= thresholds[0]) return LOW;
        return NONE;
    }


    private static double[] getThresholds(DisasterType type) {
        switch (type) {
            case FLOOD:      return new double[]{20, 40, 60, 80};
            case EARTHQUAKE: return new double[]{15, 35, 55, 75};
            case HEATWAVE:   return new double[]{20, 40, 60, 80};
            case STORM:      return new double[]{20, 40, 60, 80};
            default:         return new double[]{20, 40, 60, 80};
        }
    }
}


class Alert {
    private final DisasterType   type;
    private final SeverityLevel  severity;
    private final double         probability;
    private final String         message;
    private final LocalDateTime  timestamp;

    public Alert(DisasterType type, SeverityLevel severity, double probability, String message) {
        this.type        = type;
        this.severity    = severity;
        this.probability = probability;
        this.message     = message;
        this.timestamp   = LocalDateTime.now();
    }

    public DisasterType  getType()        { return type; }
    public SeverityLevel getSeverity()    { return severity; }
    public double        getProbability() { return probability; }
    public String        getMessage()     { return message; }
    public LocalDateTime getTimestamp()   { return timestamp; }

    @Override
    public String toString() {
        return String.format("[%s] %s ALERT — %s (%.1f%% probability)\n  → %s",
            timestamp.format(DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")),
            severity, type, probability, message);
    }
}

interface Alertable {
   
    List<Alert> evaluate(EnvironmentalReading reading, Map<DisasterType, Double> probabilities);
    
    List<Alert> getAlertHistory();
}


public class AlertSystem implements Alertable {

    private final List<Alert> alertHistory = new ArrayList<>();

    // Safety guidelines per disaster type (for Emergency Response Support)
    private static final Map<DisasterType, String[]> GUIDELINES = new HashMap<>();
    static {
        GUIDELINES.put(DisasterType.FLOOD, new String[]{
            "Move to higher ground immediately.",
            "Do not walk or drive through floodwater.",
            "Disconnect electrical appliances.",
            "Emergency contact: National Disaster Helpline 112"
        });
        GUIDELINES.put(DisasterType.EARTHQUAKE, new String[]{
            "Drop, Cover, and Hold On.",
            "Stay away from windows and heavy furniture.",
            "After shaking stops, check for gas leaks.",
            "Emergency contact: NDRF Helpline 011-23438017"
        });
        GUIDELINES.put(DisasterType.HEATWAVE, new String[]{
            "Stay indoors during peak hours (noon–4 PM).",
            "Drink water regularly even if not thirsty.",
            "Wear light, loose clothing.",
            "Emergency contact: Health Helpline 104"
        });
        GUIDELINES.put(DisasterType.STORM, new String[]{
            "Secure loose objects outdoors.",
            "Stay away from trees and power lines.",
            "Seek shelter in a sturdy building.",
            "Emergency contact: National Disaster Helpline 112"
        });
    }

    @Override
    public List<Alert> evaluate(EnvironmentalReading reading,
                                Map<DisasterType, Double> probabilities) {
        List<Alert> generated = new ArrayList<>();

        for (Map.Entry<DisasterType, Double> entry : probabilities.entrySet()) {
            DisasterType  type    = entry.getKey();
            double        prob    = entry.getValue();
            SeverityLevel severity = SeverityLevel.fromProbability(prob, type);

            if (severity == SeverityLevel.NONE) continue; // no alert needed

            String message = buildMessage(type, severity, prob);
            Alert alert = new Alert(type, severity, prob, message);
            alertHistory.add(alert);
            generated.add(alert);
        }

        return generated;
    }


    public void printAlert(Alert alert) {
        String border = "═".repeat(60);
        System.out.println("\n" + border);
        System.out.println("   DISASTER ALERT SYSTEM  ");
        System.out.println(border);
        System.out.println(alert);
        System.out.println();
        // Print guidelines for this disaster type
        String[] guidelines = GUIDELINES.get(alert.getType());
        if (guidelines != null) {
            System.out.println("  Safety Guidelines:");
            for (String g : guidelines) System.out.println("    • " + g);
        }
        System.out.println(border + "\n");
    }


    public void printAll(List<Alert> alerts) {
        if (alerts.isEmpty()) {
            System.out.println("  No alerts triggered for this reading.");
            return;
        }
        for (Alert a : alerts) printAlert(a);
    }

    @Override
    public List<Alert> getAlertHistory() {
        return Collections.unmodifiableList(alertHistory);
    }

    public List<Alert> evaluate(EnvironmentalReading reading, double... probs) {
        DisasterType[] order = {DisasterType.FLOOD, DisasterType.EARTHQUAKE,
                                DisasterType.HEATWAVE, DisasterType.STORM};
        Map<DisasterType, Double> map = new LinkedHashMap<>();
        for (int i = 0; i < Math.min(probs.length, order.length); i++) {
            map.put(order[i], probs[i]);
        }
        return evaluate(reading, map);
    }

    private String buildMessage(DisasterType type, SeverityLevel severity, double prob) {
        String base;
        switch (severity) {
            case LOW:      base = "Early indicators detected. Stay informed."; break;
            case MODERATE: base = "Conditions are developing. Prepare precautions."; break;
            case HIGH:     base = "Significant risk. Take protective action NOW."; break;
            case CRITICAL: base = "EXTREME RISK. Evacuate and contact authorities."; break;
            default:       base = "Monitor conditions.";
        }
        return String.format("%s risk for %s (confidence: %.1f%%). %s", severity, type, prob, base);
    }
}
