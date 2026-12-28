package io.github.hiveko.conveniencetweaks.mixin.seeinthedark;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.SeeInTheDark;
import net.minecraft.client.renderer.LightTexture;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Slice;

/**
 * See in the dark, 1.21.x: the game's light texture is made as if the player had Night Vision and the brightness
 * setting were at 100% ({@link SeeInTheDark}). The strength of the effect comes from {@code NightVisionScaleMixin}.
 */
@Mixin(LightTexture.class)
public abstract class LightTextureMixin {
    /** The first question about an effect is the one about Night Vision (the second is Conduit Power). */
    @ModifyExpressionValue(method = "updateLightTexture", at = @At(value = "INVOKE", ordinal = 0,
            target = "Lnet/minecraft/client/player/LocalPlayer;hasEffect(Lnet/minecraft/core/Holder;)Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$nightVision(boolean has) {
        return has || SeeInTheDark.active();
    }

    @ModifyExpressionValue(method = "updateLightTexture",
            slice = @Slice(from = @At(value = "INVOKE",
                    target = "Lnet/minecraft/client/Options;gamma()Lnet/minecraft/client/OptionInstance;")),
            at = @At(value = "INVOKE", ordinal = 0, target = "Ljava/lang/Double;floatValue()F"))
    // Called by Mixin. skipcq: JAVA-W0324
    private float convenienceTweaks$brightness(float setting) {
        return SeeInTheDark.active() ? Math.max(setting, 1.0F) : setting;
    }
}
