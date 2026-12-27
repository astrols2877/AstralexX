package dev.astro.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import org.lwjgl.glfw.GLFW;

public final class AstroClient implements ClientModInitializer {
    private static boolean menuBindWasDown;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            long window = client.getWindow().handle();
            int menuKey = AstraleXConfig.key("Меню AstraleX");
            boolean down = GLFW.glfwGetKey(window, menuKey) == GLFW.GLFW_PRESS
                    && AstraleXModules.currentModifiers(window, menuKey) == AstraleXConfig.modifiers("Меню AstraleX");
            if (down && !menuBindWasDown && client.screen == null) {
                client.setScreen(new AstraleXScreen());
            }
            menuBindWasDown = down;
            AstraleXModules.tick(client);
        });
        AstraleXHud.register();
        System.out.println("[AstraleX] Client initialized.");
    }
}
