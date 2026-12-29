package io.github.hiveko.conveniencetweaks;

import io.github.hiveko.conveniencetweaks.ghast.GhastControls;
import io.github.hiveko.conveniencetweaks.ghast.GhastKeys;
import io.github.hiveko.conveniencetweaks.ghast.GhastPilot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.ClientInput;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.phys.Vec3;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PilotTest extends ClientFixture {
    private final HappyGhast ghast = mock(HappyGhast.class);
    private final LocalPlayer pilot = mock(LocalPlayer.class, withSettings().extraInterfaces(GhastPilot.class));
    private final Input sneak = new Input(true, false, false, true, false, true, false);

    @BeforeEach
    void mount() throws Exception {
        field(Minecraft.class, "gui").set(mc, mock(Gui.class));
        field(Minecraft.class, "options").set(mc, mock(Options.class, RETURNS_DEEP_STUBS));
        when(mc.options.toggleCrouch().get()).thenReturn(false);
        when(mc.options.sprintWindow().get()).thenReturn(4);
        pilot.input = mock(ClientInput.class);
        pilot.input.keyPresses = sneak;
        when(pilot.getVehicle()).thenReturn(ghast);
        when(ghast.getFirstPassenger()).thenReturn(pilot);
        when(ghast.isWearingBodyArmor()).thenReturn(true);
    }

    @Test
    void firstSneakDescendsSecondSneakDismountsAndMenuResets() {
        var keys = GhastControls.read(pilot, null);
        assertTrue(keys.descending());
        assertTrue(pilot.input.keyPresses.forward());
        assertTrue(pilot.input.keyPresses.right());
        assertFalse(pilot.input.keyPresses.shift());
        assertSame(keys, GhastControls.read(pilot, keys));
        pilot.input.keyPresses = sneak;
        assertSame(keys, GhastControls.read(pilot, keys));
        assertTrue(pilot.input.keyPresses.shift());
        assertFalse(keys.descending());
        when(mc.gui.screen()).thenReturn(mock(Screen.class));
        assertSame(keys, GhastControls.read(pilot, keys));
        assertFalse(keys.active(ghast));
        assertFalse(pilot.input.keyPresses.shift());
    }

    @Test
    void onlyTheEquippedMountsPilotCanControlFlight() {
        assertNull(GhastControls.read(player, null));
        when(ghast.getFirstPassenger()).thenReturn(player, pilot);
        assertNull(GhastControls.read(pilot, null));
        when(ghast.isWearingBodyArmor()).thenReturn(false, true);
        assertNull(GhastControls.read(pilot, null));
        var active = GhastControls.read(pilot, null);
        when(((GhastPilot) pilot).convenienceTweaks$ghastKeys()).thenReturn(active);
        Tweaks.set(Tweaks.GHAST_CONTROLS, false);
        assertNull(GhastControls.read(pilot, active));
        assertSame(Vec3.ZERO, GhastControls.steer(ghast, pilot, Vec3.ZERO));
    }

    @Test
    void boostPreservesStrafeAndUsesActualFlightAttribute() {
        Vec3 vanilla = new Vec3(1, 0, 2);
        assertSame(vanilla, GhastControls.steer(ghast, player, vanilla));
        assertSame(vanilla, GhastControls.steer(ghast, pilot, vanilla));
        var keys = new GhastKeys();
        when(((GhastPilot) pilot).convenienceTweaks$ghastKeys()).thenReturn(keys);
        assertSame(vanilla, GhastControls.steer(ghast, pilot, vanilla));
        keys.sample(ghast, false, false, false, false, 4);
        assertSame(vanilla, GhastControls.steer(ghast, pilot, vanilla));
        when(ghast.getAttributeValue(Attributes.FLYING_SPEED)).thenReturn(0.5);
        keys.sample(ghast, true, false, false, false, 4);
        assertEquals(-1.95, GhastControls.steer(ghast, pilot, vanilla).y, 1e-6);
        keys.sample(ghast, false, false, true, true, 4);
        pilot.zza = 1;
        assertEquals(new Vec3(1, 0, 6), GhastControls.steer(ghast, pilot, vanilla));
        pilot.zza = 0;
        when(pilot.isJumping()).thenReturn(true);
        assertEquals(0.975, GhastControls.steer(ghast, pilot, vanilla).y, 1e-6);
    }
}
