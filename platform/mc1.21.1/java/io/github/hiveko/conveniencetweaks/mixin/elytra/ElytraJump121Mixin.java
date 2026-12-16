package io.github.hiveko.conveniencetweaks.mixin.elytra;

import io.github.hiveko.conveniencetweaks.ElytraSwap;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Elytra swap, 1.21.1: after a jump in the air, {@code LocalPlayer.aiStep} reads the chest slot to see whether an
 * elytra is worn before it starts gliding (newer versions call {@code tryToStartFallFlying} instead). The elytra is
 * put on just before that read, so the same jump starts the glide. Not applied when a mod that clashes with it is
 * installed ({@code Overlaps}).
 */
@Mixin(LocalPlayer.class)
public abstract class ElytraJump121Mixin {
    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/LocalPlayer;getItemBySlot(Lnet/minecraft/world/entity/EquipmentSlot;)Lnet/minecraft/world/item/ItemStack;"))
    private void convenienceTweaks$wearElytra(CallbackInfo ci) {
        ElytraSwap.onJumpInAir((LocalPlayer) (Object) this);
    }
}
