package dev.deathpointer;

/** Where and when the player died. {@code nanos} is {@link System#nanoTime()} at that moment. */
public record DeathSpot(double x, double y, double z, Object dimension, long nanos) {
    public String chatLine() {
        return "[Death Pointer] You died at " + block(x) + ", " + block(y) + ", " + block(z);
    }

    private static int block(double coordinate) {
        return (int) Math.floor(coordinate);
    }
}
