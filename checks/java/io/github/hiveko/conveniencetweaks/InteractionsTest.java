package io.github.hiveko.conveniencetweaks;

import java.lang.invoke.MethodHandles;
import java.lang.invoke.MethodType;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InteractionsTest extends ClientFixture {
    @Test
    void plantsOnlyYieldToFartherSolidHits() {
        Level world = mock(Level.class);
        when(player.level()).thenReturn(world);
        when(player.getEyePosition(1F)).thenReturn(Vec3.ZERO);
        when(player.getViewVector(1F)).thenReturn(new Vec3(1,0,0));
        BlockPos pos = BlockPos.ZERO.east();
        var plant = new BlockHitResult(Vec3.atCenterOf(pos),Direction.WEST,pos,false);
        var beyond = new BlockHitResult(Vec3.atCenterOf(pos.east()),Direction.WEST,pos.east(),false);
        assertNull(HitThroughPlants.solidBehind(plant,player,1,1));
        when(world.getBlockState(pos)).thenReturn(Blocks.STONE.defaultBlockState(),Blocks.AIR.defaultBlockState());
        assertNull(HitThroughPlants.solidBehind(plant,player,4,1));
        when(world.clip(any(ClipContext.class))).thenReturn(plant,beyond);
        assertNull(HitThroughPlants.solidBehind(plant,player,4,1));
        assertSame(beyond,HitThroughPlants.solidBehind(plant,player,4,1));
        Tweaks.set(Tweaks.HIT_THROUGH_PLANTS,false);
        assertNull(HitThroughPlants.solidBehind(plant,player,4,1));
    }

    @Test
    void frameAndBannerRequireAnAccessibleMenu() {
        Level world = mock(Level.class);
        when(player.level()).thenReturn(world);
        var hand = InteractionHand.MAIN_HAND;
        Entity frame = mock(Entity.class);
        doReturn(EntityTypes.ITEM_FRAME).when(frame).getType();
        when(frame.blockPosition()).thenReturn(BlockPos.ZERO);
        when(frame.getDirection()).thenReturn(Direction.WEST);
        BlockPos pos = BlockPos.ZERO.east();
        BlockState chest = mock(BlockState.class);
        when(world.getBlockState(pos)).thenReturn(chest);
        when(world.mayInteract(player,pos)).thenReturn(false,true);
        assertNull(OpenBehind.entity(player,hand,frame));
        assertNull(OpenBehind.entity(player,hand,frame));
        doReturn(mock(net.minecraft.world.MenuProvider.class)).when(chest).getMenuProvider(world,pos);
        assertEquals(pos,OpenBehind.entity(player,hand,frame).getBlockPos());
        assertNull(OpenBehind.block(player,hand,null));
        BlockState banner = mock(BlockState.class);
        when(banner.is(net.minecraft.tags.BlockTags.BANNERS)).thenReturn(true);
        when(world.getBlockState(BlockPos.ZERO)).thenReturn(banner);
        var hit = new BlockHitResult(Vec3.ZERO,Direction.WEST,BlockPos.ZERO,false);
        assertEquals(pos,OpenBehind.block(player,hand,hit).getBlockPos());
        when(player.isSecondaryUseActive()).thenReturn(true);
        assertNull(OpenBehind.block(player,hand,hit));
    }

    @Test
    void builderSlotOnlyOpensAtTheRightEdgeAndDelegatesFlightScroll() throws Exception {
        Class<?> type = HotbarScroll.class;
        AtomicBoolean tool = new AtomicBoolean();
        AtomicBoolean flight = new AtomicBoolean();
        var read = MethodHandles.lookup().findVirtual(AtomicBoolean.class,"get",MethodType.methodType(boolean.class));
        Object previous = get(type,"looked");
        Object active = get(type,"toolSlotActive");
        Object speed = get(type,"flightSpeed");
        try {
            set(type,"looked",true);
            set(type,"toolSlotActive",read.bindTo(tool));
            set(type,"flightSpeed",read.bindTo(flight));
            assertEquals(0,HotbarScroll.next(0,1,9,() -> 8));
            assertEquals(8,HotbarScroll.next(8,-1,9,() -> 0));
            assertEquals(5,HotbarScroll.next(4,-1,9,() -> -1));
            assertEquals(2,HotbarScroll.next(4,1,9,() -> 2));
            assertEquals(9,HotbarScroll.next(8,-1,9,() -> {tool.set(true); return 9;}));
            assertEquals(8,HotbarScroll.next(9,1,9,() -> 8));
            flight.set(true);
            assertEquals(9,HotbarScroll.next(9,-1,9,() -> 9));
        } finally {
            set(type,"looked",previous);
            set(type,"toolSlotActive",active);
            set(type,"flightSpeed",speed);
        }
    }
}
