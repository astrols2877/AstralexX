package dev.astro.client.mixin;

import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin(Minecraft.class)
public interface MinecraftAccessor {
    @Accessor("rightClickDelay")
    int astralex$getRightClickDelay();

    @Accessor("rightClickDelay")
    void astralex$setRightClickDelay(int delay);
}
