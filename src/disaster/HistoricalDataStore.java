package disaster;

import java.io.*;
import java.util.*;


public class HistoricalDataStore {

    private final Map<DisasterType, List<EnvironmentalReading>> data = new HashMap<>();

  
    private final Map<DisasterType, ParameterStats> stats = new HashMap<>();

    public static class ParameterStats {
        public double tempMin, tempMax, tempMean, tempMode;
        public double rainMin, rainMax, rainMean, rainMode;
        public double seismicMin, seismicMax, seismicMean, seismicMode;
        public double humidityMin, humidityMax, humidityMean, humidityMode;
        public double windMin, windMax, windMean, windMode;

        @Override
        public String toString() {
            return String.format(
                "  Temp     : min=%.1f  max=%.1f  mean=%.1f  mode=%.1f\n" +
                "  Rain     : min=%.1f  max=%.1f  mean=%.1f  mode=%.1f\n" +
                "  Seismic  : min=%.2f  max=%.2f  mean=%.2f  mode=%.2f\n" +
                "  Humidity : min=%.1f  max=%.1f  mean=%.1f  mode=%.1f\n" +
                "  Wind     : min=%.1f  max=%.1f  mean=%.1f  mode=%.1f",
                tempMin, tempMax, tempMean, tempMode,
                rainMin, rainMax, rainMean, rainMode,
                seismicMin, seismicMax, seismicMean, seismicMode,
                humidityMin, humidityMax, humidityMean, humidityMode,
                windMin, windMax, windMean, windMode);
        }
    }


    public void loadAll(String folderPath) throws DataFileException, InsufficientDataException {
        loadCsv(DisasterType.FLOOD,      folderPath + "/flood_history.csv");
        loadCsv(DisasterType.EARTHQUAKE, folderPath + "/earthquake_history.csv");
        loadCsv(DisasterType.HEATWAVE,   folderPath + "/heatwave_history.csv");
        loadCsv(DisasterType.STORM,      folderPath + "/storm_history.csv");
    }

    
    private void loadCsv(DisasterType type, String filePath)
            throws DataFileException, InsufficientDataException {

        List<EnvironmentalReading> readings = new ArrayList<>();
        File f = new File(filePath);
        if (!f.exists()) {
            throw new DataFileException("CSV file not found: " + filePath);
        }

        try (BufferedReader br = new BufferedReader(new FileReader(f))) {
            String line = br.readLine(); // skip header
            if (line == null) throw new DataFileException("Empty file: " + filePath);

            while ((line = br.readLine()) != null) {
                line = line.trim();
                if (line.isEmpty()) continue;
                String[] parts = line.split(",");
                if (parts.length < 5) continue;

                double temp    = Double.parseDouble(parts[0].trim());
                double rain    = Double.parseDouble(parts[1].trim());
                double seismic = Double.parseDouble(parts[2].trim());
                double humid   = Double.parseDouble(parts[3].trim());
                double wind    = Double.parseDouble(parts[4].trim());
                readings.add(new EnvironmentalReading(temp, rain, seismic, humid, wind));
            }
        } catch (IOException e) {
            throw new DataFileException("Error reading file: " + filePath, e);
        } catch (NumberFormatException e) {
            throw new DataFileException("Invalid number in file: " + filePath, e);
        }

        if (readings.size() < 3) {
            throw new InsufficientDataException(type.name(), readings.size());
        }

        data.put(type, readings);
        stats.put(type, computeStats(readings));
        System.out.println("  Loaded " + readings.size() + " records for " + type);
    }

    private ParameterStats computeStats(List<EnvironmentalReading> list) {
        ParameterStats s = new ParameterStats();
        int n = list.size();
        double[] temps = new double[n], rains = new double[n],
                 seis  = new double[n], humid = new double[n], wind = new double[n];

        for (int i = 0; i < n; i++) {
            EnvironmentalReading r = list.get(i);
            temps[i] = r.getTempAvg();
            rains[i] = r.getRainfallTotal();
            seis[i]  = r.getSeismicMax();
            humid[i] = r.getHumidityAvg();
            wind[i]  = r.getWindMax();
        }

        s.tempMin = min(temps);  s.tempMax = max(temps);
        s.tempMean = mean(temps); s.tempMode = mode(temps);

        s.rainMin = min(rains);  s.rainMax = max(rains);
        s.rainMean = mean(rains); s.rainMode = mode(rains);

        s.seismicMin = min(seis); s.seismicMax = max(seis);
        s.seismicMean = mean(seis); s.seismicMode = mode(seis);

        s.humidityMin = min(humid); s.humidityMax = max(humid);
        s.humidityMean = mean(humid); s.humidityMode = mode(humid);

        s.windMin = min(wind); s.windMax = max(wind);
        s.windMean = mean(wind); s.windMode = mode(wind);

        return s;
    }

    // Simple statistics helpers
    private double min(double[] a)  { double m=a[0]; for(double v:a) if(v<m) m=v; return m; }
    private double max(double[] a)  { double m=a[0]; for(double v:a) if(v>m) m=v; return m; }
    private double mean(double[] a) { double s=0; for(double v:a) s+=v; return s/a.length; }


    private double mode(double[] a) {
        double avg = mean(a), best = a[0], bestDist = Math.abs(a[0]-avg);
        for (double v : a) {
            double d = Math.abs(v - avg);
            if (d < bestDist) { bestDist = d; best = v; }
        }
        return best;
    }


    public List<EnvironmentalReading> getHistory(DisasterType type) {
        return data.getOrDefault(type, Collections.emptyList());
    }

    public ParameterStats getStats(DisasterType type) {
        return stats.get(type);
    }

    public Map<DisasterType, ParameterStats> getAllStats() {
        return Collections.unmodifiableMap(stats);
    }
}
