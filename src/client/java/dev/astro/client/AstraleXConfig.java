package dev.astro.client;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

public final class AstraleXConfig {
    private static final Properties DATA = new Properties();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("astralex.properties");

    static {
        if (Files.exists(FILE)) {
            try (InputStream in = Files.newInputStream(FILE)) {
                DATA.load(in);
            } catch (IOException exception) {
                System.err.println("[AstraleX] Could not load config: " + exception.getMessage());
            }
        }
    }

    private AstraleXConfig() {}

    public static boolean enabled(String module) {
        return Boolean.parseBoolean(DATA.getProperty(module + ".enabled", "false"));
    }

    public static void setEnabled(String module, boolean value) {
        DATA.setProperty(module + ".enabled", Boolean.toString(value));
        save();
    }

    public static int key(String module) {
        try {
            return Integer.parseInt(DATA.getProperty(module + ".key", "0"));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static void setKey(String module, int key) {
        DATA.setProperty(module + ".key", Integer.toString(key));
        save();
    }

    public static int radius(String module) {
        try {
            return Integer.parseInt(DATA.getProperty(module + ".radius", "8"));
        } catch (NumberFormatException ignored) {
            return 8;
        }
    }

    public static void setRadius(String module, int radius) {
        DATA.setProperty(module + ".radius", Integer.toString(Math.max(1, Math.min(64, radius))));
        save();
    }

    public static String mode(String module) {
        return DATA.getProperty(module + ".mode", "Обычный");
    }

    public static void cycleMode(String module) {
        String current = mode(module);
        String next = switch (current) {
            case "Обычный" -> "Удержание";
            case "Удержание" -> "Переключатель";
            default -> "Обычный";
        };
        DATA.setProperty(module + ".mode", next);
        save();
    }

    private static void save() {
        try {
            Files.createDirectories(FILE.getParent());
            try (OutputStream out = Files.newOutputStream(FILE)) {
                DATA.store(out, "AstraleX client settings");
            }
        } catch (IOException exception) {
            System.err.println("[AstraleX] Could not save config: " + exception.getMessage());
        }
    }
}
