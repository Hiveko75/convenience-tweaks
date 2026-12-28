package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * New item marks in container screens (26.4, where slots are widgets): a marked inventory slot gets the frame around
 * its item, drawn right after the slot's count ({@link NewItemMarks}). Not applied when a mod that clashes with it
 * is installed ({@code Overlaps}).
 */
@Mixin(SlotWidget.class)
public abstract class NewItemSlotWidgetMixin {
    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations"
            + "(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$drawNewItemMark(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x,
            int y, String count, Operation<Void> original) {
        original.call(graphics, font, stack, x, y, count);
        if (!NewItemMarks.isMarked(((SlotWidget) (Object) this).slot())) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        NewItemMarks.drawMark(graphics::fill, stack);
        graphics.pose().popMatrix();
    }
}
