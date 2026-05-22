package disaster;


public class TriangularParams {

    private final double a;    // lower bound
    private final double b;    // mode (peak)
    private final double c;    // upper bound

    public TriangularParams(double a, double b, double c) {
        this.a = a;
        this.b = b;
        this.c = c;
    }

    public double getA() { return a; }
    public double getB() { return b; }
    public double getC() { return c; }


  public double score(double x) {
    if (c <= a) return 0.0;

    double normalized = (x - a) / (c - a);
    normalized = Math.max(0.0, Math.min(1.0, normalized));


    double threshold = (b - a) / (c - a);


    if (normalized >= 0.9) {
        return 1.0;
    }


    if (normalized <= threshold) {
        return normalized * 0.5;
    }


    double k = 3.0;
    double adjusted = (normalized - threshold) / (1 - threshold);

    double score = (Math.exp(k * adjusted) - 1) / (Math.exp(k) - 1);

    return 0.5 + 0.5 * score;
}

    @Override
    public String toString() {
        return String.format("Triangular(a=%.2f, mode=%.2f, c=%.2f)", a, b, c);
    }
}
