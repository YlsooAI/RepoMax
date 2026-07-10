package dev.pexus.pvpai.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import dev.pexus.pvpai.LangdockPvpAiClient;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * Loads and saves the user-editable JSON configuration.
 */
public final class ConfigManager {

    private static final Gson GSON = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    private static final Path CONFIG_PATH = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("langdock-pvp-ai.json");

    private ConfigManager() {
    }

    /**
     * Loads the configuration or creates a default configuration.
     *
     * @return loaded configuration
     */
    public static ModConfig load() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());

            if (Files.notExists(CONFIG_PATH)) {
                ModConfig defaults = new ModConfig();
                save(defaults);
                return defaults;
            }

            try (Reader reader = Files.newBufferedReader(CONFIG_PATH)) {
                ModConfig config = GSON.fromJson(reader, ModConfig.class);

                if (config == null) {
                    return new ModConfig();
                }

                return config;
            }
        } catch (Exception exception) {
            LangdockPvpAiClient.LOGGER.error(
                    "Could not load {}; using defaults",
                    CONFIG_PATH,
                    exception
            );

            return new ModConfig();
        }
    }

    /**
     * Saves the supplied configuration.
     *
     * @param config configuration to write
     * @throws IOException when the file cannot be written
     */
    public static void save(ModConfig config) throws IOException {
        Files.createDirectories(CONFIG_PATH.getParent());

        try (Writer writer = Files.newBufferedWriter(CONFIG_PATH)) {
            GSON.toJson(config, writer);
        }
    }

    /**
     * Returns the location of the active configuration file.
     *
     * @return configuration path
     */
    public static Path getConfigPath() {
        return CONFIG_PATH;
    }
}