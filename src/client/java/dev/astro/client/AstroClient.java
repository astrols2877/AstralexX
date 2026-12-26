package dev.astro.client;

import net.fabricmc.api.ClientModInitializer;

public final class AstroClient implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        System.out.println("[ASTRO CLIENT] Loaded. This starter build contains the client entrypoint.");
    }
}
