package dev.deathpointer;

import java.nio.file.Path;
import net.minecraft.client.Minecraft;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DeathPointer {
    public static final String MOD_ID = "deathpointer";
    public static final Logger LOGGER = LoggerFactory.getLogger("Death Pointer");

    private final Path configFile;
    private final DeathTracker tracker = new DeathTracker();
    private final MarkerView view = new MarkerView();
    private volatile DeathPointerConfig config;

    private DeathPointer() {
        configFile = Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("deathpointer.json");
        reloadConfig();
    }

    public static DeathPointer get() {
        return Holder.INSTANCE;
    }

    public DeathPointerConfig config() {
        return config;
    }

    public DeathTracker tracker() {
        return tracker;
    }

    public MarkerView view() {
        return view;
    }

    public void reloadConfig() {
        config = DeathPointerConfig.load(configFile);
    }

    private static final class Holder {
        private static final DeathPointer INSTANCE = new DeathPointer();
    }
}
