package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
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
 * The other door is the one on the side away from the hinge (the game puts it there when it places a door next to
 * another: a door with its hinge on the left has its partner clockwise of its facing, one with its hinge on the
 * right counter-clockwise). It has to be the same door block (copper doors count as the same whatever their
 * oxidation or wax), with the same facing and half, the hinge on the other side, and the state the clicked door had
 * before the click. The clicked door has to have changed: the game's own rules decide that (iron doors do not open by
 * hand, sneaking with an item in hand uses the item), so this follows them without repeating them. The second click
 * is sent only when the server will accept it from where the player stands ({@link GameCompat#canReach}).
 */
public final class DoubleDoors {
    /** True while the partner's click is being sent, so that click does not look for a partner of its own. */
    private static boolean partnerClick;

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
        Direction facing = before.getValue(DoorBlock.FACING);
        DoorHingeSide hinge = before.getValue(DoorBlock.HINGE);
        Direction side = hinge == DoorHingeSide.LEFT ? facing.getClockWise() : facing.getCounterClockWise();
        BlockPos partner = pos.relative(side);
        BlockState other = level.getBlockState(partner);
        if (!(other.getBlock() instanceof DoorBlock otherDoor) || !matching((DoorBlock) before.getBlock(), otherDoor)
                || other.getValue(DoorBlock.FACING) != facing
                || other.getValue(DoorBlock.HALF) != before.getValue(DoorBlock.HALF)
                || other.getValue(DoorBlock.HINGE) == hinge
                || !other.getValue(DoorBlock.OPEN).equals(before.getValue(DoorBlock.OPEN))
                || !GameCompat.canReach(player, partner)) {
            return;
        }
        partnerClick = true;
        try {
            BlockHitResult partnerHit = new BlockHitResult(Vec3.atCenterOf(partner), hit.getDirection(), partner, false);
            gameMode.useItemOn(player, hand, partnerHit);
        } finally {
            partnerClick = false;
        }
    }

    /** The same door block, or two copper doors (any oxidation, waxed or not). */
    private static boolean matching(DoorBlock clicked, DoorBlock other) {
        return clicked == other || (clicked.type() == BlockSetType.COPPER && other.type() == BlockSetType.COPPER);
    }
}
