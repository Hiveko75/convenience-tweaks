package io.github.hiveko.conveniencetweaks;

import java.util.function.Predicate;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * {@code hit_through_plants}: a block you can walk through, such as tall grass, no longer stops a hit on the mob
 * behind it. The same behaviour as the Cut Through mod by Fuzs, written here on its own.
 * <p>
 * Where the game works out what the crosshair is on ({@code mixin.hitthrough}), the block it found is set aside when
 * a second look, at solid blocks only, reaches farther ({@link #solidBehind}). The game then looks for a mob up to
 * there. When it finds none, the block it had found first is the target after all ({@link #blockAfterAll}), so
 * breaking and using plants works as always. A mob that has just died is no target ({@link #alive}). Only the target
 * on the player's own side is chosen differently, so it works on servers too.
 * <p>
 * Left out with competing targeting rules ({@link Overlaps#HIT_THROUGH}).
 */
public final class HitThroughPlants {
    private HitThroughPlants() {}

    /**
     * What solid blocks alone would stop the view at, when that is farther away than what the game found; else null.
     *
     * @param found what the game found, with every block counted
     * @param range how far to look
     */
    public static HitResult solidBehind(HitResult found, Entity camera, double range, float partialTick) {
        if (!Tweaks.hitThroughPlants()) return null;
        Vec3 eye = camera.getEyePosition(partialTick);
        if (nothingFarther(found, camera.level(), eye, range)) return null;
        Vec3 view = camera.getViewVector(partialTick);
        Vec3 end = eye.add(view.x * range, view.y * range, view.z * range);
        HitResult solid = camera.level().clip(
                new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera));
        return solid.getLocation().distanceToSqr(eye) > found.getLocation().distanceToSqr(eye) ? solid : null;
    }

    /**
     * Whether the second look can be left out, because it would not get past what the game found: nothing within the
     * range, or a block that is a full cube to walk against, such as stone. This runs every frame.
     */
    private static boolean nothingFarther(HitResult found, Level level, Vec3 eye, double range) {
        if (found.getLocation().distanceToSqr(eye) >= range * range) return true;
        if (found.getType() != HitResult.Type.BLOCK || !(found instanceof BlockHitResult hit)) return false;
        BlockPos pos = hit.getBlockPos();
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    /**
     * The target in the end: the block set aside before, when no mob was found behind it.
     *
     * @param target   what the game chose, without that block
     * @param setAside the block set aside by {@link #solidBehind}, or null when there was none
     */
    public static HitResult blockAfterAll(HitResult target, HitResult setAside, Entity camera, double blockRange,
            float partialTick) {
        if (setAside == null || target.getType() == HitResult.Type.ENTITY) return target;
        Vec3 eye = camera.getEyePosition(partialTick);
        // The entity ray may extend beyond the game's strict block reach limit.
        double distanceSqr = setAside.getLocation().distanceToSqr(eye);
        return distanceSqr < blockRange * blockRange && distanceSqr < target.getLocation().distanceToSqr(eye)
                ? setAside : target;
    }

    /** The game's choice of possible targets, without mobs that have died and only play their death animation. */
    public static Predicate<Entity> alive(Predicate<Entity> targets) {
        return Tweaks.hitThroughPlants() ? targets.and(Entity::isAlive) : targets;
    }
}
