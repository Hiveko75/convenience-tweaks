package io.github.hiveko.conveniencetweaks.mixin.seeinthedark;

import io.github.hiveko.conveniencetweaks.SeeInTheDark;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightmapRenderStateExtractor;
import net.minecraft.client.renderer.state.LightmapRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * See in the dark, 26.x: once per tick, after the game has put together the values its light texture is made from,
 * Night Vision goes to full strength and the brightness to 100% ({@link SeeInTheDark}). The colours of the dimension
 * and the Darkness effect stay as the game set them.
 */
@Mixin(LightmapRenderStateExtractor.class)
public abstract class LightmapStateMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "extract", at = @At("TAIL"))
    private void convenienceTweaks$lightUp(LightmapRenderState state, float partialTick, CallbackInfo ci) {
        if (!SeeInTheDark.active()) return;
        state.nightVisionEffectIntensity = 1.0F;
        state.brightness = SeeInTheDark.fullBrightness(minecraft.options.gamma().get().floatValue(), state.brightness);
    }
}
