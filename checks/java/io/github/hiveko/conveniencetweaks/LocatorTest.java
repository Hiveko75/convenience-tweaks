package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import net.minecraft.client.gui.components.LerpingBossEvent;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.junit.jupiter.api.*;
import org.mockito.ArgumentCaptor;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LocatorTest extends ClientFixture {
    private final ClientWaypointManager manager = mock(ClientWaypointManager.class);
    private final ClientPacketListener connection = mock(ClientPacketListener.class);
    private final Level world = mock(Level.class);
    private final NonNullList<ItemStack> contents = NonNullList.create();

    @BeforeEach
    void join() {
        when(mc.getConnection()).thenReturn(connection);
        when(connection.getWaypointManager()).thenReturn(manager);
        when(player.level()).thenReturn(world);
        when(world.dimension()).thenReturn(Level.OVERWORLD);
        Inventory inventory = mock(Inventory.class);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getNonEquipmentItems()).thenReturn(contents);
        when(player.getOffhandItem()).thenReturn(ItemStack.EMPTY);
    }

    @AfterEach
    void leave() {
        mc.player = null;
        LocatorMarkers.tick(mc);
    }

    @Test
    void compassesDeduplicateAndRespectDimensionAndColour() {
        GlobalPos target = GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO);
        ItemStack compass = stack(1);
        when(compass.get(DataComponents.LODESTONE_TRACKER)).thenReturn(new LodestoneTracker(Optional.of(target), true));
        when(compass.get(DataComponents.CUSTOM_NAME)).thenReturn(Component.literal("base #123abc"));
        ItemStack recovery = stack(1);
        when(recovery.is(Items.RECOVERY_COMPASS)).thenReturn(true);
        when(recovery.get(DataComponents.ITEM_NAME)).thenReturn(Component.literal("&aHome"));
        when(player.getLastDeathLocation()).thenReturn(Optional.of(target));
        contents.add(compass);
        contents.add(recovery);
        when(player.getOffhandItem()).thenReturn(compass);
        try (var compat = mockStatic(GameCompat.class)) {
            LocatorMarkers.tick(mc);
            LocatorMarkers.inventoryChanged();
            LocatorMarkers.tick(mc);
            var markers = ArgumentCaptor.forClass(TrackedWaypoint.class);
            verify(manager, times(2)).trackWaypoint(markers.capture());
            var colours = markers.getAllValues().stream().map(m -> m.icon().color.orElseThrow()).toList();
            assertTrue(colours.containsAll(List.of(0xff123abc, 0xff55ff55)));
            when(world.dimension()).thenReturn(Level.NETHER);
            LocatorMarkers.inventoryChanged();
            LocatorMarkers.tick(mc);
            verify(manager, times(2)).untrackWaypoint(any());
        }
    }

    @Test
    void nestedTargetsDisappearWhenTurnedOff() {
        ItemStack bundle = stack(1);
        ItemStack inside = stack(1);
        when(inside.is(Items.RECOVERY_COMPASS)).thenReturn(true);
        when(player.getLastDeathLocation()).thenReturn(Optional.of(GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO)));
        contents.add(bundle);
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.bundleItems(bundle)).thenReturn(List.of(inside));
            compat.when(() -> GameCompat.bundleItems(inside)).thenReturn(List.of());
            LocatorMarkers.tick(mc);
            verify(manager).trackWaypoint(any());
            Tweaks.cycle(Tweaks.LOCATOR_MARKERS);
            assertEquals("off", Tweaks.locatorMarkers());
            LocatorMarkers.tick(mc);
            verify(manager).untrackWaypoint(any());
        }
    }

    @Test
    void raiderIdentitySurvivesMovementUntilRemoval() {
        Raider raider = mock(Raider.class);
        when(raider.getUUID()).thenReturn(UUID.randomUUID());
        when(raider.isAlive()).thenReturn(true);
        when(raider.level()).thenReturn(world);
        when(raider.blockPosition()).thenReturn(BlockPos.ZERO, BlockPos.ZERO, BlockPos.ZERO.above());
        LerpingBossEvent raid = mock(LerpingBossEvent.class);
        when(raid.getName()).thenReturn(Component.translatable("event.minecraft.raid"));
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.bossEvents(mc)).thenReturn(List.of(raid));
            LocatorMarkers.entityTracked(player, true);
            LocatorMarkers.entityTracked(raider, true);
            for (int i = 0; i < 3; i++) LocatorMarkers.tick(mc);
            var markers = ArgumentCaptor.forClass(TrackedWaypoint.class);
            verify(manager, times(2)).trackWaypoint(markers.capture());
            TrackedWaypoint marker = markers.getValue();
            assertTrue(LocatorHeads.raider(marker));
            assertEquals(markers.getAllValues().getFirst().id(), marker.id());
            LocatorMarkers.entityTracked(raider, false);
            LocatorMarkers.tick(mc);
            assertFalse(LocatorHeads.raider(marker));
            verify(manager).untrackWaypoint(any());
            LocatorMarkers.entityTracked(raider, true);
            LocatorMarkers.tick(mc);
            when(raid.getName()).thenReturn(Component.literal("other"));
            LocatorMarkers.tick(mc);
            verify(manager, times(2)).untrackWaypoint(any());
        }
    }

    @Test
    void faceBoxesAndCompassAnglesRespectEdges() {
        UUID id = UUID.randomUUID();
        PlayerInfo info = mock(PlayerInfo.class);
        when(connection.getPlayerInfo(id)).thenReturn(info);
        TrackedWaypoint waypoint = TrackedWaypoint.empty(id);
        assertSame(info, LocatorHeads.player(waypoint));
        assertTrue(LocatorHeads.lettersShown());
        assertEquals(4, LocatorHeads.letterCount());
        assertEquals(0, LocatorHeads.letterOffset(0, -180));
        assertEquals(LocatorHeads.HIDDEN, LocatorHeads.letterOffset(2, 60));
        assertEquals(86, LocatorHeads.letterOffset(2, -60));
        assertArrayEquals(new int[]{0,0,9,9,1,1,7}, LocatorHeads.playerLayout(0,0,9,1));
        assertArrayEquals(new int[]{4,4,14,14,5,5,8}, LocatorHeads.playerLayout(0,0,5,2));
        assertArrayEquals(new int[]{0,0,8,8,3,5,5,9}, LocatorHeads.raiderLayout(0,0,9,1));
        WaypointStyle style = mock(WaypointStyle.class);
        var first = LocatorHeads.PILLAGER;
        var middle = first.withSuffix("_medium");
        var last = first.withSuffix("_far");
        when(style.spriteLocations()).thenReturn(List.of(first,middle,last));
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.waypointStyle(any())).thenReturn(style);
            assertEquals(9, LocatorHeads.box(waypoint, first));
            assertEquals(7, LocatorHeads.box(waypoint, middle));
            assertEquals(5, LocatorHeads.box(waypoint, last));
        }
    }

    @Test
    void raiderRenderingBalancesThePoseAndDrawsFaceAndNose() throws Exception {
        var graphics = mock(net.minecraft.client.gui.GuiGraphicsExtractor.class, RETURNS_DEEP_STUBS);
        var waypoint = TrackedWaypoint.empty(UUID.randomUUID());
        try (var heads = mockStatic(LocatorHeads.class)) {
            heads.when(() -> LocatorHeads.raider(waypoint)).thenReturn(true);
            heads.when(LocatorHeads::scale).thenReturn(2);
            heads.when(() -> LocatorHeads.box(waypoint,LocatorHeads.PILLAGER)).thenReturn(9);
            heads.when(() -> LocatorHeads.raiderLayout(2,3,9,2)).thenCallRealMethod();
            assertTrue(HudDrawing.drawHead(graphics,LocatorHeads.PILLAGER,2,3,9,9,0,waypoint));
            verify(graphics.pose()).pushMatrix();
            verify(graphics.pose()).popMatrix();
            assertEquals(2,mockingDetails(graphics).getInvocations().stream()
                    .filter(i -> i.getMethod().getName().equals("blit")).count());
        }
    }

    @Test
    void inventoryEventsOnlyRefreshLocalMarkers() throws Exception {
        var type = io.github.hiveko.conveniencetweaks.mixin.locatormarkers.InventoryChangedMixin.class;
        var observer = mock(type, CALLS_REAL_METHODS);
        var tracking = io.github.hiveko.conveniencetweaks.mixin.locatormarkers.EntityTrackingMixin.class;
        var listener = mock(tracking, CALLS_REAL_METHODS);
        var raider = mock(Raider.class);
        try (var markers = mockStatic(LocatorMarkers.class)) {
            var changes = new java.util.ArrayList<String>();
            markers.when(LocatorMarkers::inventoryChanged).thenAnswer(i -> changes.add("inventory"));
            markers.when(() -> LocatorMarkers.entityTracked(eq(raider), anyBoolean()))
                    .thenAnswer(i -> changes.add(i.getArgument(1, Boolean.class) ? "start" : "end"));
            invoke(type, observer, "convenienceTweaks$changed", (Object) null);
            invoke(type, observer, "convenienceTweaks$dropped", true, null);
            assertTrue(changes.isEmpty());
            field(type, "player").set(observer, player);
            invoke(tracking, listener, "convenienceTweaks$start", raider, null);
            invoke(type, observer, "convenienceTweaks$changed", (Object) null);
            invoke(type, observer, "convenienceTweaks$dropped", true, null);
            invoke(tracking, listener, "convenienceTweaks$end", raider, null);
            assertEquals(List.of("start", "inventory", "inventory", "end"), changes);
        }
    }

    @Test
    void lateOrDeadRaidersDoNotProduceStaleHeads() {
        Raider raider = mock(Raider.class);
        when(raider.level()).thenReturn(world);
        when(raider.isAlive()).thenReturn(false, true, false);
        when(raider.blockPosition()).thenReturn(BlockPos.ZERO);
        when(raider.getUUID()).thenReturn(UUID.randomUUID());
        LerpingBossEvent boss = mock(LerpingBossEvent.class);
        when(boss.getName()).thenReturn(Component.translatable("event.minecraft.raid"));
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.bossEvents(mc)).thenReturn(List.of(boss));
            LocatorMarkers.entityTracked(raider, true);
            LocatorMarkers.tick(mc);
            verifyNoInteractions(manager);
            LocatorMarkers.tick(mc);
            LocatorMarkers.tick(mc);
            verify(manager).trackWaypoint(any());
            verify(manager).untrackWaypoint(any());
        }
    }


    @Test
    void unknownIconsAndDisconnectedPlayersUseVanillaMarkers() {
        var named = mock(TrackedWaypoint.class);
        when(named.id()).thenReturn(com.mojang.datafixers.util.Either.right("server"));
        assertFalse(LocatorHeads.raider(named));
        assertNull(LocatorHeads.player(named));
        var regular = TrackedWaypoint.empty(UUID.randomUUID());
        try (var compat = mockStatic(GameCompat.class)) {
            assertEquals(9, LocatorHeads.box(regular, LocatorHeads.PILLAGER));
        }
        var window = mock(com.mojang.blaze3d.platform.Window.class);
        when(mc.getWindow()).thenReturn(window);
        when(window.getGuiScale()).thenReturn(0, 3);
        assertEquals(1, LocatorHeads.scale());
        assertEquals(3, LocatorHeads.scale());
        when(mc.getConnection()).thenReturn(null);
        GameCompat.locatorTick(mc);
        assertNull(LocatorHeads.player(regular));
        Tweaks.set(Tweaks.LOCATOR_ON_XP_BAR, false);
        assertFalse(LocatorHeads.lettersShown());
        assertNull(LocatorHeads.player(regular));
    }

    @Test
    void nestedCompassesStopAtTheDepthLimitAndRecolourWhenRenamed() {
        ItemStack compass = stack(1);
        var target = GlobalPos.of(Level.OVERWORLD, BlockPos.ZERO);
        when(compass.get(DataComponents.LODESTONE_TRACKER)).thenReturn(new LodestoneTracker(Optional.of(target), true));
        when(compass.get(DataComponents.CUSTOM_NAME)).thenReturn(Component.literal("home"));
        contents.add(compass);
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.bundleItems(compass)).thenReturn(List.of(compass));
            LocatorMarkers.tick(mc);
            verify(manager).trackWaypoint(any());
            when(compass.get(DataComponents.CUSTOM_NAME)).thenReturn(Component.literal("home #ff0011"));
            LocatorMarkers.inventoryChanged();
            LocatorMarkers.tick(mc);
            var markers = ArgumentCaptor.forClass(TrackedWaypoint.class);
            verify(manager, times(2)).trackWaypoint(markers.capture());
            assertEquals(Optional.of(0xffff0011), markers.getValue().icon().color);
            when(compass.get(DataComponents.LODESTONE_TRACKER)).thenReturn(new LodestoneTracker(Optional.empty(), false));
            LocatorMarkers.inventoryChanged();
            LocatorMarkers.tick(mc);
            verify(manager).untrackWaypoint(any());
            TweaksSettings.set(Tweaks.LOCATOR_MARKERS, "compasses");
            Tweaks.reload();
            LocatorMarkers.tick(mc);
            TweaksSettings.set(Tweaks.LOCATOR_MARKERS, "off");
            Tweaks.reload();
            LocatorMarkers.tick(mc);
            verifyNoMoreInteractions(manager);
        }
    }

    @Test
    void crossingWorldsRemovesRaidersFromOldLevels() {
        var raider = mock(Raider.class);
        var next = mock(Level.class);
        when(next.dimension()).thenReturn(Level.NETHER);
        when(raider.level()).thenReturn(world);
        when(raider.isAlive()).thenReturn(true);
        when(raider.blockPosition()).thenReturn(BlockPos.ZERO);
        when(raider.getUUID()).thenReturn(UUID.randomUUID());
        var other = mock(LerpingBossEvent.class);
        var raid = mock(LerpingBossEvent.class);
        when(other.getName()).thenReturn(Component.translatable("event.example.other"));
        when(raid.getName()).thenReturn(Component.translatable("event.minecraft.raid"));
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.bossEvents(mc)).thenReturn(List.of(other, raid));
            LocatorMarkers.entityTracked(raider, true);
            LocatorMarkers.tick(mc);
            when(player.level()).thenReturn(next);
            LocatorMarkers.tick(mc);
            LocatorMarkers.entityTracked(raider, true);
            LocatorMarkers.tick(mc);
            verify(manager).trackWaypoint(any());
            verify(manager).untrackWaypoint(any());
        }
    }

}
