package dev.waypoints;

/** Tracks one pending return to slot 1. A new click simply pushes the deadline back. */
public final class SwapTimer {
    private boolean pending;
    private long deadline;

    public void start(long nowNanos, double delayMs) {
        deadline = nowNanos + Math.round(delayMs * 1_000_000);
        pending = true;
    }

    public boolean isDue(long nowNanos) {
        return pending && nowNanos - deadline >= 0;
    }

    public boolean isPending() {
        return pending;
    }

    public void clear() {
        pending = false;
    }
}
