package disaster;


public class EnvironmentalReading {

    private int serialNo;          
    private double tempAvg;
    private double rainfallTotal;
    private double seismicMax;
    private double humidityAvg;
    private double windMax;


    public EnvironmentalReading(int serialNo, double tempAvg, double rainfallTotal,
                                double seismicMax, double humidityAvg, double windMax) {
        this.serialNo       = serialNo;
        this.tempAvg        = tempAvg;
        this.rainfallTotal  = rainfallTotal;
        this.seismicMax     = seismicMax;
        this.humidityAvg    = humidityAvg;
        this.windMax        = windMax;
    }

    public EnvironmentalReading(double tempAvg, double rainfallTotal,
                                double seismicMax, double humidityAvg, double windMax) {
        this(0, tempAvg, rainfallTotal, seismicMax, humidityAvg, windMax);
    }

  
    public int    getSerialNo()      { return serialNo; }
    public double getTempAvg()       { return tempAvg; }
    public double getRainfallTotal() { return rainfallTotal; }
    public double getSeismicMax()    { return seismicMax; }
    public double getHumidityAvg()   { return humidityAvg; }
    public double getWindMax()       { return windMax; }

    @Override
    public String toString() {
        return String.format(
            "[Serial=%d | Temp=%.1f°C | Rain=%.1fmm | Seismic=%.2f | Humid=%.1f%% | Wind=%.1fkm/h]",
            serialNo, tempAvg, rainfallTotal, seismicMax, humidityAvg, windMax);
    }
}
