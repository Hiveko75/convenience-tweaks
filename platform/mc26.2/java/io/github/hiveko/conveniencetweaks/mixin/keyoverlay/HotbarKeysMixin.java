package io.github.hiveko.conveniencetweaks.mixin.keyoverlay;

import io.github.hiveko.conveniencetweaks.HotbarKeyLabels;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Key overlay: after the hotbar's items are drawn ({@code extractItemHotbar}), each slot gets the label of the key that
 * selects it, small, in its top left or top right corner ({@link HotbarKeyLabels}). Not applied when a mod that clashes
 * with it is installed ({@code Overlaps}).
 */
@Mixin(Hud.class)
public abstract class HotbarKeysMixin {
    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawHotbarKeys(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if ("off".equals(Tweaks.keyOverlay())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean right = HotbarKeyLabels.right();
        int y = HotbarKeyLabels.y(graphics.guiHeight());
        for (int slot = 0; slot < 9; slot++) {
            String label = HotbarKeyLabels.label(mc, slot);
            if (label.isEmpty()) continue;
            int width = (int) (mc.font.width(label) * HotbarKeyLabels.SCALE);
            int x = HotbarKeyLabels.x(graphics.guiWidth(), slot, width, right);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(HotbarKeyLabels.SCALE, HotbarKeyLabels.SCALE);
            graphics.text(mc.font, label, 0, 0, HotbarKeyLabels.COLOUR, false);
            graphics.pose().popMatrix();
        }
    }
}
