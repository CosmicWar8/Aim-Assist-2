package com.example.aimassist;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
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

    // Entity whitelist (uses Minecraft registry IDs so it never breaks across versions)
    public Set<String> entityWhitelist = Set.of(
        "minecraft:player",
        "minecraft:zombie",
        "minecraft:skeleton",
        "minecraft:creeper",
        "minecraft:spider",
        "minecraft:enderman"
    );

    // Items that allow aim assist when held
    public Set<Item> activeItems = Set.of(
        Items.WOODEN_SWORD, Items.STONE_SWORD, Items.IRON_SWORD,
        Items.GOLDEN_SWORD, Items.DIAMOND_SWORD, Items.NETHERITE_SWORD,
        Items.WOODEN_AXE, Items.STONE_AXE, Items.IRON_AXE,
        Items.GOLDEN_AXE, Items.DIAMOND_AXE, Items.NETHERITE_AXE,
        Items.BOW, Items.CROSSBOW
    );
}
