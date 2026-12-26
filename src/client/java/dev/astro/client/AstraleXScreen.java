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
    private static final List<String> CATEGORIES = List.of("Movement", "Visual", "Player", "Tools", "Combat", "Settings");
    private static final Map<String, List<String>> FEATURES = Map.of(
        "Movement", List.of("Fly", "Speed", "Auto Sprint", "No Fall"),
        "Visual", List.of("Fullbright", "Night Vision", "X-Ray", "Freecam"),
        "Player", List.of("Player Info", "Coordinates", "Armor Status"),
        "Tools", List.of("Command Panel", "Waypoints", "Screenshot"),
        "Combat", List.of("Combat HUD"),
        "Settings", List.of("GUI Sounds", "Show Tooltips")
    );

    private final Map<String, Boolean> enabled = new LinkedHashMap<>();
    private String selectedCategory = "Movement";

    public AstraleXScreen() {
        super(Component.literal("AstraleX"));
        for (List<String> names : FEATURES.values()) {
            for (String name : names) enabled.put(name, false);
        }
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        int panelWidth = Math.min(520, this.width - 32);
        int panelHeight = Math.min(310, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;

        graphics.fill(0, 0, this.width, this.height, 0x99050912);
        graphics.fill(left, top, left + panelWidth, top + panelHeight, 0xFF111827);
        graphics.fill(left, top, left + panelWidth, top + 38, 0xFF17243A);
        graphics.drawString(this.font, "AstraleX", left + 16, top + 13, 0xFF75C9FF);
        graphics.drawString(this.font, "1.21.11  |  Right Shift / ESC", left + panelWidth - 174, top + 13, 0xFF9AAAC0);

        int sidebarWidth = 142;
        graphics.fill(left + 10, top + 48, left + sidebarWidth, top + panelHeight - 10, 0xFF0C1422);
        int categoryY = top + 58;
        for (String category : CATEGORIES) {
            boolean active = category.equals(selectedCategory);
            graphics.fill(left + 16, categoryY - 4, left + sidebarWidth - 6, categoryY + 19, active ? 0xFF244D70 : 0xFF0C1422);
            graphics.drawString(this.font, category, left + 25, categoryY + 3, active ? 0xFFFFFFFF : 0xFFB8C5D6);
            categoryY += 34;
        }

        int contentLeft = left + sidebarWidth + 24;
        graphics.drawString(this.font, selectedCategory, contentLeft, top + 55, 0xFFFFFFFF);
        int rowY = top + 82;
        for (String feature : FEATURES.getOrDefault(selectedCategory, List.of())) {
            boolean active = enabled.getOrDefault(feature, false);
            graphics.fill(contentLeft, rowY - 5, left + panelWidth - 16, rowY + 22, 0xFF1B293B);
            graphics.drawString(this.font, feature, contentLeft + 10, rowY + 4, 0xFFE7EDF5);
            int toggleLeft = left + panelWidth - 76;
            graphics.fill(toggleLeft, rowY, toggleLeft + 48, rowY + 16, active ? 0xFF2479B8 : 0xFF465366);
            graphics.drawCenteredString(this.font, active ? "ON" : "OFF", toggleLeft + 24, rowY + 4, 0xFFFFFFFF);
            rowY += 36;
        }
        graphics.drawString(this.font, "UI preview — feature logic is not wired yet.", left + 16, top + panelHeight - 20, 0xFF8192A8);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        if (event.button() != 0) return super.mouseClicked(event, doubled);
        double mouseX = event.x();
        double mouseY = event.y();
        int panelWidth = Math.min(520, this.width - 32);
        int panelHeight = Math.min(310, this.height - 32);
        int left = (this.width - panelWidth) / 2;
        int top = (this.height - panelHeight) / 2;
        int sidebarWidth = 142;

        int categoryY = top + 58;
        for (String category : CATEGORIES) {
            if (mouseX >= left + 16 && mouseX <= left + sidebarWidth - 6 && mouseY >= categoryY - 4 && mouseY <= categoryY + 19) {
                selectedCategory = category;
                return true;
            }
            categoryY += 34;
        }

        int contentLeft = left + sidebarWidth + 24;
        int rowY = top + 82;
        for (String feature : FEATURES.getOrDefault(selectedCategory, List.of())) {
            if (mouseX >= contentLeft && mouseX <= left + panelWidth - 16 && mouseY >= rowY - 5 && mouseY <= rowY + 22) {
                enabled.put(feature, !enabled.getOrDefault(feature, false));
                return true;
            }
            rowY += 36;
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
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
