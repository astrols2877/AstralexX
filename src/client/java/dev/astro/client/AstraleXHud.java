package dev.astro.client;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.EntityHitResult;

public final class AstraleXHud {
    private AstraleXHud() {}

    public static void register() {
        HudElementRegistry.addLast(Identifier.fromNamespaceAndPath("astralex", "information_hud"), (graphics, deltaTracker) -> {
            Minecraft client = Minecraft.getInstance();
            if (client.player == null || client.level == null || client.options.hideGui) return;
            int y = 8;
            var player = client.player;

            if (AstraleXConfig.enabled("FPS")) {
                y = draw(graphics, client, "FPS: " + client.getFps(), y);
            }
            if (AstraleXConfig.enabled("Координаты")) {
                y = draw(graphics, client, "XYZ: " + player.getBlockX() + " / " + player.getBlockY() + " / " + player.getBlockZ(), y);
            }
            if (AstraleXConfig.enabled("Информация об игроке")) {
                y = draw(graphics, client, "Игрок: " + player.getName().getString() + " | HP: " + Math.round(player.getHealth()), y);
                String dimension = client.level.dimension().toString();
                String biome = client.level.getBiome(player.blockPosition()).unwrapKey().map(Object::toString).orElse("unknown");
                y = draw(graphics, client, "Мир: " + dimension + " | Биом: " + biome, y);
            }
            if (AstraleXConfig.enabled("Скорость")) {
                double speed = player.getDeltaMovement().horizontalDistance() * 20.0;
                y = draw(graphics, client, String.format(java.util.Locale.ROOT, "Скорость: %.2f блок/с", speed), y);
            }
            if (AstraleXConfig.enabled("Направление")) {
                y = draw(graphics, client, "Направление: " + player.getDirection().getName(), y);
            }
            if (AstraleXConfig.enabled("Время мира")) {
                long time = Math.floorMod(client.level.getDayTime(), 24000L);
                int hour = (int) ((time / 1000L + 6L) % 24L);
                int minute = (int) (time % 1000L * 60L / 1000L);
                y = draw(graphics, client, String.format(java.util.Locale.ROOT, "Время мира: %02d:%02d", hour, minute), y);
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
            if (AstraleXConfig.enabled("Предмет в руке")) {
                ItemStack held = player.getMainHandItem();
                y = draw(graphics, client, "В руке: " + (held.isEmpty() ? "пусто" : held.getHoverName().getString()), y);
            }
            if (AstraleXConfig.enabled("Броня") || AstraleXConfig.enabled("Чары брони") || AstraleXConfig.enabled("Прочность брони")) {
                y = draw(graphics, client, "Броня:", y);
                EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
                String[] names = {"Шлем", "Нагрудник", "Поножи", "Ботинки"};
                for (int i = 0; i < slots.length; i++) {
                    ItemStack stack = player.getItemBySlot(slots[i]);
                    if (stack.isEmpty()) {
                        y = draw(graphics, client, names[i] + ": нет", y);
                    } else {
                        y = draw(graphics, client, names[i] + ": " + stack.getHoverName().getString(), y);
                        if (AstraleXConfig.enabled("Прочность брони") && stack.isDamageableItem()) {
                            int remaining = stack.getMaxDamage() - stack.getDamageValue();
                            int percent = Math.round(remaining * 100.0f / stack.getMaxDamage());
                            y = draw(graphics, client, "  Прочность: " + percent + "%", y);
                        }
                        if (AstraleXConfig.enabled("Чары брони")) {
                            for (var enchantment : stack.getEnchantments().keySet()) {
                                String id = enchantment.unwrapKey().map(Object::toString).map(key -> key.substring(key.lastIndexOf("/") + 1).replace("]", "").trim()).orElse("unknown");
                                String name = Component.translatable("enchantment.minecraft." + id).getString();
                                int level = stack.getEnchantments().getLevel(enchantment);
                                y = draw(graphics, client, "  " + name + " " + level, y);
                            }
                        }
                    }
                }
            }
            if (AstraleXConfig.enabled("Информация о цели") && client.hitResult instanceof EntityHitResult hit) {
                var target = hit.getEntity();
                double distance = player.distanceTo(target);
                if (distance <= AstraleXConfig.radius("Информация о цели")) {
                    if (target instanceof net.minecraft.world.entity.player.Player targetPlayer && AstraleXConfig.enabled("Большая панель цели")) {
                        drawPlayerCard(graphics, client, targetPlayer);
                    }
                    String line = "Цель: " + target.getName().getString() + " | " + String.format(java.util.Locale.ROOT, "%.1f", distance) + " м";
                    if (target instanceof LivingEntity living) {
                        line += " | HP: " + Math.round(living.getHealth());
                    }
                    y = draw(graphics, client, line, y);
                }
            }
        });
    }

    private static void drawPlayerCard(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client, net.minecraft.world.entity.player.Player target) {
        if (client.player == null) return;
        int x = Math.max(8, client.getWindow().getGuiScaledWidth() - 198);
        int y = 8;
        graphics.fill(x, y, x + 190, y + 112, 0xDD101A2A);
        graphics.fill(x, y, x + 190, y + 3, 0xFF55BFFF);
        graphics.drawString(client.font, "ЦЕЛЬ: " + target.getName().getString(), x + 8, y + 9, 0xFFFFFFFF, true);
        graphics.drawString(client.font, "HP: " + Math.round(target.getHealth()) + " / " + Math.round(target.getMaxHealth()), x + 8, y + 23, 0xFFFF7777, true);
        graphics.drawString(client.font, "Броня: " + target.getArmorValue(), x + 8, y + 36, 0xFFE8F4FF, true);
        graphics.drawString(client.font, String.format(java.util.Locale.ROOT, "Дистанция: %.1f м", client.player.distanceTo(target)), x + 8, y + 49, 0xFFE8F4FF, true);
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        String[] names = {"Шлем", "Нагр.", "Пон.", "Бот."};
        int itemX = x + 8;
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = target.getItemBySlot(slots[i]);
            String label = names[i] + ": " + (stack.isEmpty() ? "—" : stack.getHoverName().getString());
            graphics.drawString(client.font, label, itemX, y + 64 + i * 11, 0xFFBFD8F0, true);
        }
    }

    private static int draw(net.minecraft.client.gui.GuiGraphics graphics, Minecraft client, String text, int y) {
        graphics.drawString(client.font, text, 8, y, 0xFFE8F4FF, true);
        return y + 11;
    }
}
