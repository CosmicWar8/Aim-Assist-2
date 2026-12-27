package com.example.aimassist;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.loader.api.FabricLoader;

public class AimAssistConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path CONFIG_PATH = FabricLoader.getInstance()
        .getConfigDir()
        .resolve("aimassist.json");

    public boolean enabled = false;

    public float meleeStrength = 45.0f;
    public float maxFov = 60.0f;
    public double meleeRange = 4.5;
    public long aaTimeoutMs = 2500L;

    public boolean bowAssistEnabled = true;
    public float bowStrength = 90.0f;
    public double bowMaxRange = 10.0;

    public Set<String> entityWhitelist = new HashSet<>(List.of(
        "minecraft:player",
        "minecraft:zombie",
        "minecraft:skeleton",
        "minecraft:creeper",
        "minecraft:spider",
        "minecraft:enderman"
    ));

    public Set<String> activeItems = new HashSet<>(List.of(
        "minecraft:wooden_sword", "minecraft:stone_sword", "minecraft:iron_sword",
        "minecraft:golden_sword", "minecraft:diamond_sword", "minecraft:netherite_sword",
        "minecraft:wooden_axe", "minecraft:stone_axe", "minecraft:iron_axe",
        "minecraft:golden_axe", "minecraft:diamond_axe", "minecraft:netherite_axe",
        "minecraft:trident", "minecraft:mace",
        "minecraft:bow", "minecraft:crossbow"
    ));

    public static AimAssistConfig load() {
        if (Files.exists(CONFIG_PATH)) {
            try (Reader reader = Files.newBufferedReader(CONFIG_PATH, StandardCharsets.UTF_8)) {
                AimAssistConfig loaded = GSON.fromJson(reader, AimAssistConfig.class);
                if (loaded != null) {
                    if (loaded.entityWhitelist == null) loaded.entityWhitelist = new HashSet<>();
                    if (loaded.activeItems == null) loaded.activeItems = new HashSet<>();
                    return loaded;
                }
            } catch (IOException ignored) {
            }
        }
        AimAssistConfig config = new AimAssistConfig();
        config.save();
        return config;
    }

    public void save() {
        try {
            Files.createDirectories(CONFIG_PATH.getParent());
            try (Writer writer = Files.newBufferedWriter(CONFIG_PATH, StandardCharsets.UTF_8)) {
                GSON.toJson(this, writer);
            }
        } catch (IOException ignored) {
        }
    }
}
