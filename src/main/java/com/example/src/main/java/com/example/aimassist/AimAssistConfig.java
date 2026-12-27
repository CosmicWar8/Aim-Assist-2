package com.example.aimassist;

import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class AimAssistConfig {
    public boolean enabled = false;

    // 0.0 = nothing, 100.0 = instant snap
    public float meleeStrength = 45.0f;
    public float maxFov = 60.0f;
    public double meleeRange = 4.5;
    public long aaTimeoutMs = 2500L;

    // Bow / Crossbow options
    public boolean bowAssistEnabled = true;
    public float bowStrength = 90.0f;
    public double bowMaxRange = 10.0;

    // Mutable registry IDs so Cloth Config toggles can add/remove entries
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
}
