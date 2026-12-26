package dev.astro.client.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import net.minecraft.client.renderer.LightTexture;
import dev.astro.client.AstraleXFullbright;
import net.minecraft.world.level.dimension.DimensionType;

@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    @Inject(method = "getBrightness(Lnet/minecraft/world/level/dimension/DimensionType;I)F", at = @At("HEAD"), cancellable = true)
    private static void astralex$fullbright(DimensionType dimension, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (AstraleXFullbright.enabled()) cir.setReturnValue(1.0F);
    }

    @Inject(method = "getBrightness(FI)F", at = @At("HEAD"), cancellable = true)
    private static void astralex$fullbrightAmbient(float ambientLight, int lightLevel, CallbackInfoReturnable<Float> cir) {
        if (AstraleXFullbright.enabled()) cir.setReturnValue(1.0F);
    }
}
