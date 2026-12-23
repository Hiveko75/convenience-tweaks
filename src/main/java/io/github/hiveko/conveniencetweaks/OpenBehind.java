package io.github.hiveko.conveniencetweaks;

import java.util.Set;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * {@code open_behind_signs}: a right click with an empty hand on a wall sign, a banner or an item frame opens the
 * chest, barrel, furnace or other block with a screen of its own that it hangs on. The same behaviour as the Reach
 * Behind mod by Fuzs with the settings of the Vanilla Finest packs, written here on its own.
 * <p>
 * The click on the sign becomes a click on the block behind it. That is done
 * <ul>
 *   <li>on the player's own side ({@code mixin.openbehind}, Minecraft): the server gets an ordinary click on the
 *       block, so it works on servers without this mod too;</li>
 *   <li>in the server inside the player's own game (ServerPlayerGameMode, Player), for guests in a world opened to
 *       others who don't have this tweak. A click that already points at the block behind is left alone there.</li>
 * </ul>
 * Sneaking, an item in the hand, or nothing to open behind it: the click stays on the sign, banner or frame.
 * <p>
 * Left out while Reach Behind is installed ({@link Overlaps#OPEN_BEHIND}).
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
        if (!state.is(BlockTags.WALL_SIGNS) && !state.is(BlockTags.BANNERS)) return null;
        BlockPos behind = pos.relative(facing(state, hit.getDirection()).getOpposite());
        return opens(player, hand, behind) ? hit.withPosition(behind) : null;
    }

    /** The click on the block behind the clicked item frame, or null when the click stays as it is. */
    public static BlockHitResult entity(Player player, InteractionHand hand, Entity entity) {
        if (!Tweaks.openBehindSigns() || !isFrame(entity)) return null;
        BlockPos pos = entity.blockPosition();
        Direction facing = entity.getDirection();
        BlockPos behind = pos.relative(facing.getOpposite());
        return opens(player, hand, behind) ? new BlockHitResult(Vec3.atCenterOf(pos), facing, behind, false) : null;
    }

    /**
     * Whether this hand may click through, on the player's own side. In your own world only the main hand does. On
     * another server the free off hand does too, after the item in the main hand found nothing to do.
     */
    public static boolean handCounts(InteractionHand hand, boolean ownWorld) {
        return hand == InteractionHand.MAIN_HAND || !ownWorld;
    }

    /** Whether the server in the player's own game is to look behind for this click: a player's main hand. */
    public static boolean onServer(Player player, InteractionHand hand) {
        return player instanceof ServerPlayer && hand == InteractionHand.MAIN_HAND;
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

    /** Not sneaking, nothing in that hand, and a block with a screen of its own that can be opened now. */
    private static boolean opens(Player player, InteractionHand hand, BlockPos pos) {
        if (player.isSecondaryUseActive() || !player.getItemInHand(hand).isEmpty()) return false;
        Level level = player.level();
        return level.getBlockState(pos).getMenuProvider(level, pos) != null;
    }
}
