package io.github.hiveko.conveniencetweaks.mixin.walkspeed;

import io.github.hiveko.conveniencetweaks.WalkSpeed;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Walking speed on the wheel: the chosen speed is set at the start of the tick of the player's own player object,
 * before the game reads the walking speed for that tick ({@code Player.aiStep}, called from here). A value the
 * server sent since the last tick is seen here first, so it never applies unmultiplied for a tick. Only this
 * player object is touched: not other players, and not the single-player world's server side
 * ({@link WalkSpeed}). {@code LocalPlayer.tick()} is there in 1.21.1 to 26.4.1. Left out while Scroll Walk is
 * installed.
 */
@Mixin(LocalPlayer.class)
public abstract class WalkSpeedTickMixin {
    @Inject(method = "tick", at = @At("HEAD"))
    private void convenienceTweaks$walkSpeed(CallbackInfo ci) {
        WalkSpeed.playerTick((LocalPlayer) (Object) this);
    }
}
