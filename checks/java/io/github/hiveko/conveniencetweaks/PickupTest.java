package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PickupTest extends ClientFixture {
    private final ItemStack[] slots = new ItemStack[36];
    private final Inventory inventory = mock(Inventory.class);
    private final ClientboundTakeItemEntityPacket pickup = new ClientboundTakeItemEntityPacket(11, 42, 2);
    private MockedStatic<ItemStack> identity;
    private ItemStack apples;
    private ItemEntity entity;

    @BeforeEach
    void inventorySnapshot() throws Exception {
        call(NewItemMarks.class, "clear");
        set(NewItemMarks.class, "connection", null);
        Arrays.fill(slots, ItemStack.EMPTY);
        apples = stack(2);
        when(apples.copyWithCount(1)).thenReturn(apples);
        when(player.getId()).thenReturn(42);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItem(anyInt())).thenAnswer(call -> slots[call.<Integer>getArgument(0)]);
        when(mc.isSameThread()).thenReturn(true);
        ClientPacketListener connection = mock(ClientPacketListener.class);
        when(mc.getConnection()).thenReturn(connection);
        mc.level = mock(ClientLevel.class);
        entity = mock(ItemEntity.class);
        when(entity.getItem()).thenReturn(apples);
        when(mc.level.getEntity(11)).thenReturn(entity);
        identity = mockStatic(ItemStack.class);
        identity.when(() -> ItemStack.isSameItemSameComponents(any(), any()))
                .thenAnswer(call -> call.getArgument(0) == call.getArgument(1));
    }

    @AfterEach
    void discard() throws Exception {
        if (identity != null) identity.close();
        call(NewItemMarks.class, "clear");
        set(NewItemMarks.class, "connection", null);
    }

    private void collect(int index) {
        NewItemMarks.pickedUp(pickup);
        slots[index] = apples;
        NewItemMarks.tick(mc);
    }

    @Test
    void marksFollowSortAndClearOnlyOnAnInventoryClick() {
        collect(4);
        assertTrue(NewItemMarks.isMarked(4));
        assertFalse(NewItemMarks.isMarked(-1));
        assertFalse(NewItemMarks.isMarked(9));
        assertNull(NewItemMarks.markedItem(-1));
        assertNull(NewItemMarks.markedItem(9));
        assertSame(apples, NewItemMarks.markedItem(4));
        slots[4] = ItemStack.EMPTY;
        slots[15] = apples;
        NewItemMarks.tick(mc);
        Slot destination = new Slot(inventory, 15, 0, 0, Slot.Section.INVENTORY);
        Slot other = new Slot(mock(Inventory.class), 15, 0, 0, Slot.Section.INVENTORY);
        assertFalse(NewItemMarks.isMarked(4));
        assertFalse(NewItemMarks.isMarked(other));
        assertFalse(NewItemMarks.isMarked(null));
        assertFalse(NewItemMarks.isMarked(new Slot(inventory, 36, 0, 0, Slot.Section.INVENTORY)));
        assertFalse(NewItemMarks.isMarked(new Slot(inventory, -1, 0, 0, Slot.Section.INVENTORY)));
        NewItemMarks.clicked(null);
        NewItemMarks.clicked(other);
        NewItemMarks.clicked(new Slot(inventory, 40, 0, 0, Slot.Section.INVENTORY));
        assertTrue(NewItemMarks.isMarked(destination));
        when(player.isCreative()).thenReturn(true, false);
        assertFalse(NewItemMarks.isMarked(destination));
        NewItemMarks.clicked(destination);
        assertFalse(NewItemMarks.isMarked(destination));
    }

    @Test
    void carriedStackSurvivesMoveTimeoutAndDisconnectClearsEverything() {
        player.containerMenu = mock(AbstractContainerMenu.class);
        when(player.containerMenu.getCarried()).thenReturn(ItemStack.EMPTY);
        collect(1);
        when(player.containerMenu.getCarried()).thenReturn(apples);
        slots[1] = ItemStack.EMPTY;
        for (int tick = 0; tick < 25; tick++) NewItemMarks.tick(mc);
        when(player.containerMenu.getCarried()).thenReturn(ItemStack.EMPTY);
        slots[2] = apples;
        when(apples.getCount()).thenReturn(3);
        NewItemMarks.tick(mc);
        assertTrue(NewItemMarks.isMarked(2));
        when(mc.getConnection()).thenReturn(null);
        NewItemMarks.tick(mc);
        assertFalse(NewItemMarks.isMarked(2));
    }

    @Test
    void oldPacketsAndUnrelatedPickupsCannotCreateMarks() {
        when(mc.isSameThread()).thenReturn(false, true);
        NewItemMarks.pickedUp(pickup);
        when(player.isCreative()).thenReturn(true, false);
        NewItemMarks.pickedUp(pickup);
        NewItemMarks.pickedUp(new ClientboundTakeItemEntityPacket(11, 52, 1));
        NewItemMarks.pickedUp(new ClientboundTakeItemEntityPacket(13, 42, 1));
        when(entity.getItem()).thenReturn(ItemStack.EMPTY);
        NewItemMarks.pickedUp(pickup);
        slots[2] = apples;
        NewItemMarks.tick(mc);
        assertFalse(NewItemMarks.isMarked(2));
        when(entity.getItem()).thenReturn(apples);
        NewItemMarks.pickedUp(pickup);
        for (int tick = 0; tick < 41; tick++) NewItemMarks.tick(mc);
        slots[3] = apples;
        NewItemMarks.tick(mc);
        assertFalse(NewItemMarks.isMarked(3));
        collect(0);
        assertFalse(NewItemMarks.isMarked(0));
    }

    @Test
    void disappearanceExpiresAndSwitchingOffClearsPendingItems() {
        collect(6);
        slots[6] = ItemStack.EMPTY;
        for (int i = 0; i < 21; i++) NewItemMarks.tick(mc);
        slots[7] = apples;
        NewItemMarks.tick(mc);
        assertFalse(NewItemMarks.isMarked(7));
        collect(8);
        assertTrue(NewItemMarks.isMarked(8));
        TweaksSettings.set(Tweaks.NEW_ITEM_MARKS, "false");
        Tweaks.reload();
        NewItemMarks.tick(mc);
        NewItemMarks.pickedUp(pickup);
        assertFalse(NewItemMarks.isMarked(8));
    }

    @Test
    void fourEdgesUseHighlightColourOrGold() {
        try (var highlights = mockStatic(ItemHighlights.class)) {
            highlights.when(() -> ItemHighlights.colourOf(apples)).thenReturn(-1, 0x123456);
            for (int rgb : List.of(0xFFE36B, 0x123456)) {
                List<Integer> edges = new ArrayList<>();
                NewItemMarks.drawMark((x, y, w, h, colour) -> edges.add(colour & 0xFFFFFF), apples);
                assertEquals(List.of(rgb, rgb, rgb, rgb), edges);
            }
        }
    }

    @Test
    void boundsAndDisconnectedPlayersCannotConsumeASlotMark() {
        var slot = new Slot(inventory, 4, 0, 0, Slot.Section.INVENTORY);
        assertFalse(NewItemMarks.isMarked(slot));
        collect(4);
        for (int index : new int[]{-1, 9, 36}) {
            assertFalse(NewItemMarks.isMarked(index));
            assertNull(NewItemMarks.markedItem(index));
        }
        NewItemMarks.clicked(new Slot(inventory, -1, 0, 0, Slot.Section.INVENTORY));
        mc.player = null;
        assertFalse(NewItemMarks.isMarked(slot));
        NewItemMarks.clicked(slot);
        NewItemMarks.pickedUp(pickup);
        mc.player = player;
        assertTrue(NewItemMarks.isMarked(slot));
        assertFalse(NewItemMarks.isMarked(new Slot(inventory, 5, 0, 0, Slot.Section.INVENTORY)));
        NewItemMarks.clicked(slot);
        assertFalse(NewItemMarks.isMarked(4));
    }

}
