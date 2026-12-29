package io.github.hiveko.conveniencetweaks.mixin.keyoverlay;

import io.github.hiveko.conveniencetweaks.HotbarKeyLabels;
import io.github.hiveko.conveniencetweaks.HotbarLayout;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Key overlay: after the hotbar's items are drawn ({@code renderItemHotbar}), each slot gets the label of the key that
 * selects it, small, in its top left or top right corner ({@link HotbarKeyLabels}). Not applied when a mod that clashes
 * with it is installed ({@code Overlaps}).
 */
@Mixin(Gui.class)
public abstract class HotbarKeysMixin {
    @Inject(method = "renderItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawHotbarKeys(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        HotbarLayout.draw(graphics.guiWidth(), graphics.guiHeight(), (font, label, x, y) -> {
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(HotbarKeyLabels.SCALE, HotbarKeyLabels.SCALE);
            graphics.drawString(font, label, 0, 0, HotbarKeyLabels.COLOUR, false);
            graphics.pose().popMatrix();
        });
    }
}
