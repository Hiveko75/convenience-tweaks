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
            tool.set(false);
            assertEquals(2, HotbarScroll.next(0, 1, 9, () -> 2));
        } finally {
            set(type,"looked",previous);
            set(type,"toolSlotActive",active);
            set(type,"flightSpeed",speed);
        }
    }

    @Test
    void signFacingAndAccessArePreservedForLocalAndGuestClicks() throws Exception {
        var world = mock(Level.class);
        var guest = mock(net.minecraft.server.level.ServerPlayer.class);
        var serverWorld = mock(net.minecraft.server.level.ServerLevel.class);
        when(guest.level()).thenReturn(serverWorld);
        when(player.level()).thenReturn(world);
        var hand = InteractionHand.MAIN_HAND;
        var hit = new BlockHitResult(Vec3.ZERO, Direction.UP, BlockPos.ZERO, false);
        var sign = mock(BlockState.class);
        when(sign.is(net.minecraft.tags.BlockTags.WALL_SIGNS)).thenReturn(true);
        var facing = net.minecraft.world.level.block.state.properties.BlockStateProperties.HORIZONTAL_FACING;
        doReturn(java.util.List.of(facing)).when(sign).getProperties();
        when(sign.getValue(facing)).thenReturn(Direction.WEST);
        var held = stack(1);
        when(player.getItemInHand(hand)).thenReturn(held);
        when(guest.getItemInHand(hand)).thenReturn(held);
        var chest = mock(BlockState.class);
        var behind = BlockPos.ZERO.east();
        var provider = mock(net.minecraft.world.MenuProvider.class);
        for (Level level : java.util.List.of(world, serverWorld)) {
            when(level.getBlockState(BlockPos.ZERO)).thenReturn(sign);
            when(level.getBlockState(behind)).thenReturn(chest);
            when(chest.getMenuProvider(level, behind)).thenReturn(provider);
            when(level.mayInteract(any(), eq(behind))).thenReturn(true);
        }
        var remote = io.github.hiveko.conveniencetweaks.mixin.openbehind.OpenBehindGuestBlockMixin.class;
        var handler = mock(remote, CALLS_REAL_METHODS);
        var local = io.github.hiveko.conveniencetweaks.mixin.openbehind.OpenBehindBlockMixin.class;
        var client = mock(local, CALLS_REAL_METHODS);
        var clicks = new java.util.ArrayList<BlockPos>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.world.InteractionResult> click =
                args -> {
                    clicks.add(((BlockHitResult) args[3]).getBlockPos());
                    return net.minecraft.world.InteractionResult.SUCCESS;
                };
        String hook = "convenienceTweaks$blockBehind";
        for (boolean enabled : new boolean[]{true, false}) {
            Tweaks.set(Tweaks.OPEN_BEHIND_SIGNS, enabled);
            var expected = enabled ? behind : BlockPos.ZERO;
            invoke(local, client, hook, null, player, hand, hit, click);
            var result = (BlockHitResult) invoke(remote, handler, hook, hit, guest, serverWorld, held, hand);
            assertEquals(expected, result.getBlockPos());
            assertEquals(expected, clicks.getLast());
        }
    }

    @Test
    void failedAxiomChecksDoNotReplayOrDisableScrolling() throws Exception {
        Class<?> type = HotbarScroll.class;
        Object looked = get(type, "looked");
        Object active = get(type, "toolSlotActive");
        try {
            set(type, "looked", true);
            var broken = MethodHandles.throwException(boolean.class, Throwable.class);
            set(type, "toolSlotActive", broken.bindTo(new IllegalStateException("builder not ready")));
            assertEquals(5, HotbarScroll.next(4, -1, 9, () -> fail("unexpected scroll")));

            set(type, "toolSlotActive", broken.bindTo(new AssertionError("invalid tool state")));
            assertEquals(0, HotbarScroll.next(0, 1, 9, () -> fail("unexpected scroll")));
            var fatal = new InternalError("simulated JVM failure");
            set(type, "toolSlotActive", broken.bindTo(fatal));
            assertSame(fatal, assertThrows(InternalError.class, () -> HotbarScroll.next(4, -1, 9, () -> 5)));

            AtomicBoolean scrolled = new AtomicBoolean();
            java.util.function.BooleanSupplier probe = () -> {
                if (scrolled.get()) throw new NoSuchMethodError("Axiom API changed");
                return false;
            };
            set(type, "toolSlotActive", MethodHandles.lookup().findVirtual(java.util.function.BooleanSupplier.class,
                    "getAsBoolean", MethodType.methodType(boolean.class)).bindTo(probe));
            assertEquals(8, HotbarScroll.next(8, -1, 9, () -> {
                assertFalse(scrolled.getAndSet(true));
                return 9;
            }));
            assertTrue(scrolled.get());
            scrolled.set(false);
            assertEquals(3, HotbarScroll.next(4, -1, 9, () -> 3));
            var failure = new AssertionError("game scroll");
            assertSame(failure, assertThrows(AssertionError.class,
                    () -> HotbarScroll.next(8, -1, 9, () -> { throw failure; })));
        } finally {
            set(type, "toolSlotActive", active);
            set(type, "looked", looked);
        }
    }

    @Test
    void builderToolConsumesOnlyRightwardScrollWhenActive() throws Exception {
        Class<?> type = HotbarScroll.class;
        String[] fields = {"looked", "toolSlotActive", "flightSpeed", "toolSlotSelected", "toolForIndex", "toolScroll"};
        var previous = new java.util.HashMap<String,Object>();
        for (String field : fields) previous.put(field, get(type,field));
        var events = new java.util.ArrayList<Integer>();
        try {
            set(type, "looked", true);
            set(type, "toolSlotActive", MethodHandles.constant(boolean.class, true));
            set(type, "flightSpeed", MethodHandles.constant(boolean.class, false));
            set(type, "toolSlotSelected", MethodHandles.constant(int.class, 1));
            set(type, "toolForIndex", MethodHandles.dropArguments(MethodHandles.constant(Object.class, events), 0, int.class));
            set(type, "toolScroll", MethodHandles.lookup().findVirtual(java.util.ArrayList.class,
                    "add", MethodType.methodType(boolean.class, Object.class)));
            assertEquals(9, HotbarScroll.next(9, -1, 9, () -> 0));
            assertEquals(java.util.List.of(-1), events);
            var broken = MethodHandles.throwException(boolean.class, IllegalArgumentException.class)
                    .bindTo(new IllegalArgumentException("tool unavailable"));
            set(type, "toolScroll", MethodHandles.dropArguments(broken, 0, Object.class, int.class));
            assertEquals(8, HotbarScroll.next(9, -1, 9, () -> fail("unexpected scroll")));
            set(type, "toolForIndex", MethodHandles.dropArguments(MethodHandles.constant(Object.class, null), 0, int.class));
            assertEquals(9, HotbarScroll.next(9, -1, 9, () -> 0));
            assertEquals(1, events.size());
        } finally {
            for (String field : fields) set(type, field, previous.get(field));
        }
    }

}
