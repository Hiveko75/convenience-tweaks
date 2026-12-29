package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.DoorHingeSide;
import net.minecraft.world.level.block.state.properties.DoubleBlockHalf;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DoorTest extends ClientFixture {
    @Test
    void partnerMustMatchMaterialHalfAndState() {
        Level level = mock(Level.class);
        BlockPos pos = BlockPos.ZERO;
        BlockState left = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH)
                .setValue(DoorBlock.HINGE,DoorHingeSide.LEFT).setValue(DoorBlock.HALF,DoubleBlockHalf.LOWER);
        BlockState right = left.setValue(DoorBlock.HINGE,DoorHingeSide.RIGHT);
        when(level.getBlockState(any())).thenReturn(Blocks.AIR.defaultBlockState());
        when(level.getBlockState(pos.east())).thenReturn(Blocks.BIRCH_DOOR.defaultBlockState(),
                right.setValue(DoorBlock.HALF,DoubleBlockHalf.UPPER), left, right.setValue(DoorBlock.OPEN,true),right);
        for (int i = 0; i < 4; i++) assertNull(DoubleDoors.partner(level,pos,left));
        assertEquals(pos.east(), DoubleDoors.partner(level,pos,left));
        when(level.getBlockState(pos)).thenReturn(left);
        assertEquals(pos, DoubleDoors.partner(level,pos.east(),right));
    }

    @Test
    void onlyChangedDoorForwardsOneReachableNonRecursiveClick() {
        Level level = mock(Level.class);
        when(player.level()).thenReturn(level);
        BlockPos pos = BlockPos.ZERO;
        BlockHitResult hit = new BlockHitResult(Vec3.atCenterOf(pos),Direction.UP,pos,false);
        BlockState door = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING,Direction.NORTH)
                .setValue(DoorBlock.HINGE,DoorHingeSide.LEFT);
        when(level.getBlockState(pos)).thenReturn(Blocks.STONE.defaultBlockState(),door,door,door.cycle(DoorBlock.OPEN));
        when(level.getBlockState(pos.east())).thenReturn(door.setValue(DoorBlock.HINGE,DoorHingeSide.RIGHT));
        MultiPlayerGameMode mode = mock(MultiPlayerGameMode.class);
        assertNull(DoubleDoors.before(null,hit));
        assertNull(DoubleDoors.before(player,null));
        assertNull(DoubleDoors.before(player,hit));
        assertSame(door, DoubleDoors.before(player,hit));
        InteractionHand hand = InteractionHand.MAIN_HAND;
        DoubleDoors.after(mode,player,hand,hit,null);
        DoubleDoors.after(mode,player,hand,hit,door);
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.canReach(player,pos)).thenReturn(true);
            DoubleDoors.after(mode,player,hand,hit,door);
            verifyNoInteractions(mode);
            compat.when(() -> GameCompat.canReach(player,pos.east())).thenReturn(true);
            doAnswer(i -> {
                BlockHitResult forwarded = i.getArgument(2);
                assertEquals(pos.east(),forwarded.getBlockPos());
                assertNull(DoubleDoors.before(player,hit));
                return null;
            }).when(mode).useItemOn(eq(player),eq(hand),any());
            DoubleDoors.after(mode,player,hand,hit,door);
            verify(mode).useItemOn(eq(player),eq(hand),any());
            assertNotNull(DoubleDoors.before(player,hit));
        }
    }

    @Test
    void perpendicularDoorsRespectWallsAndCopperWeathering() {
        Level world = mock(Level.class);
        BlockPos pos = BlockPos.ZERO;
        BlockState open = Blocks.OAK_DOOR.defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT).setValue(DoorBlock.OPEN, true);
        BlockState other = open.setValue(DoorBlock.FACING, Direction.EAST).setValue(DoorBlock.OPEN, false);
        when(world.getBlockState(any())).thenReturn(Blocks.AIR.defaultBlockState());
        when(world.getBlockState(pos.north())).thenReturn(other);
        assertEquals(pos.north(), DoubleDoors.partner(world, pos, open));
        when(world.getBlockState(pos.north().west())).thenReturn(Blocks.STONE.defaultBlockState());
        assertNull(DoubleDoors.partner(world, pos, open));
        when(world.getBlockState(pos.west())).thenReturn(Blocks.STONE.defaultBlockState());
        assertNull(DoubleDoors.partner(world, pos, open));
        var copper = Blocks.COPPER_DOOR.asList().getFirst().defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HINGE, DoorHingeSide.LEFT);
        var aged = Blocks.COPPER_DOOR.asList().get(2).defaultBlockState().setValue(DoorBlock.FACING, Direction.NORTH)
                .setValue(DoorBlock.HINGE, DoorHingeSide.RIGHT);
        when(world.getBlockState(pos.east())).thenReturn(aged);
        assertEquals(pos.east(), DoubleDoors.partner(world, pos, copper));
    }

}
