package com.example.aimassist;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import java.util.Comparator;
import java.util.Locale;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Aim Assist Config"));

            builder.setSavingRunnable(() -> AimAssistClient.CONFIG.save());

            ConfigEntryBuilder entry = builder.entryBuilder();

            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
            general.addEntry(entry.startBooleanToggle(Component.literal("Enabled"), AimAssistClient.CONFIG.enabled)
                .setDefaultValue(false)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.enabled = val)
                .build());

            general.addEntry(entry.startFloatField(Component.literal("Melee Strength (0-100)"), AimAssistClient.CONFIG.meleeStrength)
                .setDefaultValue(45.0f)
                .setMin(0.0f).setMax(100.0f)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.meleeStrength = val)
                .build());

            general.addEntry(entry.startFloatField(Component.literal("Max FOV"), AimAssistClient.CONFIG.maxFov)
                .setDefaultValue(60.0f)
                .setMin(5.0f).setMax(180.0f)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.maxFov = val)
                .build());

            general.addEntry(entry.startDoubleField(Component.literal("Melee Range"), AimAssistClient.CONFIG.meleeRange)
                .setDefaultValue(4.5)
                .setMin(1.0).setMax(10.0)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.meleeRange = val)
                .build());

            general.addEntry(entry.startBooleanToggle(Component.literal("Bow Assist Enabled"), AimAssistClient.CONFIG.bowAssistEnabled)
                .setDefaultValue(true)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.bowAssistEnabled = val)
                .build());

            general.addEntry(entry.startFloatField(Component.literal("Bow Strength (0-100)"), AimAssistClient.CONFIG.bowStrength)
                .setDefaultValue(90.0f)
                .setMin(0.0f).setMax(100.0f)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.bowStrength = val)
                .build());

            general.addEntry(entry.startDoubleField(Component.literal("Bow Max Range"), AimAssistClient.CONFIG.bowMaxRange)
                .setDefaultValue(10.0)
                .setMin(1.0).setMax(50.0)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.bowMaxRange = val)
                .build());

            general.addEntry(entry.startLongField(Component.literal("Idle Timeout (ms, 0 = never)"), AimAssistClient.CONFIG.aaTimeoutMs)
                .setDefaultValue(2500L)
                .setMin(0L).setMax(30000L)
                .setSaveConsumer(val -> AimAssistClient.CONFIG.aaTimeoutMs = val)
                .build());

            ConfigCategory entities = builder.getOrCreateCategory(Component.literal("Entities"));
            BuiltInRegistries.ENTITY_TYPE.entrySet().stream()
                .sorted(Comparator.comparing(e -> e.getValue().getDescription().getString().toLowerCase(Locale.ROOT)))
                .forEach(e -> {
                    Identifier id = e.getKey().identifier();
                    String idStr = id.toString();
                    EntityType<?> type = e.getValue();
                    boolean current = AimAssistClient.CONFIG.entityWhitelist.contains(idStr);
                    boolean defaultVal = new AimAssistConfig().entityWhitelist.contains(idStr);

                    entities.addEntry(entry.startBooleanToggle(
                            Component.literal(type.getDescription().getString() + " (" + idStr + ")"),
                            current
                        )
                        .setDefaultValue(defaultVal)
                        .setSaveConsumer(enabled -> {
                            if (enabled) {
                                AimAssistClient.CONFIG.entityWhitelist.add(idStr);
                            } else {
                                AimAssistClient.CONFIG.entityWhitelist.remove(idStr);
                            }
                        })
                        .build());
                });

            ConfigCategory weapons = builder.getOrCreateCategory(Component.literal("Weapons"));
            BuiltInRegistries.ITEM.entrySet().stream()
                .filter(e -> isWeaponLike(e.getKey().identifier()))
                .sorted(Comparator.comparing(e -> e.getValue().getName(e.getValue().getDefaultInstance()).getString().toLowerCase(Locale.ROOT)))
                .forEach(e -> {
                    Identifier id = e.getKey().identifier();
                    String idStr = id.toString();
                    Item item = e.getValue();
                    boolean current = AimAssistClient.CONFIG.activeItems.contains(idStr);
                    boolean defaultVal = new AimAssistConfig().activeItems.contains(idStr);

                    weapons.addEntry(entry.startBooleanToggle(
                            Component.literal(item.getName(item.getDefaultInstance()).getString() + " (" + idStr + ")"),
                            current
                        )
                        .setDefaultValue(defaultVal)
                        .setSaveConsumer(enabled -> {
                            if (enabled) {
                                AimAssistClient.CONFIG.activeItems.add(idStr);
                            } else {
                                AimAssistClient.CONFIG.activeItems.remove(idStr);
                            }
                        })
                        .build());
                });

            return builder.build();
        };
    }

    private static boolean isWeaponLike(Identifier id) {
        String path = id.getPath();
        return path.endsWith("_sword")
            || path.endsWith("_axe")
            || path.endsWith("_spear")
            || path.equals("trident")
            || path.equals("mace")
            || path.equals("bow")
            || path.equals("crossbow");
    }
}
