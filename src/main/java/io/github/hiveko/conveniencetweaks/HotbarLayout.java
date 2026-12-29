package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;

/** Position labels once using the same measurements for every rendering API. */
public final class HotbarLayout {
    private HotbarLayout() {}

    @FunctionalInterface
    public interface Draw {
        void label(Font font, String text, int x, int y);
    }

    public static void draw(int width, int height, Draw target) {
        if ("off".equals(Tweaks.keyOverlay())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean right = HotbarKeyLabels.right();
        int y = HotbarKeyLabels.y(height);
        for (int slot = 0; slot < 9; slot++) {
            String label = HotbarKeyLabels.label(mc, slot);
            if (label.isEmpty()) continue;
            int pixels = (int) (mc.font.width(label) * HotbarKeyLabels.SCALE);
            target.label(mc.font, label, HotbarKeyLabels.x(width, slot, pixels, right), y);
        }
    }
}
