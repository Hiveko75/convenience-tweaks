package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.OptionsList;
import net.minecraft.network.chat.Component;
import net.minecraft.client.gui.screens.Screen;

/** What differs between Minecraft versions for the settings screen. */
public final class ScreenCompat {
    /**
     * Whether the game greys out "Allow Commands" in hardcore worlds (26.2 to 26.4); 26.1.2 and older let the Open to LAN
     * screen switch commands on in any world, so the commands in hardcore tweak has nothing to do there.
     */
    public static final boolean HARDCORE_COMMANDS_LOCKED = true;

    /** Whether the recipe book has ghost slots, which the ghost ingredient tweak needs (not on 1.21.1). */
    public static final boolean GHOST_INGREDIENTS = true;

    private ScreenCompat() {}

    /** The open screen, or null in the game (26.2 and newer through {@code Minecraft.gui}). */
    public static Screen open() {
        return Minecraft.getInstance().gui.screen();
    }

    /** Shows a screen (26.2 and newer through {@code Minecraft.gui}, older through {@code Minecraft.setScreen}). */
    public static void show(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }

    /** Adds a group heading to an options list (the game's own heading row). */
    public static void addHeader(OptionsList list, Component title, Font font) {
        list.addHeader(title);
    }

    static boolean hudHidden(Minecraft mc) {
        return mc.gui.hud.isHidden();
    }

    static java.util.Collection<net.minecraft.client.gui.components.LerpingBossEvent> bossEvents(
            net.minecraft.client.Minecraft mc) {
        return ((io.github.hiveko.conveniencetweaks.mixin.locatormarkers.BossOverlayAccessor) mc.gui.hud.getBossOverlay())
                .convenienceTweaks$events().values();
    }

    static net.minecraft.client.resources.WaypointStyle waypointStyle(
            net.minecraft.resources.ResourceKey<net.minecraft.world.waypoints.WaypointStyleAsset> key) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return key == null ? null : mc.gui.hud.getWaypointStyles().get(key);
    }
}
