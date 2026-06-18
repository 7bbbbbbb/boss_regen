package net.x7bbbbbbb.boss_regen.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;

public class ConfigManager {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final File CONFIG_FILE = FabricLoader.getInstance()
            .getConfigDir()
            .resolve("boss_regen_server.json")
            .toFile();

    private static BossRegenConfig config = new BossRegenConfig();

    public static void load() {
        if (!CONFIG_FILE.exists()) {
            saveDefault();
            return;
        }

        try (FileReader reader = new FileReader(CONFIG_FILE)) {
            config = GSON.fromJson(reader, BossRegenConfig.class);
            if (config == null) {
                config = new BossRegenConfig(); // Fallback if file is corrupted/empty
            }
        } catch (IOException e) {
            System.err.println("[Boss Health Tweaks] Failed to load configuration file! Using defaults.");
            e.printStackTrace();
        }
    }

    private static void saveDefault() {
        try (FileWriter writer = new FileWriter(CONFIG_FILE)) {
            GSON.toJson(config, writer);
        } catch (IOException e) {
            System.err.println("[Boss Health Tweaks] Failed to save default configuration file!");
            e.printStackTrace();
        }
    }

    public static BossRegenConfig getConfig() {
        return config;
    }
}