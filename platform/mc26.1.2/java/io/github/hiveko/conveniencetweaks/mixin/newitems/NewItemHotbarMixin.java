package io.github.hiveko.conveniencetweaks.mixin.newitems;

import io.github.hiveko.conveniencetweaks.NewItemMarks;
import io.github.hiveko.conveniencetweaks.HudDrawing;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * New item marks on the hotbar: after the hotbar's items are drawn ({@code extractItemHotbar}), each marked slot gets
 * the frame around its item ({@link NewItemMarks}). Not applied when a mod that clashes with it is installed
 * ({@code Overlaps}).
 */
@Mixin(Gui.class)
public abstract class NewItemHotbarMixin {
    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawNewItemMarks(GuiGraphicsExtractor graphics, DeltaTracker delta,
            CallbackInfo ci) {
        HudDrawing.marks(graphics);
    }
}
