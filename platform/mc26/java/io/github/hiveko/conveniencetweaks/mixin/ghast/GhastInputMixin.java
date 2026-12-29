package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.ghast.GhastControls;
import io.github.hiveko.conveniencetweaks.ghast.GhastKeys;
import io.github.hiveko.conveniencetweaks.ghast.GhastPilot;
import net.minecraft.client.player.LocalPlayer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class GhastInputMixin implements GhastPilot {
    @Unique private GhastKeys convenienceTweaks$flight;

    @Override
    public GhastKeys convenienceTweaks$ghastKeys() {
        return convenienceTweaks$flight;
    }

    // Sample after bindings and input mods, before vanilla uses and sends the dismount bit.
    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
    private void convenienceTweaks$readGhastControls(CallbackInfo ci) {
        convenienceTweaks$flight = GhastControls.read((LocalPlayer) (Object) this, convenienceTweaks$flight);
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void convenienceTweaks$leaveGhast(CallbackInfo ci) {
        convenienceTweaks$flight = null;
    }
}
