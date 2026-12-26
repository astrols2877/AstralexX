package dev.astro.client;

public final class AstraleXFullbright {
    private AstraleXFullbright() {}

    public static boolean enabled() {
        return AstraleXConfig.enabled("Полная яркость");
    }
}
