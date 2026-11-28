package dev.nova.client.setting;

public final class NumberSetting extends Setting<Double> {
    private final double min;
    private final double max;
    private final double step;

    public NumberSetting(String name, String description, double value, double min, double max, double step) {
        super(name, description, value);
        if (min > max || step <= 0) throw new IllegalArgumentException("Invalid number setting bounds");
        this.min = min;
        this.max = max;
        this.step = step;
        set(value);
    }

    public double min() { return min; }
    public double max() { return max; }
    public double step() { return step; }

    @Override protected Double validate(Double value) {
        if (value == null || !Double.isFinite(value)) return min;
        double bounded = Math.max(min, Math.min(max, value));
        return min + Math.round((bounded - min) / step) * step;
    }
}
