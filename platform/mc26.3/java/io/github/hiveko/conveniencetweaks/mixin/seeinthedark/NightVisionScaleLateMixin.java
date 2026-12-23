package io.github.hiveko.conveniencetweaks.mixin.seeinthedark;

import io.github.hiveko.conveniencetweaks.SeeInTheDark;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * See in the dark, 26.2 and later: the strength of Night Vision is "full" for the player. The game itself asks only for a
 * player who has the effect; Iris asks always, for the shader packs' nightVision value ({@link SeeInTheDark}).
 */
@Mixin(GameRenderer.class)
public abstract class NightVisionScaleLateMixin {
    @Inject(method = "nightVisionScale", at = @At("HEAD"), cancellable = true)
    private static void convenienceTweaks$fullNightVision(LivingEntity entity, float partialTick,
            CallbackInfoReturnable<Float> cir) {
        if (SeeInTheDark.activeFor(entity)) cir.setReturnValue(1.0F);
    }
}
