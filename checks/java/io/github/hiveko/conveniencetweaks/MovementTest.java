package io.github.hiveko.conveniencetweaks;

import java.util.UUID;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Abilities;
import org.junit.jupiter.api.*;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class MovementTest extends ClientFixture {
    private final Abilities abilities = new Abilities();
    private final KeyMapping key = mock(KeyMapping.class);

    @BeforeEach
    void prepare() throws Exception {
        field(net.minecraft.client.Minecraft.class, "gui").set(mc, mock(net.minecraft.client.gui.Gui.class));
        resetSession();
        FlySpeed.setKey(key);
        WalkSpeed.setKey(key);
        when(player.getAbilities()).thenReturn(abilities);
        when(key.isDown()).thenReturn(true);
        abilities.setFlyingSpeed(FlySpeed.NORMAL);
    }

    @AfterEach
    void resetSession() {
        mc.player = null;
        FlySpeed.tick(mc);
        WalkSpeed.tick(mc);
        FlySpeed.setKey(null);
        WalkSpeed.setKey(null);
        mc.player = player;
    }

    @Test
    void fractionalScrollCrossesNormalAndRestoresOriginal() {
        assertFalse(FlySpeed.scroll(mc, 1));
        abilities.flying = true;
        assertFalse(FlySpeed.scroll(mc, 1));
        abilities.mayfly = true;
        assertFalse(WalkSpeed.scroll(mc, 1));
        FlySpeed.tick(mc);
        assertTrue(FlySpeed.scroll(mc, 0.5));
        assertEquals(0.05F, abilities.getFlyingSpeed());
        assertTrue(FlySpeed.scroll(mc, 0.5));
        assertEquals(0.075F, abilities.getFlyingSpeed(), 1e-6);
        FlySpeed.scroll(mc, -2);
        assertEquals(0.0475F, abilities.getFlyingSpeed(), 1e-6);
        FlySpeed.scroll(mc, 100);
        assertEquals(1F, abilities.getFlyingSpeed());
        abilities.setFlyingSpeed(0.2F);
        FlySpeed.tick(mc);
        assertEquals(1F, abilities.getFlyingSpeed());
        FlySpeed.scroll(mc, -100);
        assertEquals(0.0025F, abilities.getFlyingSpeed(), 1e-6);
        Tweaks.set(Tweaks.FLY_SPEED_SCROLL, false);
        assertFalse(FlySpeed.scroll(mc, 1));
        FlySpeed.tick(mc);
        assertEquals(FlySpeed.NORMAL, abilities.getFlyingSpeed());
    }

    @Test
    void spectatorWheelTakesOverAfterReleasingModifier() {
        abilities.flying = true;
        abilities.mayfly = true;
        FlySpeed.scroll(mc, 1);
        when(player.isSpectator()).thenReturn(true);
        when(key.isDown()).thenReturn(false);
        assertFalse(FlySpeed.scroll(mc, 1));
        abilities.setFlyingSpeed(0.12F);
        FlySpeed.tick(mc);
        FlySpeed.tick(mc);
        assertEquals(0.12F, abilities.getFlyingSpeed(), 1e-6);
        when(key.isDown()).thenReturn(true);
        FlySpeed.tick(mc);
        FlySpeed.scroll(mc, 1);
        assertEquals(0.125F, abilities.getFlyingSpeed(), 1e-6);
    }

    @Test
    void walkingEasesToLimitAndRecoversExternalBase() {
        WalkSpeed.tick(mc);
        assertTrue(WalkSpeed.scroll(mc, -0.5));
        assertTrue(WalkSpeed.scroll(mc, -9.5));
        WalkSpeed.playerTick(player);
        AttributeInstance speed = new AttributeInstance(Attributes.MOVEMENT_SPEED, ignored -> {});
        speed.setBaseValue(0.1);
        when(player.getAttribute(Attributes.MOVEMENT_SPEED)).thenReturn(speed);
        for (int i = 0; i < 100; i++) WalkSpeed.playerTick(player);
        assertEquals(0.04, speed.getBaseValue(), 1e-6);
        speed.setBaseValue(0.2);
        WalkSpeed.playerTick(player);
        assertEquals(0.08, speed.getBaseValue(), 1e-6);
        WalkSpeed.beforeAttributeCopy();
        assertEquals(0.2, speed.getBaseValue());
        WalkSpeed.playerTick(player);
        Tweaks.set(Tweaks.WALK_SPEED_SCROLL, false);
        assertFalse(WalkSpeed.scroll(mc, 1));
        for (int i = 0; i < 100; i++) WalkSpeed.playerTick(player);
        assertEquals(0.2, speed.getBaseValue());
    }

    @Test
    void repairsSavedSpeedsOncePerSession() {
        IntegratedServer server = mock(IntegratedServer.class, RETURNS_DEEP_STUBS);
        when(mc.getSingleplayerServer()).thenReturn(server);
        UUID id = UUID.randomUUID();
        when(player.getUUID()).thenReturn(id);
        ServerPlayer saved = mock(ServerPlayer.class);
        when(server.getPlayerList().getPlayer(id)).thenReturn(saved);
        when(saved.getAbilities()).thenReturn(abilities);
        abilities.setFlyingSpeed(0.5F);
        AttributeInstance speed = mock(AttributeInstance.class);
        when(saved.getAttribute(Attributes.MOVEMENT_SPEED)).thenReturn(speed);
        when(speed.getBaseValue()).thenReturn(0.04);
        doAnswer(i -> { i.getArgument(0, Runnable.class).run(); return null; })
                .when(server).execute(any(Runnable.class));
        FlySpeed.tick(mc);
        WalkSpeed.tick(mc);
        FlySpeed.tick(mc);
        WalkSpeed.tick(mc);
        assertEquals(FlySpeed.NORMAL, abilities.getFlyingSpeed());
        verify(saved).onUpdateAbilities();
        verify(speed).setBaseValue(WalkSpeed.NORMAL);
        verify(server, times(2)).execute(any(Runnable.class));
    }

    @Test
    void menusMissingBindingsAndDisconnectLeaveTheWheelFree() throws Exception {
        resetSession();
        WalkSpeed.tick(mc);
        WalkSpeed.playerTick(player);
        WalkSpeed.beforeAttributeCopy();
        FlySpeed.tick(mc);
        assertFalse(WalkSpeed.scroll(mc, 1));
        assertFalse(FlySpeed.scroll(mc, 1));
        FlySpeed.setKey(key);
        WalkSpeed.setKey(key);
        mc.player = null;
        assertFalse(WalkSpeed.scroll(mc, 1));
        assertFalse(FlySpeed.scroll(mc, 1));
        mc.player = player;
        var menu = mock(net.minecraft.client.gui.screens.Screen.class);
        when(mc.gui.screen()).thenReturn(menu);
        assertFalse(WalkSpeed.scroll(mc, -1));
        assertFalse(FlySpeed.scroll(mc, -1));
        WalkSpeed.tick(mc);
        FlySpeed.tick(mc);
        when(mc.gui.screen()).thenReturn(null);
        when(key.isDown()).thenReturn(false);
        WalkSpeed.tick(mc);
        WalkSpeed.playerTick(player);
        WalkSpeed.beforeAttributeCopy();
        assertFalse(WalkSpeed.scroll(mc, -1));
        abilities.flying = true;
        abilities.mayfly = true;
        assertFalse(FlySpeed.scroll(mc, -1));
        assertEquals(FlySpeed.NORMAL, abilities.getFlyingSpeed());
    }

    @Test
    void scrollHooksConsumeOnlyHandledVerticalInput() throws Exception {
        for (String kind : java.util.List.of("FlySpeed", "WalkSpeed")) {
            boolean flying = kind.equals("FlySpeed");
            abilities.flying = flying;
            abilities.mayfly = flying;
            Class<?> type = Class.forName("io.github.hiveko.conveniencetweaks.mixin." +
                    kind.toLowerCase(java.util.Locale.ROOT) + "." + kind + "ScrollMixin");
            Object handler = mock(type, CALLS_REAL_METHODS);
            field(type, "minecraft").set(handler, mc);
            String name = flying ? "convenienceTweaks$flySpeed" : "convenienceTweaks$walkSpeed";
            var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfo("scroll", true);
            invoke(type, handler, name, 1L, 1D, 0D, result);
            assertFalse(result.isCancelled());
            when(key.isDown()).thenReturn(false, true);
            invoke(type, handler, name, 1L, 0D, -1D, result);
            assertFalse(result.isCancelled());
            invoke(type, handler, name, 1L, 0D, -1D, result);
            assertTrue(result.isCancelled());
        }
    }


    @Test
    void savedSpeedsAreLeftAloneForMissingPlayersAndUnrelatedValues() {
        var server = mock(IntegratedServer.class, RETURNS_DEEP_STUBS);
        when(mc.getSingleplayerServer()).thenReturn(server);
        UUID id = UUID.randomUUID();
        when(player.getUUID()).thenReturn(id);
        var saved = mock(ServerPlayer.class);
        when(server.getPlayerList().getPlayer(id)).thenReturn(null, saved);
        when(saved.getAbilities()).thenReturn(abilities);
        var speed = mock(AttributeInstance.class);
        when(saved.getAttribute(Attributes.MOVEMENT_SPEED)).thenReturn(null, speed);
        when(speed.getBaseValue()).thenReturn(0D, WalkSpeed.NORMAL, 0.4);
        doAnswer(i -> { i.getArgument(0, Runnable.class).run(); return null; })
                .when(server).execute(any(Runnable.class));
        for (int i = 0; i < 5; i++) {
            resetSession();
            WalkSpeed.setKey(key);
            FlySpeed.setKey(key);
            WalkSpeed.tick(mc);
            FlySpeed.tick(mc);
        }
        verify(speed, never()).setBaseValue(anyDouble());
        verify(saved, never()).onUpdateAbilities();
        verify(speed, times(3)).getBaseValue();
    }

}
