package dev.deathpointer;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;

/** The settings in {@code config/deathpointer.json}. A value that cannot be used is replaced by its default. */
public final class DeathPointerConfig {
    private static final int DEFAULT_COLOR = 0xFFFF5555;
    private static final int DEFAULT_CLEAR_DISTANCE = 5;
    private static final int MIN_CLEAR_DISTANCE = 1;
    private static final int MAX_CLEAR_DISTANCE = 64;
    private static final int DEFAULT_EXPIRE_MINUTES = 0;
    private static final int MAX_EXPIRE_MINUTES = 24 * 60;

    private static final long MAX_FILE_BYTES = 16 * 1024;

    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().disableHtmlEscaping().create();

    private final boolean enabled;
    private final boolean chatMessage;
    private final boolean showDistance;
    private final int color;
    private final int clearDistance;
    private final int expireMinutes;

    private DeathPointerConfig(FileLayout file) {
        enabled = file.enabled;
        chatMessage = file.chatMessage;
        showDistance = file.showDistance;
        color = parseColor(file.color);
        clearDistance = inRange("clearDistance", file.clearDistance,
                MIN_CLEAR_DISTANCE, MAX_CLEAR_DISTANCE, DEFAULT_CLEAR_DISTANCE);
        expireMinutes = inRange("expireMinutes", file.expireMinutes, 0, MAX_EXPIRE_MINUTES, DEFAULT_EXPIRE_MINUTES);
    }

    public boolean enabled() {
        return enabled;
    }

    public boolean chatMessage() {
        return chatMessage;
    }

    public boolean showDistance() {
        return showDistance;
    }

    public int color() {
        return color;
    }

    public int clearDistance() {
        return clearDistance;
    }

    public int expireMinutes() {
        return expireMinutes;
    }

    static DeathPointerConfig load(Path file) {
        FileLayout layout = null;
        if (Files.isRegularFile(file)) {
            layout = read(file);
        } else {
            writeDefaults(file);
        }
        return new DeathPointerConfig(layout != null ? layout : new FileLayout());
    }

    private static FileLayout read(Path file) {
        try {
            if (Files.size(file) > MAX_FILE_BYTES) {
                DeathPointer.LOGGER.warn("{} is too large to be a settings file, using defaults", file.getFileName());
                return null;
            }
            try (Reader reader = Files.newBufferedReader(file, StandardCharsets.UTF_8)) {
                return GSON.fromJson(reader, FileLayout.class);
            }
        } catch (IOException | RuntimeException e) {
            DeathPointer.LOGGER.warn("Could not read {}, using defaults: {}", file.getFileName(), e.toString());
            return null;
        }
    }

    private static void writeDefaults(Path file) {
        try {
            Files.createDirectories(file.getParent());
            try (Writer writer = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                GSON.toJson(new FileLayout(), writer);
            }
        } catch (IOException | RuntimeException e) {
            DeathPointer.LOGGER.warn("Could not create {}: {}", file.getFileName(), e.toString());
        }
    }

    private static int inRange(String key, int value, int min, int max, int fallback) {
        if (value >= min && value <= max) {
            return value;
        }
        DeathPointer.LOGGER.warn("Ignoring \"{}\" in the config, it has to be between {} and {}", key, min, max);
        return fallback;
    }

    private static int parseColor(String text) {
        if (text != null) {
            String hex = text.startsWith("#") ? text.substring(1) : text;
            if (hex.length() == 6) {
                try {
                    return 0xFF000000 | Integer.parseInt(hex, 16);
                } catch (NumberFormatException e) {
                    // Not hex digits: handled below, the same as a wrong length.
                }
            }
        }
        DeathPointer.LOGGER.warn("Ignoring \"color\" in the config, it has to be six hex digits like \"FF5555\"");
        return DEFAULT_COLOR;
    }

    /** The file as Gson reads and writes it. The initial values are the defaults. */
    private static final class FileLayout {
        boolean enabled = true;
        boolean chatMessage = true;
        boolean showDistance = true;
        String color = "FF5555";
        int clearDistance = DEFAULT_CLEAR_DISTANCE;
        int expireMinutes = DEFAULT_EXPIRE_MINUTES;
    }
}
