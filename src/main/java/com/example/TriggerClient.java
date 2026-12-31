package com.example;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import org.lwjgl.glfw.GLFW;

public class TriggerClient implements ClientModInitializer {
    private boolean enabled = false;

    @Override
    public void onInitializeClient() {
        KeyMapping toggle = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.trigger.toggle", InputConstants.Type.KEYSYM,
                GLFW.GLFW_KEY_R, KeyMapping.Category.MISC));

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (toggle.consumeClick()) {
                enabled = !enabled;
                if (client.player != null) {
                    client.player.displayClientMessage(
                            Component.literal("Trigger: " + (enabled ? "ON" : "OFF")), true);
                }
            }
            if (enabled) tick(client);
        });
    }

    private void tick(Minecraft client) {
        LocalPlayer player = client.player;
        if (player == null || client.gameMode == null
                || client.screen != null || player.isUsingItem()) return;

        if (!(client.hitResult instanceof EntityHitResult hit)) return;
        if (!(hit.getEntity() instanceof LivingEntity target) || !target.isAlive()) return;

        if (!canCrit(player)) return;

        client.gameMode.attack(player, target);
        player.swing(InteractionHand.MAIN_HAND);
    }

    private boolean canCrit(LocalPlayer player) {
        return player.getAttackStrengthScale(0.5f) > 0.9f
                && player.fallDistance > 0
                && !player.onGround()
                && !player.onClimbable()
                && !player.isInWater()
                && !player.isPassenger()
                && !player.isSprinting()
                && !player.getAbilities().flying
                && !player.hasEffect(MobEffects.BLINDNESS);
    }
}
