package dev.waypoints;

import java.util.Locale;
import java.util.OptionalDouble;

/** Delay limits, validation and the logarithmic slider scale. */
public final class Delay {
    public static final double MIN = 0.01, MAX = 10.0, DEFAULT = 0.035;

    private Delay() {}

    public static double clamp(double ms) {
        return Double.isFinite(ms) ? Math.max(MIN, Math.min(MAX, ms)) : DEFAULT;
    }

    /** Accepts "0.5" or "0,5"; empty for anything that is not a finite number. */
    public static OptionalDouble parse(String text) {
        try {
            double v = Double.parseDouble(text.trim().replace(',', '.'));
            return Double.isFinite(v) ? OptionalDouble.of(v) : OptionalDouble.empty();
        } catch (NumberFormatException e) {
            return OptionalDouble.empty();
        }
    }

    /** A value between the two limits (in either order); roll is in [0, 1). */
    public static double pick(double a, double b, double roll) {
        double low = Math.min(clamp(a), clamp(b));
        double high = Math.max(clamp(a), clamp(b));
        return low + (high - low) * roll;
    }

    public static double toSlider(double ms) {
        return Math.log(clamp(ms) / MIN) / Math.log(MAX / MIN);
    }

    public static double fromSlider(double t) {
        return clamp(Math.round(MIN * Math.pow(MAX / MIN, t) * 1000) / 1000.0);
    }

    public static String format(double ms) {
        return String.format(Locale.ROOT, "%.3f", ms);
    }
}
