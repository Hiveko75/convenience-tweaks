package io.github.hiveko.conveniencetweaks.mixin.elytra;

import io.github.hiveko.conveniencetweaks.ElytraSwap;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elytra swap: puts the elytra on right before the game, after a jump in the air, checks whether gliding can start
 * ({@code LocalPlayer.aiStep} calls {@code tryToStartFallFlying} only then). 1.21.11 and 26.x; 1.21.1 has its own
 * mixin. Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(LocalPlayer.class)
public abstract class ElytraJumpMixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;tryToStartFallFlying()Z"))
    private void convenienceTweaks$wearElytra(CallbackInfo ci) {
        ElytraSwap.onJumpInAir((LocalPlayer) (Object) this);
    }
}
