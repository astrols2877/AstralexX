package dev.astro.client;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import org.lwjgl.glfw.GLFW;

public final class AstraleXScreen extends Screen {
    private static final Map<String, List<String>> CATEGORIES = new LinkedHashMap<>();
    static {
        CATEGORIES.put("Движение", List.of("Автобег"));
        CATEGORIES.put("Визуал", List.of("Полная яркость", "Подсветка предметов"));
        CATEGORIES.put("Эффекты", List.of("Ночное зрение", "Невидимость", "Ускорение", "Прыгучесть", "Огнестойкость", "Подводное дыхание"));
        CATEGORIES.put("HUD", List.of("FPS", "Скорость", "Направление", "Время мира", "Прочность брони", "Предмет в руке", "Информация о цели"));
        CATEGORIES.put("Игрок", List.of("Координаты", "Информация об игроке", "Инвентарь", "Броня", "Чары брони", "Player Inspector", "Большая панель цели", "Anti-Invisibility", "FastUse"));
        CATEGORIES.put("Инструменты", List.of("Панель команд", "Метки", "Скриншот"));
        CATEGORIES.put("Настройки", List.of("Звуки интерфейса", "Подсказки"));
        CATEGORIES.put("Управление", List.of("Меню AstraleX"));
    }

    private String category = "Движение";
    private String selectedModule = null;
    private boolean waitingForKey = false;
    private String notice = "ПКМ по модулю — настройки";
    private int noticeTicks = 0;

    public AstraleXScreen() {
        super(Component.literal("AstraleX"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        int w = Math.min(560, this.width - 24);
        int h = Math.min(340, this.height - 24);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        g.fill(0, 0, this.width, this.height, 0x99050912);
        g.fill(x, y, x + w, y + h, 0xFF111827);
        g.fill(x, y, x + w, y + 40, 0xFF17243A);
        g.drawString(font, "AstraleX", x + 16, y + 15, 0xFF75C9FF);
        g.drawString(font, "1.21.11  •  Right Shift / ESC", x + w - 190, y + 15, 0xFF9AAAC0);

        if (selectedModule != null) {
            renderSettings(g, x, y, w, h);
        } else {
            int side = 150;
            g.fill(x + 10, y + 50, x + side, y + h - 10, 0xFF0C1422);
            int cy = y + 60;
            for (String name : CATEGORIES.keySet()) {
                boolean active = name.equals(category);
                g.fill(x + 16, cy - 4, x + side - 6, cy + 20, active ? 0xFF244D70 : 0xFF0C1422);
                g.drawString(font, name, x + 25, cy + 4, active ? 0xFFFFFFFF : 0xFFB8C5D6);
                cy += 34;
            }

            int content = x + side + 24;
            g.drawString(font, category, content, y + 57, 0xFFFFFFFF);
            int ry = y + 80;
            for (String module : CATEGORIES.get(category)) {
                boolean active = AstraleXConfig.enabled(module);
                g.fill(content, ry - 3, x + w - 16, ry + 21, 0xFF1B293B);
                g.drawString(font, module, content + 10, ry + 5, 0xFFE7EDF5);
                if ("Меню AstraleX".equals(module)) {
                    g.drawCenteredString(font, "НАСТРОЙКА", x + w - 65, ry + 5, 0xFF75C9FF);
                } else {
                    g.drawString(font, "⚙", x + w - 102, ry + 5, 0xFF75C9FF);
                    g.fill(x + w - 72, ry, x + w - 24, ry + 17, active ? 0xFF2479B8 : 0xFF465366);
                    g.drawCenteredString(font, active ? "ВКЛ" : "ВЫКЛ", x + w - 48, ry + 5, 0xFFFFFFFF);
                }
                ry += 26;
            }
            g.drawString(font, notice, x + 16, y + h - 20, 0xFF8192A8);
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private void renderSettings(GuiGraphics g, int x, int y, int w, int h) {
        g.drawString(font, "←  Настройки модуля: " + selectedModule, x + 18, y + 58, 0xFFFFFFFF);
        int key = AstraleXConfig.key(selectedModule);
        String keyName = key == 0 ? "Не назначена" : GLFW.glfwGetKeyName(key, 0);
        if (keyName == null && key != 0) {
            keyName = switch (key) {
                case GLFW.GLFW_KEY_RIGHT_SHIFT -> "RIGHT SHIFT";
                case GLFW.GLFW_KEY_LEFT_SHIFT -> "LEFT SHIFT";
                case GLFW.GLFW_KEY_RIGHT_CONTROL -> "RIGHT CTRL";
                case GLFW.GLFW_KEY_LEFT_CONTROL -> "LEFT CTRL";
                default -> "Клавиша " + key;
            };
        }
        String chord = formatModifiers(AstraleXConfig.modifiers(selectedModule)) + keyName;
        g.fill(x + 18, y + 86, x + w - 18, y + 119, 0xFF1B293B);
        g.drawString(font, "Клавиша: " + (waitingForKey ? "НАЖМИ СОЧЕТАНИЕ..." : chord), x + 30, y + 99, 0xFFE7EDF5);
        if ("Меню AstraleX".equals(selectedModule)) {
            g.drawString(font, "Сочетание открывает ClickGUI. По умолчанию RIGHT SHIFT.", x + 20, y + h - 38, 0xFF8192A8);
        } else if (AstraleXConfig.isEffectModule(selectedModule)) {
            g.fill(x + 18, y + 130, x + w - 18, y + 163, 0xFF1B293B);
            g.drawString(font, "Длительность: " + AstraleXConfig.effectDurationSeconds() + " сек.  (ЛКМ +5 / ПКМ -5)", x + 30, y + 143, 0xFFE7EDF5);
            g.drawString(font, "Эффект обновляется за 10 секунд до конца.", x + 20, y + h - 38, 0xFF8192A8);
        } else if ("FastUse".equals(selectedModule)) {
            g.fill(x + 18, y + 130, x + w - 18, y + 163, 0xFF1B293B);
            g.drawString(font, "Задержка: " + AstraleXConfig.fastUseDelay() + " тика  (ЛКМ +1 / ПКМ -1)", x + 30, y + 143, 0xFFE7EDF5);
            g.drawString(font, "Только еда и напитки; серверные ограничения сохраняются.", x + 20, y + h - 38, 0xFF8192A8);
        } else {
            g.fill(x + 18, y + 130, x + w - 18, y + 163, 0xFF1B293B);
            g.drawString(font, "Режим: " + AstraleXConfig.mode(selectedModule) + "  (нажми, чтобы сменить)", x + 30, y + 143, 0xFFE7EDF5);
            g.fill(x + 18, y + 174, x + w - 18, y + 207, 0xFF1B293B);
            g.drawString(font, "Радиус: " + AstraleXConfig.radius(selectedModule) + "  (ЛКМ +1 / ПКМ -1)", x + 30, y + 187, 0xFFE7EDF5);
            g.fill(x + 18, y + 218, x + w - 18, y + 251, 0xFF1B293B);
            g.drawString(font, "Тип: " + AstraleXConfig.type(selectedModule) + "  (нажми, чтобы сменить)", x + 30, y + 231, 0xFFE7EDF5);
            g.drawString(font, "Радиус и тип применяются модулями, которым они нужны.", x + 20, y + h - 38, 0xFF8192A8);
        }
        g.drawString(font, "Нажми ESC, чтобы вернуться.", x + 20, y + h - 20, 0xFF8192A8);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        double mx = event.x();
        double my = event.y();
        int w = Math.min(560, this.width - 24);
        int h = Math.min(340, this.height - 24);
        int x = (this.width - w) / 2;
        int y = (this.height - h) / 2;

        if (selectedModule != null) {
            if (inside(mx, my, x + 18, y + 86, x + w - 18, y + 119)) {
                waitingForKey = true;
                return true;
            }
            if ("Меню AstraleX".equals(selectedModule)) return true;
            if (AstraleXConfig.isEffectModule(selectedModule)) {
                if (inside(mx, my, x + 18, y + 130, x + w - 18, y + 163)) {
                    int delta = event.button() == 1 ? -5 : 5;
                    AstraleXConfig.setEffectDurationSeconds(AstraleXConfig.effectDurationSeconds() + delta);
                }
                return true;
            }
            if ("FastUse".equals(selectedModule)) {
                if (inside(mx, my, x + 18, y + 130, x + w - 18, y + 163)) {
                    int delta = event.button() == 1 ? -1 : 1;
                    AstraleXConfig.setFastUseDelay(AstraleXConfig.fastUseDelay() + delta);
                }
                return true;
            }
            if (inside(mx, my, x + 18, y + 130, x + w - 18, y + 163)) {
                AstraleXConfig.cycleMode(selectedModule);
                return true;
            }
            if (inside(mx, my, x + 18, y + 174, x + w - 18, y + 207)) {
                int delta = event.button() == 1 ? -1 : 1;
                AstraleXConfig.setRadius(selectedModule, AstraleXConfig.radius(selectedModule) + delta);
                return true;
            }
            if (inside(mx, my, x + 18, y + 218, x + w - 18, y + 251)) {
                AstraleXConfig.cycleType(selectedModule);
                return true;
            }
            return true;
        }

        int side = 150;
        int cy = y + 60;
        for (String name : CATEGORIES.keySet()) {
            if (inside(mx, my, x + 16, cy - 4, x + side - 6, cy + 20)) {
                category = name;
                return true;
            }
            cy += 34;
        }

        int content = x + side + 24;
        int ry = y + 80;
        for (String module : CATEGORIES.get(category)) {
            if (inside(mx, my, content, ry - 3, x + w - 16, ry + 21)) {
                if ("Player Inspector".equals(module) && event.button() == 0) {
                    if (minecraft != null) minecraft.setScreen(new AstraleXPlayerScreen());
                } else if ("Меню AstraleX".equals(module) || event.button() == 1 || mx >= x + w - 112 && mx <= x + w - 76) {
                    selectedModule = module;
                } else if (mx >= x + w - 72) {
                    AstraleXConfig.setEnabled(module, !AstraleXConfig.enabled(module));
                }
                return true;
            }
            ry += 26;
        }
        return true;
    }

    private static int toAstraleXModifiers(int glfwModifiers) {
        int modifiers = 0;
        if ((glfwModifiers & GLFW.GLFW_MOD_CONTROL) != 0) modifiers |= 1;
        if ((glfwModifiers & GLFW.GLFW_MOD_SHIFT) != 0) modifiers |= 2;
        if ((glfwModifiers & GLFW.GLFW_MOD_ALT) != 0) modifiers |= 4;
        if ((glfwModifiers & GLFW.GLFW_MOD_SUPER) != 0) modifiers |= 8;
        return modifiers;
    }

    private static String formatModifiers(int modifiers) {
        StringBuilder value = new StringBuilder();
        if ((modifiers & 1) != 0) value.append("CTRL + ");
        if ((modifiers & 2) != 0) value.append("SHIFT + ");
        if ((modifiers & 4) != 0) value.append("ALT + ");
        if ((modifiers & 8) != 0) value.append("SUPER + ");
        return value.toString();
    }

    private static boolean inside(double mx, double my, int x1, int y1, int x2, int y2) {
        return mx >= x1 && mx <= x2 && my >= y1 && my <= y2;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (waitingForKey && selectedModule != null) {
            if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
                waitingForKey = false;
                return true;
            }
            int modifiers = toAstraleXModifiers(event.modifiers());
            AstraleXConfig.setKey(selectedModule, event.key(), modifiers);
            waitingForKey = false;
            return true;
        }
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            if (selectedModule != null) {
                selectedModule = null;
                return true;
            }
            onClose();
            return true;
        }
        return super.keyPressed(event);
    }

    @Override
    public void onClose() {
        if (minecraft != null) minecraft.setScreen(null);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
