package dev.astro.client;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.PotionItem;
import dev.astro.client.mixin.MinecraftAccessor;
import org.lwjgl.glfw.GLFW;

public final class AstraleXModules {
    private static final Map<String, Boolean> LAST_BIND_STATE = new HashMap<>();
    private static boolean sprintWasEnabledByModule;
    private static final Map<String, Boolean> EFFECTS_APPLIED = new HashMap<>();
    private static final Map<UUID, Boolean> INVISIBILITY_GLOW_BACKUP = new HashMap<>();
    private static final Map<UUID, ItemEntity> ITEM_GLOW_ENTITIES = new HashMap<>();
    private static final Map<UUID, Boolean> ITEM_GLOW_BACKUP = new HashMap<>();

    private AstraleXModules() {}

    public static void tick(Minecraft client) {
        if (client.player == null || client.level == null) return;

        long window = client.getWindow().handle();
        if (client.screen == null) {
            updateBind("Автобег", window);
            updateBind("Полная яркость", window);
            updateBind("Ночное зрение", window);
            updateBind("Координаты", window);
            updateBind("Информация об игроке", window);
            updateBind("Инвентарь", window);
            updateBind("Броня", window);
            updateBind("Чары брони", window);
            updateBind("FPS", window);
            updateBind("Скорость", window);
            updateBind("Направление", window);
            updateBind("Время мира", window);
            updateBind("Прочность брони", window);
            updateBind("Предмет в руке", window);
            updateBind("Информация о цели", window);
            updateBind("Большая панель цели", window);
            updateBind("Anti-Invisibility", window);
            updateBind("Невидимость", window);
            updateBind("Ускорение", window);
            updateBind("Прыгучесть", window);
            updateBind("Огнестойкость", window);
            updateBind("Подводное дыхание", window);
            updateBind("Подсветка предметов", window);
            updateBind("FastUse", window);
        }

        updateInvisiblePlayers(client);
        updateDroppedItemGlow(client);
        updateFastUse(client);
        int effectDuration = AstraleXConfig.effectDurationSeconds() * 20;
        int refreshBefore = 10 * 20;
        maintainEffect(client, "Ночное зрение", MobEffects.NIGHT_VISION, effectDuration, refreshBefore);
        maintainEffect(client, "Невидимость", MobEffects.INVISIBILITY, effectDuration, refreshBefore);
        maintainEffect(client, "Ускорение", MobEffects.MOVEMENT_SPEED, effectDuration, refreshBefore);
        maintainEffect(client, "Прыгучесть", MobEffects.JUMP_BOOST, effectDuration, refreshBefore);
        maintainEffect(client, "Огнестойкость", MobEffects.FIRE_RESISTANCE, effectDuration, refreshBefore);
        maintainEffect(client, "Подводное дыхание", MobEffects.WATER_BREATHING, effectDuration, refreshBefore);

        if (AstraleXConfig.enabled("Автобег")) {
            boolean movingForward = client.options.keyUp.isDown();
            if (movingForward && !client.player.isCrouching() && !client.player.isFallFlying()) {
                client.player.setSprinting(true);
                sprintWasEnabledByModule = true;
            } else if (sprintWasEnabledByModule) {
                client.player.setSprinting(false);
                sprintWasEnabledByModule = false;
            }
        } else if (sprintWasEnabledByModule) {
            client.player.setSprinting(false);
            sprintWasEnabledByModule = false;
        }
    }


    private static void maintainEffect(Minecraft client, String module, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect, int durationTicks, int refreshBeforeTicks) {
        boolean enabled = AstraleXConfig.enabled(module);
        boolean appliedByModule = EFFECTS_APPLIED.getOrDefault(module, false);
        if (!enabled) {
            if (appliedByModule) client.player.removeEffect(effect);
            EFFECTS_APPLIED.remove(module);
            return;
        }
        var current = client.player.getEffect(effect);
        if (current == null) {
            client.player.addEffect(new MobEffectInstance(effect, durationTicks, 0, true, false, false));
            EFFECTS_APPLIED.put(module, true);
        } else if (appliedByModule && current.endsWithin(refreshBeforeTicks)) {
            client.player.addEffect(new MobEffectInstance(effect, durationTicks, 0, true, false, false));
        }
    }

    private static void updateDroppedItemGlow(Minecraft client) {
        boolean enabled = AstraleXConfig.enabled("Подсветка предметов");
        Set<UUID> seen = new HashSet<>();
        if (enabled) {
            double radius = AstraleXConfig.radius("Подсветка предметов");
            for (ItemEntity item : client.level.getEntitiesOfClass(ItemEntity.class, client.player.getBoundingBox().inflate(radius))) {
                UUID id = item.getUUID();
                seen.add(id);
                ITEM_GLOW_BACKUP.putIfAbsent(id, item.isCurrentlyGlowing());
                ITEM_GLOW_ENTITIES.putIfAbsent(id, item);
                item.setGlowingTag(true);
            }
        }
        for (UUID id : new HashSet<>(ITEM_GLOW_BACKUP.keySet())) {
            if (!enabled || !seen.contains(id)) {
                ItemEntity entity = ITEM_GLOW_ENTITIES.remove(id);
                Boolean wasGlowing = ITEM_GLOW_BACKUP.remove(id);
                if (entity != null && wasGlowing != null) entity.setGlowingTag(wasGlowing);
            }
        }
    }

    private static void updateFastUse(Minecraft client) {
        if (!AstraleXConfig.enabled("FastUse") || client.screen != null || !client.options.keyUse.isDown()) return;
        ItemStack main = client.player.getMainHandItem();
        ItemStack offhand = client.player.getOffhandItem();
        if (!isFastUseItem(main) && !isFastUseItem(offhand)) return;

        MinecraftAccessor accessor = (MinecraftAccessor) (Object) client;
        int minimumDelay = AstraleXConfig.fastUseDelay();
        if (accessor.astralex$getRightClickDelay() > minimumDelay) {
            accessor.astralex$setRightClickDelay(minimumDelay);
        }
    }

    private static boolean isFastUseItem(ItemStack stack) {
        if (stack.isEmpty()) return false;
        var item = stack.getItem();
        return stack.get(DataComponents.FOOD) != null || item instanceof PotionItem
                || item == Items.MILK_BUCKET || item == Items.HONEY_BOTTLE;
    }

    private static void updateInvisiblePlayers(Minecraft client) {
        boolean enabled = AstraleXConfig.enabled("Anti-Invisibility");
        for (var other : client.level.players()) {
            if (other == client.player) continue;
            UUID id = other.getUUID();
            if (enabled && other.isInvisible()) {
                INVISIBILITY_GLOW_BACKUP.putIfAbsent(id, other.isCurrentlyGlowing());
                other.setGlowingTag(true);
            } else {
                Boolean wasGlowing = INVISIBILITY_GLOW_BACKUP.remove(id);
                if (wasGlowing != null) other.setGlowingTag(wasGlowing);
            }
        }
        if (!enabled) INVISIBILITY_GLOW_BACKUP.clear();
    }

    public static int currentModifiers(long window) {
        return currentModifiers(window, 0);
    }

    public static int currentModifiers(long window, int primaryKey) {
        int modifiers = 0;
        if (primaryKey != GLFW.GLFW_KEY_LEFT_CONTROL && primaryKey != GLFW.GLFW_KEY_RIGHT_CONTROL
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_CONTROL) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_CONTROL) == GLFW.GLFW_PRESS)) modifiers |= 1;
        if (primaryKey != GLFW.GLFW_KEY_LEFT_SHIFT && primaryKey != GLFW.GLFW_KEY_RIGHT_SHIFT
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SHIFT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SHIFT) == GLFW.GLFW_PRESS)) modifiers |= 2;
        if (primaryKey != GLFW.GLFW_KEY_LEFT_ALT && primaryKey != GLFW.GLFW_KEY_RIGHT_ALT
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_ALT) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_ALT) == GLFW.GLFW_PRESS)) modifiers |= 4;
        if (primaryKey != GLFW.GLFW_KEY_LEFT_SUPER && primaryKey != GLFW.GLFW_KEY_RIGHT_SUPER
                && (GLFW.glfwGetKey(window, GLFW.GLFW_KEY_LEFT_SUPER) == GLFW.GLFW_PRESS
                || GLFW.glfwGetKey(window, GLFW.GLFW_KEY_RIGHT_SUPER) == GLFW.GLFW_PRESS)) modifiers |= 8;
        return modifiers;
    }

    private static void updateBind(String module, long window) {
        int key = AstraleXConfig.key(module);
        if (key == 0) return;

        boolean down = GLFW.glfwGetKey(window, key) == GLFW.GLFW_PRESS
                && currentModifiers(window) == AstraleXConfig.modifiers(module);
        boolean wasDown = LAST_BIND_STATE.getOrDefault(module, false);
        if ("Удержание".equals(AstraleXConfig.mode(module))) {
            if (AstraleXConfig.enabled(module) != down) AstraleXConfig.setEnabled(module, down);
        } else if (down && !wasDown) {
            AstraleXConfig.setEnabled(module, !AstraleXConfig.enabled(module));
        }
        LAST_BIND_STATE.put(module, down);
    }
}
