package io.github.hiveko.conveniencetweaks.mixin.seeinthedark;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.SeeInTheDark;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Slice;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * See in the dark, 26.x: the values the game makes its light texture from are put together as if the brightness
 * setting were at 100% and Night Vision at full strength ({@link SeeInTheDark}). The colours of the dimension and the
 * Darkness effect stay the game's.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapStateMixin {
    /** The brightness setting where the game reads it, so that it takes the Darkness effect's share off itself. */
    @ModifyExpressionValue(method = "extract",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Ljava/lang/Double;floatValue()F"))
    // Called by Mixin. skipcq: JAVA-W0324
    private float convenienceTweaks$brightness(float setting) {
        return SeeInTheDark.active() ? Math.max(setting, 1.0F) : setting;
    }

    @Inject(method = "extract", at = @At("TAIL"))
    private void convenienceTweaks$nightVision(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (SeeInTheDark.active()) state.nightVisionEffectIntensity = 1.0F;
    }
}
