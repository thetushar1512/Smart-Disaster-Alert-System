package disaster;

import java.util.*;


public class PredictionEngine {

    private final Map<DisasterType, DisasterModel> models = new LinkedHashMap<>();


    public void initialise(HistoricalDataStore store) {
        for (DisasterType type : DisasterType.values()) {
            DisasterModel model = DisasterModels.create(type);
            model.learnFromHistory(store.getHistory(type));
            models.put(type, model);
        }
        System.out.println("  All four disaster models trained successfully.");
    }


    public Map<DisasterType, Double> predict(EnvironmentalReading reading) {
        Map<DisasterType, Double> result = new LinkedHashMap<>();
        for (Map.Entry<DisasterType, DisasterModel> entry : models.entrySet()) {
            double prob = entry.getValue().computeProbability(reading);
            // Clamp to [0, 100] just in case of floating-point edge cases
            result.put(entry.getKey(), Math.max(0, Math.min(100, prob)));
        }
        return result;
    }

    public Map<DisasterType, Double> predict(int serialNo, double temp, double rain,
                                             double seismic, double humidity, double wind) {
        EnvironmentalReading r = new EnvironmentalReading(serialNo, temp, rain, seismic, humidity, wind);
        return predict(r);
    }


    public List<String> generateRecommendations(Map<DisasterType, Double> probs) {
        List<String> recs = new ArrayList<>();
        for (Map.Entry<DisasterType, Double> e : probs.entrySet()) {
            if (e.getValue() >= 30) {
                recs.add(getRecommendation(e.getKey(), e.getValue()));
            }
        }
        if (recs.isEmpty()) recs.add("Current conditions are within normal range. Continue routine monitoring.");
        return recs;
    }

    private String getRecommendation(DisasterType type, double prob) {
        String intensity = prob >= 70 ? "Urgently" : prob >= 50 ? "Promptly" : "Consider";
        switch (type) {
            case FLOOD:
                return intensity + " check drainage systems and issue advisories to low-lying areas.";
            case EARTHQUAKE:
                return intensity + " inspect critical infrastructure and verify emergency communication lines.";
            case HEATWAVE:
                return intensity + " open cooling centres and issue heat advisories to vulnerable populations.";
            case STORM:
                return intensity + " issue storm warnings and prepare emergency shelters.";
            default:
                return "Monitor " + type + " conditions closely.";
        }
    }


    public void printModelSummaries() {
        System.out.println("\n  ── Trained Model Parameters ──");
        for (DisasterModel m : models.values()) {
            System.out.println(m.getSummary());
            System.out.println();
        }
    }
}
