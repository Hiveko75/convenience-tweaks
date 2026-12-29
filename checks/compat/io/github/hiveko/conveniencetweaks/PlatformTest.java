package io.github.hiveko.conveniencetweaks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlatformTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void packetAndOptionsRoundTrip() {
        var pickup = new ClientboundTakeItemEntityPacket(17, 26, 3);
        assertEquals(17, GameCompat.takenItem(pickup));
        assertEquals(26, GameCompat.takenBy(pickup));
        CompoundTag tag = new CompoundTag();
        tag.putString("a", "option:with:colons");
        tag.putString("b", "");
        assertEquals(Map.of("a", "option:with:colons", "b", ""), GameCompat.optionLines(tag));
        assertTrue(GameCompat.currentDataVersion() > 0);
        assertEquals(0, GameCompat.selectedSlot(mock(Inventory.class)));
        assertFalse(GameCompat.isGlider(ItemStack.EMPTY, false));
        assertFalse(GameCompat.isGlider(ItemStack.EMPTY, true));
    }

    @Test
    void pickupAndSwapUseDistinctGameActions() {
        Minecraft client = mock(Minecraft.class);
        client.gameMode = mock(MultiPlayerGameMode.class);
        LocalPlayer player = mock(LocalPlayer.class);
        GameCompat.click(client, player, 7, 19, 0, false);
        GameCompat.click(client, player, 7, 19, 1, true);
        var calls = List.copyOf(mockingDetails(client.gameMode).getInvocations());
        assertEquals(2, calls.size());
        for (int i = 0; i < calls.size(); i++) {
            Object[] args = calls.get(i).getArguments();
            assertEquals(7, args[0]);
            assertEquals(19, args[1]);
            assertEquals(i, args[2]);
            assertEquals(i == 0 ? "PICKUP" : "SWAP", ((Enum<?>) args[3]).name());
            assertSame(player, args[4]);
        }
        assertFalse(GameCompat.canReach(player, BlockPos.ZERO));
        GameCompat.message(player, Component.literal("sample"));
        assertTrue(mockingDetails(player).getInvocations().stream()
                .flatMap(call -> Arrays.stream(call.getArguments())).anyMatch(Component.class::isInstance));
    }

    private static Method callback(Class<?> type, String suffix) {
        Method method = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().equals("convenienceTweaks$" + suffix))
                .findFirst().orElseThrow();
        method.setAccessible(true);
        return method;
    }

    private static Class<?> mixin(String name) throws ClassNotFoundException {
        return Class.forName("io.github.hiveko.conveniencetweaks.mixin." + name);
    }

    @Test
    void contextualBarResetsBetweenFrames() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("xpbar.LocatorVisibilityMixin");
        Object bar = mock(type, CALLS_REAL_METHODS);
        Method reset = callback(type, "resetLocator");
        Method wanted = callback(type, "drawWaypoints");
        Method always = callback(type, "alwaysLocator");
        Method jump = callback(type, "jumpWithLocator");
        Method xp = callback(type, "preferXp");
        FabricLoader loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            try (var tweaks = mockStatic(Tweaks.class)) {
                assertEquals(false, xp.invoke(bar, false));
                assertEquals(true, xp.invoke(bar, true));
                assertEquals(false, always.invoke(bar, false));
                assertEquals(true, jump.invoke(bar, true));
                assertEquals(false, wanted.invoke(bar));
                tweaks.when(Tweaks::locatorOnXpBar).thenReturn(true);
                assertEquals(true, always.invoke(bar, false));
                assertEquals(true, always.invoke(bar, true));
                assertEquals(false, jump.invoke(bar, false));
                assertEquals(true, wanted.invoke(bar));
                reset.invoke(bar, new Object[]{null});
                assertEquals(false, wanted.invoke(bar));
                assertEquals(true, xp.invoke(bar, false));
                assertEquals(true, wanted.invoke(bar));
                tweaks.when(Tweaks::locatorOnXpBar).thenReturn(false);
                assertEquals(false, wanted.invoke(bar));
            }
        }
    }

    private static Object graphics(Method hook) {
        return mock(hook.getParameterTypes()[0], RETURNS_DEEP_STUBS);
    }

    private static void draw(Class<?> type, Method hook, Object graphics) throws Exception {
        Object[] args = new Object[hook.getParameterCount()];
        args[0] = graphics;
        hook.invoke(mock(type, CALLS_REAL_METHODS), args);
    }

    private static void setClientField(Minecraft client, String key, Object value) throws Exception {
        Field field = Minecraft.class.getDeclaredField(key);
        field.setAccessible(true);
        field.set(client, value);
    }

    @Test
    void hotbarSkipsEmptyLabelsAndUnmarkedSlots() throws Exception {
        Minecraft client = mock(Minecraft.class);
        Font font = mock(Font.class);
        setClientField(client, "font", font);
        FabricLoader loader = mock(FabricLoader.class);
        Class<?> keys = mixin("keyoverlay.HotbarKeysMixin");
        Class<?> marks = mixin("newitems.NewItemHotbarMixin");
        Method labels = callback(keys, "drawHotbarKeys");
        Method frames = callback(marks, "drawNewItemMarks");
        Object graphics = graphics(labels);
        List<Integer> queried = new ArrayList<>();
        try (var fabric = mockStatic(FabricLoader.class); var game = mockStatic(Minecraft.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            game.when(Minecraft::getInstance).thenReturn(client);
            try (var settings = mockStatic(Tweaks.class); var names = mockStatic(HotbarKeyLabels.class);
                    var items = mockStatic(NewItemMarks.class)) {
                settings.when(Tweaks::keyOverlay).thenReturn("off");
                draw(keys, labels, graphics);
                settings.when(Tweaks::keyOverlay).thenReturn("top_left");
                draw(keys, labels, graphics);
                verifyNoInteractions(font);
                client.player = mock(LocalPlayer.class);
                names.when(() -> HotbarKeyLabels.label(eq(client), anyInt())).thenAnswer(call -> {
                    int slot = call.getArgument(1);
                    queried.add(slot);
                    return slot == 2 ? "R" : "";
                });
                draw(keys, labels, graphics);
                assertEquals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8), queried);
                verify(font).width("R");
                items.when(() -> NewItemMarks.isMarked(3)).thenReturn(true);
                items.when(() -> NewItemMarks.markedItem(3)).thenReturn(ItemStack.EMPTY);
                draw(marks, frames, graphics);
                assertTrue(mockingDetails(graphics).getInvocations().stream()
                        .anyMatch(call -> call.getMethod().getName().equals("pose")));
            }
        }
    }
}
