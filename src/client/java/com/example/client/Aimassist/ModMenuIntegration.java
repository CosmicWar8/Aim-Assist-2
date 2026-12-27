package com.example.aimassist;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import me.shedaniel.clothconfig2.api.ConfigBuilder;
import me.shedaniel.clothconfig2.api.ConfigCategory;
import me.shedaniel.clothconfig2.api.ConfigEntryBuilder;
import net.minecraft.network.chat.Component;

public class ModMenuIntegration implements ModMenuApi {
    @Override
    public ConfigScreenFactory<?> getModConfigScreenFactory() {
        return parent -> {
            ConfigBuilder builder = ConfigBuilder.create()
                .setParentScreen(parent)
                .setTitle(Component.literal("Aim Assist Config"));

            ConfigCategory general = builder.getOrCreateCategory(Component.literal("General"));
            ConfigEntryBuilder entry = builder.entryBuilder();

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

            return builder.build();
        };
    }
}
