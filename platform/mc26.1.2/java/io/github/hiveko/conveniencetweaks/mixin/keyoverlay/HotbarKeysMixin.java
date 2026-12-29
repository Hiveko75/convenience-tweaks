package io.github.hiveko.conveniencetweaks.mixin.keyoverlay;

import io.github.hiveko.conveniencetweaks.HotbarKeyLabels;
import io.github.hiveko.conveniencetweaks.HudDrawing;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Key overlay: after the hotbar's items are drawn ({@code extractItemHotbar}), each slot gets the label of the key that
 * selects it, small, in its top left or top right corner ({@link HotbarKeyLabels}). Not applied when a mod that clashes
 * with it is installed ({@code Overlaps}).
 */
@Mixin(Gui.class)
public abstract class HotbarKeysMixin {
    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawHotbarKeys(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        HudDrawing.keys(graphics);
    }
}
