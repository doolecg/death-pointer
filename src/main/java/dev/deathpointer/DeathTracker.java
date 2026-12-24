package dev.deathpointer;

/** Remembers the latest death and decides whether it should be shown. */
public final class DeathTracker {
    private static final long NANOS_PER_SECOND = 1_000_000_000L;
    /** How long after a death being close to the spot does not count as having come back to it. */
    private static final long SETTLE_NANOS = 3 * NANOS_PER_SECOND;

    private DeathSpot point;

    public void mark(DeathSpot point) {
        this.point = point;
    }

    public void clear() {
        point = null;
    }

    /** The spot to draw, or null if there is nothing to show now. Forgets a spot that was reached or has expired. */
    public DeathSpot current(DeathPointerConfig config, Object dimension, double playerX, double playerY, double playerZ,
            boolean alive, long nowNanos) {
        DeathSpot marked = point;
        if (marked == null || !config.enabled()) {
            return null;
        }
        long age = nowNanos - marked.nanos();
        if (config.expireMinutes() > 0 && age > config.expireMinutes() * 60L * NANOS_PER_SECOND) {
            point = null;
            return null;
        }
        if (!alive || !marked.dimension().equals(dimension)) {
            return null;
        }
        if (age > SETTLE_NANOS && distance(marked, playerX, playerY, playerZ) <= config.clearDistance()) {
            point = null;
            return null;
        }
        return marked;
    }

    static double distance(DeathSpot point, double x, double y, double z) {
        double dx = point.x() - x;
        double dy = point.y() - y;
        double dz = point.z() - z;
        return Math.sqrt(dx * dx + dy * dy + dz * dz);
    }
}
