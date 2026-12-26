package dev.astro.client;

import java.util.HashMap;
import java.util.Map;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import org.lwjgl.glfw.GLFW;

public final class AstraleXModules {
    private static final Map<String, Boolean> LAST_BIND_STATE = new HashMap<>();
    private static boolean sprintWasEnabledByModule;
    private static boolean nightVisionApplied;

    private AstraleXModules() {}

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;

        long window = client.getWindow().handle();
        if (client.screen == null) {
            updateBind("Автобег", window);
            updateBind("Полная яркость", window);
            updateBind("Ночное зрение", window);
            updateBind("Координаты", window);
            updateBind("Информация об игроке", window);
            updateBind("Инвентарь", window);
            updateBind("Броня", window);
            updateBind("Чары брони", window);
        }

        if (AstraleXConfig.enabled("Ночное зрение")) {
            if (!client.player.hasEffect(MobEffects.NIGHT_VISION)) {
                client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                nightVisionApplied = true;
            } else if (nightVisionApplied) {
                var effect = client.player.getEffect(MobEffects.NIGHT_VISION);
                if (effect != null && effect.endsWithin(80)) {
                    client.player.addEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 260, 0, true, false, false));
                }
            }
        } else if (nightVisionApplied) {
            client.player.removeEffect(MobEffects.NIGHT_VISION);
            nightVisionApplied = false;
        }

        if (AstraleXConfig.enabled("Автобег")) {
            boolean movingForward = client.options.keyUp.isDown();
            if (movingForward && !client.player.isCrouching() && !client.player.isFallFlying()) {
                client.player.setSprinting(true);
                sprintWasEnabledByModule = true;
            } else if (sprintWasEnabledByModule) {
                client.player.setSprinting(false);
                sprintWasEnabledByModule = false;
            }
        } else if (sprintWasEnabledByModule) {
            client.player.setSprinting(false);
            sprintWasEnabledByModule = false;
        }
    }

    private static void updateBind(String module, long window) {
        int key = AstraleXConfig.key(module);
        if (key == 0) return;

        boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS;
        boolean wasDown = LAST_BIND_STATE.getOrDefault(module, false);
        if ("Удержание".equals(AstraleXConfig.mode(module))) {
            if (AstraleXConfig.enabled(module) != down) AstraleXConfig.setEnabled(module, down);
        } else if (down && !wasDown) {
            AstraleXConfig.setEnabled(module, !AstraleXConfig.enabled(module));
        }
        LAST_BIND_STATE.put(module, down);
    }
}
