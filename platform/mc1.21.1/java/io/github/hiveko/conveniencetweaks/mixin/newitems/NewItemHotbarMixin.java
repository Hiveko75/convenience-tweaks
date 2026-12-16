package io.github.hiveko.conveniencetweaks.mixin.newitems;

import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * New item marks on the hotbar: after the hotbar's items are drawn ({@code renderItemHotbar}), each marked slot gets
 * the star in its top left corner ({@link NewItemMarks}). Not applied when a mod that clashes with it is installed
 * ({@code Overlaps}).
 */
@Mixin(Gui.class)
public abstract class NewItemHotbarMixin {
    @Inject(method = "renderItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawNewItemMarks(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        float lift = -1;
        for (int slot = 0; slot < 9; slot++) {
            if (!NewItemMarks.isMarked(slot)) continue;
            if (lift < 0) lift = NewItemMarks.lift();
            // the hotbar is 182 wide and centred, the first item 3 in from its edge, 20 apart, 19 above the bottom
            int x = (graphics.guiWidth() - 182) / 2 + 3 + slot * 20, y = graphics.guiHeight() - 19;
            graphics.pose().pushPose();
            // depth 200, as the stack count: this GUI still uses depth, and the items are drawn raised
            graphics.pose().translate((float) x, y - lift, 200.0F);
            NewItemMarks.drawStar(graphics::fill);
            graphics.pose().popPose();
        }
    }
}
