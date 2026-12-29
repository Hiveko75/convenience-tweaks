package io.github.hiveko.conveniencetweaks.mixin.hitthrough;

import java.util.function.Predicate;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.hiveko.conveniencetweaks.HitThroughPlants;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Hit through plants, 1.21.1: the choice of what the crosshair is on ({@link HitThroughPlants}), which is made in the
 * renderer there. The second look goes as far as the longer of the two reaches, as in Cut Through for this version.
 */
@Mixin(GameRenderer.class)
public abstract class HitThroughPlantsMixin {
    @Unique
    private static final String PICK =
            "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;";

    @ModifyExpressionValue(method = PICK, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"))
    private HitResult convenienceTweaks$setBlockAside(HitResult found, Entity camera, double blockRange,
            double entityRange, float partialTick, @Share("setAside") LocalRef<HitResult> setAside) {
        HitResult solid = HitThroughPlants.solidBehind(found, camera, Math.max(blockRange, entityRange), partialTick);
        if (solid == null) return found;
        setAside.set(found);
        return solid;
    }

    /** A mob beyond entity reach also returns a miss, before the final block return. */
    @ModifyReturnValue(method = PICK, at = @At("RETURN"))
    private HitResult convenienceTweaks$blockAfterAll(HitResult target, Entity camera, double blockRange,
            double entityRange, float partialTick, @Share("setAside") LocalRef<HitResult> setAside) {
        return HitThroughPlants.blockAfterAll(target, setAside.get(), camera, blockRange, partialTick);
    }

    @ModifyArg(method = PICK, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"))
    private Predicate<Entity> convenienceTweaks$alive(Predicate<Entity> targets) {
        return HitThroughPlants.alive(targets);
    }
}
