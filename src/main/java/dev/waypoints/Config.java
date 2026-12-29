package dev.waypoints;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/** Stored in config/waypoints.json. Key bindings live in Minecraft's options.txt. */
public final class Config {
    private static final Logger LOG = LoggerFactory.getLogger("waypoints");
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("waypoints.json");

    public boolean enabled = false;
    public double delayMs = Delay.DEFAULT;
    public boolean randomDelay = false;
    public double maxDelayMs = 1.0;

    public static Config load() {
        Config config = new Config();
        if (Files.exists(FILE)) {
            try {
                JsonObject json = JsonParser.parseString(Files.readString(FILE)).getAsJsonObject();
                if (json.has("enabled")) config.enabled = json.get("enabled").getAsBoolean();
                if (json.has("delayMs")) config.delayMs = Delay.clamp(json.get("delayMs").getAsDouble());
                if (json.has("randomDelay")) config.randomDelay = json.get("randomDelay").getAsBoolean();
                if (json.has("maxDelayMs")) config.maxDelayMs = Delay.clamp(json.get("maxDelayMs").getAsDouble());
            } catch (IOException | RuntimeException e) {
                LOG.warn("Could not read {}, using defaults for invalid values", FILE, e);
            }
        }
        config.save();
        return config;
    }

    public void save() {
        JsonObject json = new JsonObject();
        json.addProperty("enabled", enabled);
        json.addProperty("delayMs", delayMs);
        json.addProperty("randomDelay", randomDelay);
        json.addProperty("maxDelayMs", maxDelayMs);
        try {
            Files.createDirectories(FILE.getParent());
            Files.writeString(FILE, json.toString());
        } catch (IOException e) {
            LOG.warn("Could not save {}", FILE, e);
        }
    }
}
