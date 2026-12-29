package io.github.hiveko.conveniencetweaks;

import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.SignApplicator;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * {@code open_behind_signs}: a right click on a wall sign, a banner or an item frame opens the chest, barrel, furnace
 * or other block with a screen of its own that it hangs on, whatever is in the hand. The idea is the Reach Behind
 * mod's by Fuzs, written here on its own; there the Vanilla Finest packs needed an empty hand.
 * <p>
 * The click on the sign becomes a click on the block behind it. That is done
 * <ul>
 *   <li>on the player's own side ({@code mixin.openbehind}, Minecraft): the server gets an ordinary click on the
 *       block, so it works on servers without this mod too;</li>
 *   <li>in the server inside the player's own game (ServerPlayerGameMode, Player), for guests in a world opened to
 *       others who don't have this tweak. A click that already points at the block behind is left alone there.</li>
 * </ul>
 * While sneaking, or with nothing to open behind it, the click stays on the sign, banner or frame. Dye, ink, glow ink
 * and honeycomb stay on a sign without sneaking too: while sneaking, the game doesn't use an item on a sign.
 * <p>
 * Left out with competing click handlers ({@link Overlaps#OPEN_BEHIND}).
 */
public final class OpenBehind {
    /** Compared by id: the class these types are kept in differs between Minecraft versions. */
    private static final Set<String> FRAMES = Set.of("minecraft:item_frame", "minecraft:glow_item_frame");

    private OpenBehind() {}

    /** The click on the block behind the clicked sign or banner, or null when the click stays as it is. */
    public static BlockHitResult block(Player player, InteractionHand hand, BlockHitResult hit) {
        if (!Tweaks.openBehindSigns() || hit == null) return null;
        BlockPos pos = hit.getBlockPos();
        BlockState state = player.level().getBlockState(pos);
        boolean sign = state.is(BlockTags.WALL_SIGNS);
        if (!sign && !state.is(BlockTags.BANNERS)) return null;
        if (sign && player.getItemInHand(hand).getItem() instanceof SignApplicator) return null;
        Direction face = facing(state, hit.getDirection());
        BlockPos behind = pos.relative(face.getOpposite());
        if (!opens(player, hand, behind)) return null;
        return redirect(hit, face, behind);
    }

    /** A standing banner can put the hit more than one block from the target centre, outside server limits. */
    private static BlockHitResult redirect(BlockHitResult hit, Direction face, BlockPos behind) {
        Vec3 center = Vec3.atCenterOf(behind);
        Vec3 point = hit.getLocation();
        Direction.Axis axis = face.getAxis();
        if (Math.abs(point.get(axis) - center.get(axis)) <= 1.0) return hit.withPosition(behind);
        // Project onto the exposed face, keeping the other two coordinates of the click.
        Vec3 onFace = point.with(axis, center.relative(face, 0.5).get(axis));
        return new BlockHitResult(onFace, face, behind, hit.isInside());
    }

    /** The click on the block behind the clicked item frame, or null when the click stays as it is. */
    public static BlockHitResult entity(Player player, InteractionHand hand, Entity entity) {
        if (!Tweaks.openBehindSigns() || !isFrame(entity)) return null;
        BlockPos pos = entity.blockPosition();
        Direction facing = entity.getDirection();
        BlockPos behind = pos.relative(facing.getOpposite());
        return opens(player, hand, behind) ? new BlockHitResult(Vec3.atCenterOf(pos), facing, behind, false) : null;
    }

    private static boolean isFrame(Entity entity) {
        return FRAMES.contains(BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).toString());
    }

    /** Where the sign or banner faces; one that stands on a block has no such property, there the clicked side counts. */
    private static Direction facing(BlockState state, Direction clicked) {
        for (Property<?> property : state.getProperties()) {
            if (property.getValueClass() == Direction.class) return (Direction) state.getValue(property);
        }
        return clicked;
    }

    /** The main hand's click (the game tries that hand first), not sneaking, on a block with a screen that can open now. */
    private static boolean opens(Player player, InteractionHand hand, BlockPos pos) {
        if (hand != InteractionHand.MAIN_HAND || player.isSecondaryUseActive()) return false;
        Level level = player.level();
        // On the integrated server the original click was checked before we changed its target.
        return level.mayInteract(player, pos) && level.getBlockState(pos).getMenuProvider(level, pos) != null;
    }
}
