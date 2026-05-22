package disaster;


class FloodModel extends DisasterModel {

    public FloodModel() { super(DisasterType.FLOOD); }

    @Override
    public double computeProbability(EnvironmentalReading r) {
       
        double[] weights = { 1.0, 4.0, 0.5, 2.0, 1.5 };
        double[] scores  = {
            tempModel    .score(r.getTempAvg()),
            rainModel    .score(r.getRainfallTotal()),
            seismicModel .score(r.getSeismicMax()),
            humidityModel.score(r.getHumidityAvg()),
            windModel    .score(r.getWindMax())
        };
        return weightedScore(weights, scores) * 100.0;
    }
}


class EarthquakeModel extends DisasterModel {

    public EarthquakeModel() { super(DisasterType.EARTHQUAKE); }

    @Override
    public double computeProbability(EnvironmentalReading r) {
        // Seismic reading is by far the most important indicator
        double[] weights = { 0.5, 0.5, 5.0, 0.5, 0.5 };
        double[] scores  = {
            tempModel    .score(r.getTempAvg()),
            rainModel    .score(r.getRainfallTotal()),
            seismicModel .score(r.getSeismicMax()),
            humidityModel.score(r.getHumidityAvg()),
            windModel    .score(r.getWindMax())
        };
        return weightedScore(weights, scores) * 100.0;
    }
}


class HeatwaveModel extends DisasterModel {

    public HeatwaveModel() { super(DisasterType.HEATWAVE); }

    @Override
    public double computeProbability(EnvironmentalReading r) {
        // Temperature is most important; low humidity confirms dry heat
        double[] weights = { 5.0, 1.5, 0.5, 2.0, 1.0 };
        double[] scores  = {
            tempModel    .score(r.getTempAvg()),
            rainModel    .score(r.getRainfallTotal()),
            seismicModel .score(r.getSeismicMax()),
            humidityModel.score(r.getHumidityAvg()),
            windModel    .score(r.getWindMax())
        };
        return weightedScore(weights, scores) * 100.0;
    }
}


class StormModel extends DisasterModel {

    public StormModel() { super(DisasterType.STORM); }

    @Override
    public double computeProbability(EnvironmentalReading r) {
        // Wind and rainfall are equally important; humidity matters too
        double[] weights = { 1.0, 3.0, 0.5, 1.5, 4.0 };
        double[] scores  = {
            tempModel    .score(r.getTempAvg()),
            rainModel    .score(r.getRainfallTotal()),
            seismicModel .score(r.getSeismicMax()),
            humidityModel.score(r.getHumidityAvg()),
            windModel    .score(r.getWindMax())
        };
        return weightedScore(weights, scores) * 100.0;
    }
}


public class DisasterModels {

  
    private DisasterModels() {}

   
    public static DisasterModel create(DisasterType type) {
        switch (type) {
            case FLOOD:      return new FloodModel();
            case EARTHQUAKE: return new EarthquakeModel();
            case HEATWAVE:   return new HeatwaveModel();
            case STORM:      return new StormModel();
            default: throw new IllegalArgumentException("Unknown type: " + type);
        }
    }
}
