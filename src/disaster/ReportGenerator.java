package disaster;

import java.util.*;


public class ReportGenerator {


    private final Map<DisasterType, Map<SeverityLevel, Integer>> occurrenceCounts = new LinkedHashMap<>();

    public ReportGenerator() {
        for (DisasterType t : DisasterType.values()) {
            Map<SeverityLevel, Integer> counts = new LinkedHashMap<>();
            for (SeverityLevel s : SeverityLevel.values()) counts.put(s, 0);
            occurrenceCounts.put(t, counts);
        }
    }

    public void recordAlerts(List<Alert> alerts) {
        for (Alert a : alerts) {
            occurrenceCounts.get(a.getType()).merge(a.getSeverity(), 1, Integer::sum);
        }
    }

    public String environmentalReport(HistoricalDataStore store) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════╗\n");
        sb.append("║          ENVIRONMENTAL DATA REPORT                  ║\n");
        sb.append("╚══════════════════════════════════════════════════════╝\n");
        sb.append("  Historical 6-hour parameter statistics by disaster type:\n\n");

        for (DisasterType type : DisasterType.values()) {
            HistoricalDataStore.ParameterStats s = store.getStats(type);
            if (s == null) continue;
            sb.append("  ── ").append(type).append(" Historical Conditions ──\n");
            sb.append(s).append("\n\n");
        }
        return sb.toString();
    }


    public String occurrenceSummary() {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════╗\n");
        sb.append("║          DISASTER OCCURRENCE SUMMARY                ║\n");
        sb.append("╚══════════════════════════════════════════════════════╝\n");
        sb.append("  Alerts triggered this session:\n\n");

        for (DisasterType type : DisasterType.values()) {
            sb.append("  ").append(type).append(":\n");
            Map<SeverityLevel, Integer> counts = occurrenceCounts.get(type);
            for (SeverityLevel s : SeverityLevel.values()) {
                if (s == SeverityLevel.NONE) continue;
                sb.append(String.format("    %-10s : %d\n", s, counts.get(s)));
            }
        }
        return sb.toString();
    }


    public String riskAssessmentReport(Map<DisasterType, Double> probs,
                                       List<String> recommendations) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n╔══════════════════════════════════════════════════════╗\n");
        sb.append("║          RISK ASSESSMENT REPORT                     ║\n");
        sb.append("╚══════════════════════════════════════════════════════╝\n");
        sb.append("  Current Probability Estimates (from triangular model):\n\n");

        for (Map.Entry<DisasterType, Double> e : probs.entrySet()) {
            double p = e.getValue();
            SeverityLevel sev = SeverityLevel.fromProbability(p, e.getKey());
            sb.append(String.format("  %-12s : %5.1f%%  [%s]  %s\n",
                e.getKey(), p, sev, probabilityBar(p)));
        }

        sb.append("\n  Preventive Recommendations:\n");
        for (String rec : recommendations) {
            sb.append("    → ").append(rec).append("\n");
        }
        return sb.toString();
    }


    public String quickStatsView(Map<DisasterType, Double> probs) {
        StringBuilder sb = new StringBuilder();
        sb.append("\n  ── Current Disaster Risk Overview ──\n");
        for (Map.Entry<DisasterType, Double> e : probs.entrySet()) {
            SeverityLevel sev = SeverityLevel.fromProbability(e.getValue(), e.getKey());
            sb.append(String.format("  %-12s : %.1f%%  [%s]\n",
                e.getKey(), e.getValue(), sev));
        }
        return sb.toString();
    }


    private String probabilityBar(double p) {
        int bars = (int)(p / 5);
        return "[" + "█".repeat(bars) + " ".repeat(20 - bars) + "]";
    }
}
