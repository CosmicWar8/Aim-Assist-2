package com.example.aimassist;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.phys.Vec3;

public class AimAssistClient implements ClientModInitializer {
    public static final AimAssistConfig CONFIG = AimAssistConfig.load();
    private static KeyMapping toggleKey;
    private long lastActiveTime = 0L;
    private float lastYaw = 0f, lastPitch = 0f;

    @Override
    public void onInitializeClient() {
        toggleKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
            "key.aimassist.toggle",
            InputConstants.KEY_R,
            KeyMapping.Category.MISC
        ));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            if (client.player == null || client.level == null) return;

            while (toggleKey.consumeClick()) {
                CONFIG.enabled = !CONFIG.enabled;
                CONFIG.save();
                lastActiveTime = System.currentTimeMillis();
                client.player.sendSystemMessage(
                    Component.literal("Aim Assist: " + (CONFIG.enabled ? "§aON" : "§cOFF"))
                );
            }

            if (!CONFIG.enabled) return;
            tickAimAssist(client, client.player);
        });
    }

    private void tickAimAssist(Minecraft client, LocalPlayer player) {
        Item heldItem = player.getMainHandItem().getItem();
        String heldItemId = BuiltInRegistries.ITEM.getKey(heldItem).toString();
        if (!CONFIG.activeItems.contains(heldItemId)) return;

        long now = System.currentTimeMillis();
        if (Math.abs(player.getYRot() - lastYaw) > 0.1f || Math.abs(player.getXRot() - lastPitch) > 0.1f) {
            lastActiveTime = now;
        }
        if (CONFIG.aaTimeoutMs > 0 && (now - lastActiveTime) > CONFIG.aaTimeoutMs) {
            updateLastAngles(player);
            return;
        }

        boolean isBow = (heldItem instanceof BowItem || heldItem instanceof CrossbowItem) && player.isUsingItem();
        if (isBow && !CONFIG.bowAssistEnabled) return;

        double maxRange = isBow ? CONFIG.bowMaxRange : CONFIG.meleeRange;
        float strength = isBow ? CONFIG.bowStrength : CONFIG.meleeStrength;
        if (strength <= 0.0f) return;

        Entity target = findBestTarget(client, player, maxRange, CONFIG.maxFov);
        if (target == null) {
            updateLastAngles(player);
            return;
        }

        Vec3 diff = target.position().add(0, target.getBbHeight() * 0.75, 0).subtract(player.getEyePosition());
        double horizDist = Math.sqrt(diff.x * diff.x + diff.z * diff.z);
        float targetYaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
        float targetPitch = (float) -Math.toDegrees(Math.atan2(diff.y, horizDist));

        float yawDelta = Mth.wrapDegrees(targetYaw - player.getYRot());
        float pitchDelta = Mth.wrapDegrees(targetPitch - player.getXRot());

        float factor = strength >= 100.0f ? 1.0f : strength / 100.0f;
        player.setYRot(player.getYRot() + yawDelta * factor);
        player.setXRot(Math.clamp(player.getXRot() + pitchDelta * factor, -90.0f, 90.0f));
        updateLastAngles(player);
    }

    private Entity findBestTarget(Minecraft client, LocalPlayer player, double maxRange, float maxFov) {
        Entity best = null;
        double bestAngle = maxFov;
        for (Entity entity : client.level.entitiesForRendering()) {
            if (entity == player || !entity.isAlive() || !(entity instanceof LivingEntity)) continue;

            String entityId = entity.getType().builtInRegistryHolder().getRegisteredName();
            if (!CONFIG.entityWhitelist.contains(entityId)) continue;
            if (player.distanceTo(entity) > maxRange) continue;

            Vec3 diff = entity.position().add(0, entity.getBbHeight() * 0.75, 0).subtract(player.getEyePosition());
            float targetYaw = (float) Math.toDegrees(Math.atan2(diff.z, diff.x)) - 90.0f;
            float angleDiff = Math.abs(Mth.wrapDegrees(targetYaw - player.getYRot()));

            if (angleDiff <= maxFov && angleDiff < bestAngle) {
                bestAngle = angleDiff;
                best = entity;
            }
        }
        return best;
    }

    private void updateLastAngles(LocalPlayer player) {
        lastYaw = player.getYRot();
        lastPitch = player.getXRot();
    }
}
