package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.ghast.GhastControls;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(HappyGhast.class)
public abstract class GhastFlightMixin {
    // Change the requested input only. Vanilla still handles turning, glide, drag, collision and packets.
    @Inject(method = "getRiddenInput", at = @At("RETURN"), cancellable = true)
    private void convenienceTweaks$steer(Player rider, Vec3 input, CallbackInfoReturnable<Vec3> cir) {
        Vec3 vanilla = cir.getReturnValue();
        Vec3 adjusted = GhastControls.steer((HappyGhast) (Object) this, rider, vanilla);
        if (adjusted != vanilla) cir.setReturnValue(adjusted);
    }
}
