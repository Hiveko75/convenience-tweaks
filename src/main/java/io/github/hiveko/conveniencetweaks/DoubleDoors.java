package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;

/**
 * Double doors ({@code double_doors}): when the player opens or closes one door of a pair by hand, the client sends a
 * second, ordinary click for the other door, as if the player had clicked it too. The server only sees two normal
 * clicks, so this works in singleplayer and on servers without the mod, and never reacts to redstone: only the
 * player's own clicks on a door start it ({@code mixin.doors.DoubleDoorsMixin} on
 * {@code MultiPlayerGameMode.useItemOn}).
 * <p>
 * The other door is found by where the two panels stand, not by the direction the doors were placed in. A door block
 * has its panel on one of two sides of its block, one while the game calls it closed and the other while it calls it
 * open. Two doors beside each other are a pair when their panels are in one line now and swing apart to the two outer
 * sides, or the other way round. For doors placed as usual that means the same facing and hinges on the outer sides.
 * <p>
 * Builders also place doors from the side: such a pair looks closed while the game calls it open, and its two doors
 * face each other. Two doors one behind the other in a passage can have the very same states, so a pair like that only
 * counts when neither door has a full block right behind the line of the two panels: a doorway goes on there, while in
 * a passage that is its wall.
 * <p>
 * It has to be the same door block (copper doors count as the same whatever their oxidation or wax), with the same
 * half, looking the way the clicked door did before the click. The clicked door has to have changed: the game's own
 * rules decide that (iron doors do not open by hand, sneaking with an item in hand uses the item), so this follows them
 * without repeating them. The second click is sent only when the server will accept it from where the player stands
 * ({@link GameCompat#canReach}), or when the clicked door was out of reach too and still moved: then another mod reaches
 * that far (Axiom's Infinite Reach) and takes the second click as well.
 */
public final class DoubleDoors {
    /** True while the partner's click is being sent, so that click does not look for a partner of its own. */
    private static boolean partnerClick = false;

    private DoubleDoors() {}

    /** The clicked block before the click, when it is a door and the tweak is on; otherwise null. */
    public static BlockState before(LocalPlayer player, BlockHitResult hit) {
        if (partnerClick || player == null || hit == null || !Tweaks.doubleDoors()) return null;
        BlockState state = player.level().getBlockState(hit.getBlockPos());
        return state.getBlock() instanceof DoorBlock ? state : null;
    }

    /** After the click: clicks the partner door when the clicked door opened or closed. */
    public static void after(MultiPlayerGameMode gameMode, LocalPlayer player, InteractionHand hand, BlockHitResult hit,
            BlockState before) {
        if (before == null || partnerClick) return;
        Level level = player.level();
        BlockPos pos = hit.getBlockPos();
        BlockState now = level.getBlockState(pos);
        if (now.getBlock() != before.getBlock()
                || now.getValue(DoorBlock.OPEN).equals(before.getValue(DoorBlock.OPEN))) {
            return;
        }
        BlockPos partner = partner(level, pos, before);
        if (partner == null || !GameCompat.canReach(player, partner) && GameCompat.canReach(player, pos)) return;
        partnerClick = true;
        try {
            BlockHitResult partnerHit = new BlockHitResult(Vec3.atCenterOf(partner), hit.getDirection(), partner, false);
            gameMode.useItemOn(player, hand, partnerHit);
        } finally {
            partnerClick = false;
        }
    }

    /** Where the other door of the pair stands, or null when the clicked door has none. */
    static BlockPos partner(BlockGetter level, BlockPos pos, BlockState clicked) {
        BlockPos usual = partner(level, pos, clicked, openSide(clicked), closedSide(clicked));
        return usual != null ? usual : partner(level, pos, clicked, closedSide(clicked), openSide(clicked));
    }

    /**
     * The other door, when the clicked door's panel swings between {@code outer}, the side away from the other door, and
     * {@code line}, the side on which both panels stand in one line; null when there is none.
     */
    private static BlockPos partner(BlockGetter level, BlockPos pos, BlockState clicked, Direction outer, Direction line) {
        BlockPos partner = pos.relative(outer.getOpposite());
        BlockState other = level.getBlockState(partner);
        if (!(other.getBlock() instanceof DoorBlock otherDoor) || !matching((DoorBlock) clicked.getBlock(), otherDoor)
                || other.getValue(DoorBlock.HALF) != clicked.getValue(DoorBlock.HALF)) {
            return null;
        }
        boolean closedInLine = closedSide(other) == line;
        if ((closedInLine ? openSide(other) : closedSide(other)) != outer.getOpposite()
                || !closedInLine && openSide(other) != line
                || (side(clicked) == line) != (side(other) == line)) {
            return null;
        }
        if (closedSide(clicked) == line && closedInLine) return partner;
        return fullBlock(level, pos.relative(line)) || fullBlock(level, partner.relative(line)) ? null : partner;
    }

    /** The side of its block a door's panel is on now. */
    private static Direction side(BlockState door) {
        return door.getValue(DoorBlock.OPEN) ? openSide(door) : closedSide(door);
    }

    private static Direction closedSide(BlockState door) {
        return door.getValue(DoorBlock.FACING).getOpposite();
    }

    private static Direction openSide(BlockState door) {
        Direction facing = door.getValue(DoorBlock.FACING);
        return door.getValue(DoorBlock.HINGE) == DoorHingeSide.LEFT ? facing.getCounterClockWise() : facing.getClockWise();
    }

    private static boolean fullBlock(BlockGetter level, BlockPos pos) {
        return level.getBlockState(pos).isCollisionShapeFullBlock(level, pos);
    }

    /** The same door block, or two copper doors (any oxidation, waxed or not). */
    private static boolean matching(DoorBlock clicked, DoorBlock other) {
        return clicked == other || (clicked.type() == BlockSetType.COPPER && other.type() == BlockSetType.COPPER);
    }
}
