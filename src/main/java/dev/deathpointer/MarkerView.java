package dev.deathpointer;

import java.util.Arrays;

/** Works out where on the screen the skull and its distance go. All positions are in GUI pixels. */
public final class MarkerView {
    /** Size of one cell of the skull. */
    public static final int DOT = 2;
    public static final int ICON_SIZE = 9 * DOT;
    public static final int SHADOW_COLOR = 0xC0000000;
    public static final int TEXT_COLOR = 0xFFFFFFFF;
    public static final int TEXT_GAP = 2;

    private static final String[] ICON = {
        "  #####  ",
        " ####### ",
        "#########",
        "#  ###  #",
        "#  ###  #",
        "#### ####",
        " ####### ",
        " # # # # ",
        " # # # # "
    };
    /** The skull as horizontal strokes: x, y and length of each. */
    private static final int[] ICON_STROKES = strokes(ICON);

    private static final int SIDE_MARGIN = 20;
    private static final int TOP_MARGIN = 14;
    /** Leaves room for the hotbar, the hearts and the distance under the skull. */
    private static final int BOTTOM_MARGIN = 64;

    /** The skull floats this far above the feet of the player who died. */
    private static final double HEIGHT_OFFSET = 1.0;
    private static final double MIN_DEPTH = 0.05;

    private int centerX;
    private int centerY;
    private int shownDistance = -1;
    private String distanceLabel = "";

    public void update(DeathSpot point,
            double playerX, double playerY, double playerZ,
            double cameraX, double cameraY, double cameraZ,
            float forwardX, float forwardY, float forwardZ,
            float upX, float upY, float upZ,
            float leftX, float leftY, float leftZ,
            double fovDegrees, int screenWidth, int screenHeight) {
        double dx = point.x() - cameraX;
        double dy = point.y() + HEIGHT_OFFSET - cameraY;
        double dz = point.z() - cameraZ;
        double ahead = dx * forwardX + dy * forwardY + dz * forwardZ;
        double right = -(dx * leftX + dy * leftY + dz * leftZ);
        double above = dx * upX + dy * upY + dz * upZ;

        double middleX = screenWidth / 2.0;
        double middleY = screenHeight / 2.0;
        double offsetX;
        double offsetY;
        if (ahead > MIN_DEPTH) {
            double pixelsPerUnit = middleY / Math.tan(Math.toRadians(fovDegrees) / 2.0);
            offsetX = right / ahead * pixelsPerUnit;
            offsetY = -above / ahead * pixelsPerUnit;
        } else {
            // Behind the camera: push it off the screen on the side to turn to. The clamp below puts it on the edge.
            double length = Math.hypot(right, above);
            double push = Math.max(screenWidth, screenHeight) * 2.0;
            offsetX = length < 1.0E-6 ? 0.0 : right / length * push;
            offsetY = length < 1.0E-6 ? push : -above / length * push;
        }

        double reachX = Math.max(1.0, middleX - SIDE_MARGIN);
        double reachY = Math.max(1.0, middleY - (offsetY < 0.0 ? TOP_MARGIN : BOTTOM_MARGIN));
        double overshoot = Math.max(Math.abs(offsetX) / reachX, Math.abs(offsetY) / reachY);
        if (overshoot > 1.0) {
            offsetX /= overshoot;
            offsetY /= overshoot;
        }
        centerX = (int) Math.round(middleX + offsetX);
        centerY = (int) Math.round(middleY + offsetY);

        int distance = (int) Math.round(DeathTracker.distance(point, playerX, playerY, playerZ));
        if (distance != shownDistance) {
            shownDistance = distance;
            distanceLabel = distance + "m";
        }
    }

    public int iconX() {
        return centerX - ICON_SIZE / 2;
    }

    public int iconY() {
        return centerY - ICON_SIZE / 2;
    }

    public int strokeCount() {
        return ICON_STROKES.length / 3;
    }

    public int strokeX(int index) {
        return ICON_STROKES[index * 3];
    }

    public int strokeY(int index) {
        return ICON_STROKES[index * 3 + 1];
    }

    public int strokeLength(int index) {
        return ICON_STROKES[index * 3 + 2];
    }

    public String distanceLabel() {
        return distanceLabel;
    }

    public int distanceX(int labelWidth) {
        return centerX - labelWidth / 2;
    }

    public int distanceY() {
        return iconY() + ICON_SIZE + TEXT_GAP;
    }

    private static int[] strokes(String[] rows) {
        int[] found = new int[rows.length * rows[0].length() * 3];
        int used = 0;
        for (int y = 0; y < rows.length; y++) {
            String row = rows[y];
            int x = 0;
            while (x < row.length()) {
                if (row.charAt(x) == ' ') {
                    x++;
                    continue;
                }
                int start = x;
                while (x < row.length() && row.charAt(x) != ' ') {
                    x++;
                }
                found[used++] = start * DOT;
                found[used++] = y * DOT;
                found[used++] = (x - start) * DOT;
            }
        }
        return Arrays.copyOf(found, used);
    }
}
