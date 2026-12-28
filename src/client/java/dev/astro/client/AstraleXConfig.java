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
        set(module + ".enabled", Boolean.toString(value));
    }

    public static int key(String module) {
        try {
            int fallback = "Меню AstraleX".equals(module) ? org.lwjgl.glfw.GLFW.GLFW_KEY_RIGHT_SHIFT : 0;
            return Integer.parseInt(DATA.getProperty(module + ".key", Integer.toString(fallback)));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static int modifiers(String module) {
        try {
            return Integer.parseInt(DATA.getProperty(module + ".modifiers", "0"));
        } catch (NumberFormatException ignored) {
            return 0;
        }
    }

    public static void setKey(String module, int key) {
        setKey(module, key, 0);
    }

    public static void setKey(String module, int key, int modifiers) {
        set(module + ".key", Integer.toString(Math.max(0, key)));
        set(module + ".modifiers", Integer.toString(Math.max(0, modifiers)));
    }

    public static int fastUseDelay() {
        try {
            return Math.max(2, Math.min(4, Integer.parseInt(DATA.getProperty("FastUse.delay", "3"))));
        } catch (NumberFormatException ignored) {
            return 3;
        }
    }

    public static void setFastUseDelay(int delay) {
        set("FastUse.delay", Integer.toString(Math.max(2, Math.min(4, delay))));
    }

    public static boolean isEffectModule(String module) {
        return "Ночное зрение".equals(module) || "Невидимость".equals(module)
                || "Ускорение".equals(module) || "Прыгучесть".equals(module)
                || "Огнестойкость".equals(module) || "Подводное дыхание".equals(module);
    }

    public static int effectDurationSeconds() {
        try {
            return Math.max(30, Math.min(300, Integer.parseInt(DATA.getProperty("Effects.durationSeconds", "60"))));
        } catch (NumberFormatException ignored) {
            return 60;
        }
    }

    public static void setEffectDurationSeconds(int seconds) {
        set("Effects.durationSeconds", Integer.toString(Math.max(30, Math.min(300, seconds))));
    }

    public static int radius(String module) {
        try {
            return Integer.parseInt(DATA.getProperty(module + ".radius", "8"));
        } catch (NumberFormatException ignored) {
            return 8;
        }
    }

    public static void setRadius(String module, int radius) {
        set(module + ".radius", Integer.toString(Math.max(1, Math.min(64, radius))));
    }

    public static String mode(String module) {
        return DATA.getProperty(module + ".mode", "Переключатель");
    }

    public static void cycleMode(String module) {
        String next = switch (mode(module)) {
            case "Обычный" -> "Удержание";
            case "Удержание" -> "Переключатель";
            default -> "Обычный";
        };
        set(module + ".mode", next);
    }

    public static String type(String module) {
        return DATA.getProperty(module + ".type", "Игроки");
    }

    public static void cycleType(String module) {
        String next = switch (type(module)) {
            case "Игроки" -> "Существа";
            case "Существа" -> "Все";
            default -> "Игроки";
        };
        set(module + ".type", next);
    }

    private static void set(String key, String value) {
        if (value.equals(DATA.getProperty(key))) return;
        DATA.setProperty(key, value);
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
