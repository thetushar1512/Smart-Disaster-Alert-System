package disaster;

import java.util.List;


public abstract class DisasterModel {


    protected TriangularParams tempModel;
    protected TriangularParams rainModel;
    protected TriangularParams seismicModel;
    protected TriangularParams humidityModel;
    protected TriangularParams windModel;

    private DisasterType type;

    public DisasterModel(DisasterType type) {
        this.type = type;
    }

    public DisasterType getType() { return type; }


    public void learnFromHistory(List<EnvironmentalReading> history) {
        if (history == null || history.isEmpty()) {
            throw new IllegalArgumentException("History list is empty for " + type);
        }

        double[] temps     = extract(history, "temp");
        double[] rains     = extract(history, "rain");
        double[] seismics  = extract(history, "seismic");
        double[] humids    = extract(history, "humidity");
        double[] winds     = extract(history, "wind");

        tempModel     = buildTriangular(temps);
        rainModel     = buildTriangular(rains);
        seismicModel  = buildTriangular(seismics);
        humidityModel = buildTriangular(humids);
        windModel     = buildTriangular(winds);
    }


    private double[] extract(List<EnvironmentalReading> history, String field) {
        double[] arr = new double[history.size()];
        for (int i = 0; i < history.size(); i++) {
            EnvironmentalReading r = history.get(i);
            switch (field) {
                case "temp":     arr[i] = r.getTempAvg();       break;
                case "rain":     arr[i] = r.getRainfallTotal(); break;
                case "seismic":  arr[i] = r.getSeismicMax();    break;
                case "humidity": arr[i] = r.getHumidityAvg();   break;
                case "wind":     arr[i] = r.getWindMax();       break;
            }
        }
        return arr;
    }


    private TriangularParams buildTriangular(double[] values) {
        double min    = values[0], max = values[0], sum = 0;
        for (double v : values) {
            if (v < min) min = v;
            if (v > max) max = v;
            sum += v;
        }
        double median = computeMedian(values);
        double a = min * 0.90;           // lower bound slightly below observed min
        double c = max * 0.90;           // upper bound = 90% of observed max
        double b = median;               // mode = median

        // Ensure a <= b <= c
        if (b < a) b = a;
        if (b > c) b = c;
        if (a > c) { double tmp = a; a = c; c = tmp; }

        return new TriangularParams(a, b, c);
    }


    private double computeMedian(double[] values) {
        double[] copy = values.clone();
        java.util.Arrays.sort(copy);
        int mid = copy.length / 2;
        return (copy.length % 2 == 0) ? (copy[mid - 1] + copy[mid]) / 2.0 : copy[mid];
    }

  
    public abstract double computeProbability(EnvironmentalReading reading);

    
    protected double weightedScore(double[] weights, double[] scores) {
        double totalWeight = 0, totalScore = 0;
        for (int i = 0; i < weights.length; i++) {
            totalScore  += weights[i] * scores[i];
            totalWeight += weights[i];
        }
        return totalWeight > 0 ? totalScore / totalWeight : 0;
    }


    public String getSummary() {
        return String.format(
            "%s Historical Model:\n  Temp=%s\n  Rain=%s\n  Seismic=%s\n  Humidity=%s\n  Wind=%s",
            type, tempModel, rainModel, seismicModel, humidityModel, windModel);
    }
}
