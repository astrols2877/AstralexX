package dev.astro.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

public final class AstraleXHud {
    private AstraleXHud() {}

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("astralex", "information_hud"), (graphics, deltaTracker) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.level == null || client.options.hideGui) return;
            int y = 8;
            var player = client.player;

            if (AstraleXConfig.enabled("Координаты")) {
                y = draw(graphics, client, "XYZ: " + player.getBlockX() + " / " + player.getBlockY() + " / " + player.getBlockZ(), y);
            }
            if (AstraleXConfig.enabled("Информация об игроке")) {
                y = draw(graphics, client, "Игрок: " + player.getName().getString() + " | HP: " + Math.round(player.getHealth()), y);
                String dimension = client.level.dimension().location().toString();
                String biome = client.level.getBiome(player.blockPosition()).unwrapKey().map(key -> key.location().toString()).orElse("unknown");
                y = draw(graphics, client, "Мир: " + dimension + " | Биом: " + biome, y);
            }
            if (AstraleXConfig.enabled("Инвентарь")) {
                y = draw(graphics, client, "Инвентарь:", y);
                for (int slot = 0; slot < 36; slot++) {
                    ItemStack stack = player.getInventory().getItem(slot);
                    if (!stack.isEmpty()) {
                        y = draw(graphics, client, (slot + 1) + ". " + stack.getHoverName().getString() + " x" + stack.getCount(), y);
                    }
                }
            }
            if (AstraleXConfig.enabled("Броня") || AstraleXConfig.enabled("Чары брони")) {
                y = draw(graphics, client, "Броня:", y);
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                String[] names = {"Шлем", "Нагрудник", "Поножи", "Ботинки"};
                for (int i = 0; i < slots.length; i++) {
                    ItemStack stack = player.getItemBySlot(slots[i]);
                    if (stack.isEmpty()) {
                        y = draw(graphics, client, names[i] + ": нет", y);
                    } else {
                        y = draw(graphics, client, names[i] + ": " + stack.getHoverName().getString(), y);
                        if (AstraleXConfig.enabled("Чары брони")) {
                            for (var enchantment : stack.getEnchantments().keySet()) {
                                String id = enchantment.unwrapKey().map(key -> key.location().getPath()).orElse("unknown");
                                String name = Component.translatable("enchantment.minecraft." + id).getString();
                                int level = stack.getEnchantments().getLevel(enchantment);
                                y = draw(graphics, client, "  " + name + " " + level, y);
                            }
                        }
                    }
                }
            }
        });
    }

    private static int draw(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client, String text, int y) {
        graphics.drawString(client.font, text, 8, y, 0xFFE8F4FF, true);
        return y + 11;
    }
}
