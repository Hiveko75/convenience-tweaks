package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.monster.Ghast;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Only suppress new random destinations. No saved data, AI flags or per-tick world scans. */
@Mixin(Ghast.RandomFloatAroundGoal.class)
public abstract class GhastRoamingMixin {
    @Shadow @Final private Mob ghast;

    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$park(CallbackInfoReturnable<Boolean> cir) {
        if (ghast instanceof HappyGhast mount && !mount.level().isClientSide()
                && mount.isWearingBodyArmor() && !mount.isVehicle() && !mount.isLeashed()
                && !mount.isInWater() && !mount.isInLava() && !mount.isInWall() && !mount.isFreezing()
                && Tweaks.happyGhastPreventRoaming()) {
            cir.setReturnValue(false);
        }
    }
}
