package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;

/** What differs between Minecraft versions for the settings screen (this one: 26.3). */
public final class ScreenCompat {
    /** Whether the recipe book has ghost slots, which the ghost ingredient tweak needs (not on 1.21.1). */
    public static final boolean GHOST_INGREDIENTS = true;

    private ScreenCompat() {}

    /** Shows a screen (26.2 and newer through {@code Minecraft.gui}, older through {@code Minecraft.setScreen}). */
    public static void show(Screen screen) {
        Minecraft.getInstance().gui.setScreen(screen);
    }
}
