package io.github.hiveko.conveniencetweaks;

import java.util.Arrays;

import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Abilities;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class EquipmentTest extends ClientFixture {
    private static final Class<?> SWAP = ElytraSwap.class;
    private final ItemStack[] slots = new ItemStack[36];
    private final Abilities abilities = new Abilities();
    private final Slot chestSlot = mock(Slot.class);
    private ItemStack equipped;

    @BeforeEach
    void prepare() throws Exception {
        Arrays.fill(slots, ItemStack.EMPTY);
        mc.gameMode = mock(MultiPlayerGameMode.class);
        Inventory inventory = mock(Inventory.class);
        InventoryMenu menu = mock(InventoryMenu.class);
        field(Player.class, "inventoryMenu").set(player, menu);
        field(LocalPlayer.class, "connection").set(player, mock(ClientPacketListener.class));
        player.containerMenu = menu;
        when(menu.getCarried()).thenReturn(ItemStack.EMPTY);
        when(menu.getSlot(anyInt())).thenReturn(chestSlot);
        when(chestSlot.mayPickup(player)).thenReturn(true);
        when(player.getInventory()).thenReturn(inventory);
        when(inventory.getItem(anyInt())).thenAnswer(c -> slots[c.<Integer>getArgument(0)]);
        when(player.isAlive()).thenReturn(true);
        when(player.getAbilities()).thenReturn(abilities);
        RegistryAccess access = mock(RegistryAccess.class, RETURNS_DEEP_STUBS);
        when(player.registryAccess()).thenReturn(access);
        when(player.getItemBySlot(EquipmentSlot.CHEST)).thenAnswer(c -> equipped);
        equipped = ItemStack.EMPTY;
        when(player.getEquipmentSlotForItem(any())).thenReturn(EquipmentSlot.CHEST);
        clearFlight();
    }

    @AfterEach
    void clearFlight() throws Exception {
        set(SWAP, "swappedFor", null);
        set(SWAP, "glidedFor", null);
        set(SWAP, "resumesLeft", 0);
        set(SWAP, "nextTry", 0);
    }

    private ItemStack wings(int points) {
        ItemStack item = stack(1);
        when(item.has(DataComponents.GLIDER)).thenReturn(true);
        when(item.nextDamageWillBreak()).thenReturn(points < 2);
        when(item.isDamageableItem()).thenReturn(true);
        when(item.getMaxDamage()).thenReturn(100);
        when(item.getDamageValue()).thenReturn(100 - points);
        return item;
    }

    private int bestWings(int points) throws ReflectiveOperationException {
        var method = SWAP.getDeclaredMethod("bestElytra", LocalPlayer.class, int.class);
        method.setAccessible(true);
        return (int) method.invoke(null, player, points);
    }

    @Test
    void freshestUsableGliderAndNamedArmourWinTies() throws Exception {
        assertEquals(-1, call(SWAP, "bestChestplate", player));
        slots[3] = wings(2);
        slots[4] = wings(1);
        assertEquals(-1, bestWings(5));
        slots[7] = wings(10);
        slots[9] = wings(25);
        slots[10] = wings(20);
        assertEquals(9, bestWings(5));
        slots[11] = stack(1);
        slots[12] = stack(1);
        when(slots[12].has(DataComponents.CUSTOM_NAME)).thenReturn(true);
        assertEquals(12, call(SWAP, "bestChestplate", player));
        when(player.getEquipmentSlotForItem(slots[12])).thenReturn(EquipmentSlot.HEAD);
        assertEquals(11, call(SWAP, "bestChestplate", player));
    }

    @Test
    void onlyAnAirJumpWithAnEmptyCursorStartsRestoration() throws Exception {
        ElytraSwap.onJumpInAir(player); // no wings
        slots[16] = wings(3);
        when(player.onGround()).thenReturn(true, false);
        when(player.isSpectator()).thenReturn(true, false);
        when(player.isInWater()).thenReturn(true, false);
        when(player.isPassenger()).thenReturn(true, false);
        for (int i = 0; i < 4; i++) ElytraSwap.onJumpInAir(player);
        abilities.flying = true;
        ElytraSwap.onJumpInAir(player);
        abilities.flying = false;
        when(player.hasEffect(MobEffects.LEVITATION)).thenReturn(true, false);
        ElytraSwap.onJumpInAir(player);
        when(player.inventoryMenu.getCarried()).thenReturn(slots[16], ItemStack.EMPTY);
        ElytraSwap.onJumpInAir(player);
        verifyNoInteractions(mc.gameMode);
        ElytraSwap.onJumpInAir(player);
        assertSame(player, get(SWAP, "swappedFor"));
        assertEquals(3, mockingDetails(mc.gameMode).getInvocations().size());
        equipped = slots[16];
        slots[16] = stack(1);
        ElytraSwap.onJumpInAir(player); // already wearing usable wings
        ElytraSwap.tick(mc);
        assertSame(player, get(SWAP, "swappedFor"));
        when(player.onGround()).thenReturn(true);
        when(player.inventoryMenu.getCarried()).thenReturn(slots[16], ItemStack.EMPTY);
        ElytraSwap.tick(mc);
        assertSame(player, get(SWAP, "swappedFor"));
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "swappedFor"));
        assertEquals(6, mockingDetails(mc.gameMode).getInvocations().size());
    }

    @Test
    void wornWingsAndManualChangesDoNotCreateALandingSwap() throws Exception {
        equipped = wings(1);
        slots[0] = wings(2);
        ElytraSwap.onJumpInAir(player);
        assertNull(get(SWAP, "swappedFor"));
        assertEquals(1, mockingDetails(mc.gameMode).getInvocations().size());
        equipped = stack(1);
        set(SWAP, "swappedFor", player);
        when(player.isInLiquid()).thenReturn(true);
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "swappedFor"));
        set(SWAP, "swappedFor", player);
        mc.player = null;
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "swappedFor"));
        assertEquals(1, mockingDetails(mc.gameMode).getInvocations().size());
    }

    @Test
    void replacementIsRateLimitedAndResumeAttemptsAreBounded() throws Exception {
        equipped = wings(2);
        when(player.isFallFlying()).thenReturn(true);
        when(chestSlot.mayPickup(player)).thenReturn(false, true);
        ElytraSwap.tick(mc);
        assertEquals(0, get(SWAP, "nextTry"));
        ElytraSwap.tick(mc);
        assertEquals(5, get(SWAP, "nextTry"));
        slots[2] = wings(18);
        ElytraSwap.tick(mc);
        verifyNoInteractions(mc.gameMode);
        player.tickCount = 5;
        ElytraSwap.tick(mc);
        assertEquals(45, get(SWAP, "nextTry"));
        assertEquals(2, get(SWAP, "resumesLeft"));
        equipped = slots[2];
        when(player.isFallFlying()).thenReturn(false);
        when(player.tryToStartFallFlying()).thenReturn(false, true);
        ElytraSwap.tick(mc);
        assertEquals(2, get(SWAP, "resumesLeft"));
        ElytraSwap.tick(mc);
        ElytraSwap.tick(mc);
        ElytraSwap.tick(mc);
        assertEquals(0, get(SWAP, "resumesLeft"));
        verify(player, times(3)).tryToStartFallFlying();
        when(player.onGround()).thenReturn(true);
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "glidedFor"));
    }

    @Test
    void pvpCanRestoreInFlightOnlyAfterOurSwap() throws Exception {
        when(player.isFallFlying()).thenReturn(true);
        equipped = wings(50);
        ElytraSwap.onJumpInAir(player);
        TweaksSettings.set(Tweaks.PVP_MODE, "true");
        Tweaks.reload();
        ElytraSwap.onJumpInAir(player);
        set(SWAP, "swappedFor", player);
        ElytraSwap.onJumpInAir(player);
        verifyNoInteractions(mc.gameMode);
        slots[4] = stack(1);
        ElytraSwap.onJumpInAir(player);
        assertNull(get(SWAP, "swappedFor"));
        assertEquals(1, mockingDetails(mc.gameMode).getInvocations().size());
        set(SWAP, "swappedFor", player);
        equipped = stack(1);
        ElytraSwap.onJumpInAir(player);
        assertNull(get(SWAP, "swappedFor"));
        assertEquals(1, mockingDetails(mc.gameMode).getInvocations().size());
    }

    @Test
    void interruptedFlightsDropPendingResumeAndNeverSwapOnDisconnect() throws Exception {
        when(player.isAlive()).thenReturn(false, true);
        when(player.isSpectator()).thenReturn(true, false);
        when(player.onGround()).thenReturn(true, false);
        when(player.isInLiquid()).thenReturn(true, false);
        when(player.isPassenger()).thenReturn(true, false);
        for (int i = 0; i < 5; i++) assertEquals(true, call(SWAP, "flightEnded", player));
        abilities.flying = true;
        assertEquals(true, call(SWAP, "flightEnded", player));
        abilities.flying = false;
        assertEquals(false, call(SWAP, "flightEnded", player));
        set(SWAP, "swappedFor", player);
        set(SWAP, "glidedFor", player);
        mc.player = null;
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "glidedFor"));
        assertNull(get(SWAP, "swappedFor"));
        verifyNoInteractions(mc.gameMode);
    }

    @Test
    void unusableWingsAndOpenContainersNeverReplaceEquipment() throws Exception {
        slots[1] = wings(30);
        when(player.getEquipmentSlotForItem(slots[1])).thenReturn(EquipmentSlot.HEAD);
        assertEquals(-1, bestWings(2));
        when(slots[1].isDamageableItem()).thenReturn(false);
        assertEquals(Integer.MAX_VALUE, call(SWAP, "pointsLeft", slots[1]));
        player.containerMenu = mock(InventoryMenu.class);
        assertEquals(false, call(SWAP, "canClick", player));
        Tweaks.set(Tweaks.ELYTRA_SWAP, false);
        ElytraSwap.onJumpInAir(player);
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "swappedFor"));
        verifyNoInteractions(mc.gameMode);
    }


    @Test
    void armourScoringAddsOnlyDefensiveModifiers() throws Exception {
        ItemStack coat = stack(1);
        var modifier = mock(net.minecraft.world.entity.ai.attributes.AttributeModifier.class);
        when(modifier.amount()).thenReturn(2.5);
        doAnswer(i -> {
            java.util.function.BiConsumer<net.minecraft.core.Holder<net.minecraft.world.entity.ai.attributes.Attribute>,
                    net.minecraft.world.entity.ai.attributes.AttributeModifier> entry = i.getArgument(1);
            entry.accept(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR, modifier);
            entry.accept(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR_TOUGHNESS, modifier);
            entry.accept(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, modifier);
            return null;
        }).when(coat).forEachModifier(eq(EquipmentSlot.CHEST), any());
        assertEquals(5.0, call(SWAP, "chestplateScore", player, coat));
    }

    @Test
    void failedOrExpiredResumeNeverSendsAFlightRequest() throws Exception {
        set(SWAP, "resumesLeft", 2);
        set(SWAP, "resumeUntil", 10);
        player.tickCount = 11;
        equipped = wings(60);
        call(SWAP, "tryResumeGlide", player);
        player.tickCount = 9;
        equipped = ItemStack.EMPTY;
        call(SWAP, "tryResumeGlide", player);
        verify(player, never()).tryToStartFallFlying();
        equipped = wings(60);
        call(SWAP, "tryResumeGlide", player);
        verify(player).tryToStartFallFlying();
        verifyNoInteractions(player.connection);
        assertEquals(2, get(SWAP, "resumesLeft"));
    }

    @Test
    void changingWorldOrLosingGameModeDiscardsFlightTracking() throws Exception {
        set(SWAP, "glidedFor", mock(LocalPlayer.class));
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "glidedFor"));
        when(player.isFallFlying()).thenReturn(true, false);
        ElytraSwap.tick(mc);
        assertSame(player, get(SWAP, "glidedFor"));
        set(SWAP, "swappedFor", player);
        mc.gameMode = null;
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "glidedFor"));
        assertNull(get(SWAP, "swappedFor"));
    }

    @Test
    void landingInWaterWithoutArmourAndBusyCursorAreSafe() throws Exception {
        equipped = wings(30);
        set(SWAP, "swappedFor", player);
        when(player.isInLiquid()).thenReturn(true);
        ElytraSwap.tick(mc);
        assertNull(get(SWAP, "swappedFor"));
        when(player.isFallFlying()).thenReturn(true);
        equipped = wings(1);
        player.containerMenu = mock(InventoryMenu.class);
        ElytraSwap.tick(mc);
        assertEquals(0, get(SWAP, "nextTry"));
        verifyNoInteractions(mc.gameMode);
    }

}
