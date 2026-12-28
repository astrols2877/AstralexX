package dev.astro.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class AstraleXPlayerScreen extends Screen {
    private Player selected;

    public AstraleXPlayerScreen() {
        super(Component.literal("AstraleX Player Inspector"));
    }

    @Override
    public void render(GuiGraphics g, int mouseX, int mouseY, float partialTick) {
        Minecraft mc = Minecraft.getInstance();
        int w = Math.min(620, width - 20);
        int h = Math.min(370, height - 20);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        g.fill(0, 0, width, height, 0x99050912);
        g.fill(x, y, x + w, y + h, 0xFF111827);
        g.fill(x, y, x + w, y + 38, 0xFF17243A);
        g.drawString(font, "PLAYER INSPECTOR", x + 14, y + 14, 0xFF75C9FF);
        g.drawString(font, "ESC — назад", x + w - 90, y + 14, 0xFF9AAAC0);

        g.fill(x + 10, y + 48, x + 190, y + h - 10, 0xFF0C1422);
        g.drawString(font, "Игроки в мире", x + 20, y + 58, 0xFFFFFFFF);
        if (mc.level != null && mc.player != null) {
            int rowY = y + 82;
            for (Player player : mc.level.players()) {
                if (player == mc.player) continue;
                boolean active = player == selected;
                g.fill(x + 16, rowY - 4, x + 184, rowY + 19, active ? 0xFF244D70 : 0xFF1B293B);
                g.drawString(font, player.getName().getString(), x + 24, rowY + 3, 0xFFE7EDF5);
                rowY += 28;
            }
        }

        int dx = x + 208;
        g.drawString(font, "Информация об игроке", dx, y + 58, 0xFFFFFFFF);
        if (selected == null || mc.level == null || !mc.level.players().contains(selected)) {
            g.drawString(font, "Выбери игрока из списка слева.", dx, y + 86, 0xFF9AAAC0);
        } else {
            int line = y + 84;
            line = draw(g, "Имя: " + selected.getName().getString(), dx, line);
            line = draw(g, "Здоровье: " + Math.round(selected.getHealth()) + " / " + Math.round(selected.getMaxHealth()), dx, line);
            line = draw(g, "Броня: " + selected.getArmorValue(), dx, line);
            if (mc.player != null) line = draw(g, String.format(java.util.Locale.ROOT, "Расстояние: %.1f блоков", mc.player.distanceTo(selected)), dx, line);
            line = draw(g, "Экипировка и зачарования:", dx, line + 5);
            EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND};
            String[] names = {"Шлем", "Нагрудник", "Поножи", "Ботинки", "Правая рука", "Левая рука"};
            for (int i = 0; i < slots.length; i++) {
                ItemStack stack = selected.getItemBySlot(slots[i]);
                line = draw(g, names[i] + ": " + (stack.isEmpty() ? "нет" : stack.getHoverName().getString()), dx, line);
                if (!stack.isEmpty() && stack.isDamageableItem()) {
                    int durability = Math.round((stack.getMaxDamage() - stack.getDamageValue()) * 100.0f / stack.getMaxDamage());
                    line = draw(g, "  Прочность: " + durability + "%", dx + 8, line);
                }
                if (!stack.isEmpty()) {
                    for (var enchantment : stack.getEnchantments().keySet()) {
                        String id = enchantment.unwrapKey().map(Object::toString).map(key -> key.substring(key.lastIndexOf("/") + 1).replace("]", "").trim()).orElse("unknown");
                        String name = Component.translatable("enchantment.minecraft." + id).getString();
                        line = draw(g, "  " + name + " " + stack.getEnchantments().getLevel(enchantment), dx + 8, line);
                    }
                }
            }
        }
        super.render(g, mouseX, mouseY, partialTick);
    }

    private int draw(GuiGraphics g, String value, int x, int y) {
        g.drawString(font, value, x, y, 0xFFE7EDF5);
        return y + 13;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubled) {
        Minecraft mc = Minecraft.getInstance();
        int w = Math.min(620, width - 20);
        int h = Math.min(370, height - 20);
        int x = (width - w) / 2;
        int y = (height - h) / 2;
        if (mc.level != null && mc.player != null && event.x() >= x + 16 && event.x() <= x + 184) {
            int row = (int) ((event.y() - (y + 78)) / 28);
            int index = 0;
            for (Player player : mc.level.players()) {
                if (player == mc.player) continue;
                if (index++ == row && row >= 0) {
                    selected = player;
                    return true;
                }
            }
        }
        return true;
    }

    @Override
    public boolean keyPressed(KeyEvent event) {
        if (event.key() == GLFW.GLFW_KEY_ESCAPE) {
            if (minecraft != null) minecraft.setScreen(new AstraleXScreen());
            return true;
        }
        return super.keyPressed(event);
    }

    @Override public boolean isPauseScreen() { return false; }
}
