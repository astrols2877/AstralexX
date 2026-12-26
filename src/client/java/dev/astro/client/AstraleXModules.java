package dev.astro.client;

import net.minecraft.client.Minecraft;

public final class AstraleXModules {
    private AstraleXModules() {}

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;

        // Автобег — безопасная функция клиента, не автоматизирует атаки.
        if (AstraleXConfig.enabled("Автобег")) {
            boolean movingForward = client.options.keyUp.isDown();
            boolean movingSideways = client.options.keyLeft.isDown() || client.options.keyRight.isDown();
            if (movingForward && !client.player.isCrouching() && !client.player.isFallFlying()) {
                client.player.setSprinting(true);
            } else if (!movingSideways || client.player.isCrouching()) {
                client.player.setSprinting(false);
            }
        }
    }
}
