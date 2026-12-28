package io.github.hiveko.conveniencetweaks.mixin.hitthrough;

import java.util.function.Predicate;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.hiveko.conveniencetweaks.HitThroughPlants;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.HitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/**
 * Hit through plants, 1.21.11 and 26.x: the player's own choice of what the crosshair is on ({@link HitThroughPlants}).
 * The second look goes as far as the player can hit a mob.
 */
@Mixin(LocalPlayer.class)
public abstract class HitThroughPlantsMixin {
    @Unique
    private static final String PICK =
            "pick(Lnet/minecraft/world/entity/Entity;DDF)Lnet/minecraft/world/phys/HitResult;";

    @ModifyExpressionValue(method = PICK, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/Entity;pick(DFZ)Lnet/minecraft/world/phys/HitResult;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private static HitResult convenienceTweaks$setBlockAside(HitResult found, Entity camera, double blockRange,
            double entityRange, float partialTick, @Share("setAside") LocalRef<HitResult> setAside) {
        HitResult solid = HitThroughPlants.solidBehind(found, camera, entityRange, partialTick);
        if (solid == null) return found;
        setAside.set(found);
        return solid;
    }

    /** The last return of the method is the one without a mob. */
    @ModifyReturnValue(method = PICK, at = @At("TAIL"))
    // Called by Mixin. skipcq: JAVA-W0324
    private static HitResult convenienceTweaks$blockAfterAll(HitResult target, Entity camera, double blockRange,
            double entityRange, float partialTick, @Share("setAside") LocalRef<HitResult> setAside) {
        return HitThroughPlants.blockAfterAll(target, setAside.get(), camera, blockRange, partialTick);
    }

    @ModifyArg(method = PICK, at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/projectile/ProjectileUtil;getEntityHitResult(Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/AABB;Ljava/util/function/Predicate;D)Lnet/minecraft/world/phys/EntityHitResult;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private static Predicate<Entity> convenienceTweaks$alive(Predicate<Entity> targets) {
        return HitThroughPlants.alive(targets);
    }

    /** Items with an attack range of their own, such as spears, look for their target here. */
    @ModifyArg(method = "raycastHitResult", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/item/component/AttackRange;getClosesetHit(Lnet/minecraft/world/entity/Entity;FLjava/util/function/Predicate;)Lnet/minecraft/world/phys/HitResult;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private static Predicate<Entity> convenienceTweaks$aliveForSpear(Predicate<Entity> targets) {
        return HitThroughPlants.alive(targets);
    }
}
