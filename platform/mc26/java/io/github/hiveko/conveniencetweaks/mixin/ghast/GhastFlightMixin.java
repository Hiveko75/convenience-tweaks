package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.Tweaks;
import io.github.hiveko.conveniencetweaks.ghast.GhastKeys;
import io.github.hiveko.conveniencetweaks.ghast.GhastPilot;
import net.minecraft.world.entity.ai.attributes.Attributes;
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
        if (!(rider instanceof GhastPilot pilot)) return;
        GhastKeys keys = pilot.convenienceTweaks$ghastKeys();
        HappyGhast ghast = (HappyGhast) (Object) this;
        if (keys == null || !keys.active(ghast) || !Tweaks.happyGhastControls()) return;
        Vec3 vanilla = cir.getReturnValue();
        double scale = keys.longitudinalScale(rider.zza, Tweaks.happyGhastBoost());
        boolean jumping = rider.isJumping();
        if (scale == 1.0 && !jumping && !keys.descending()) return;
        // Match HappyGhast.getRiddenInput's coefficient and the current mount's actual attribute.
        double unit = 3.9F * ghast.getAttributeValue(Attributes.FLYING_SPEED);
        cir.setReturnValue(new Vec3(vanilla.x, keys.vertical(vanilla.y, unit, jumping, scale), vanilla.z * scale));
    }
}
