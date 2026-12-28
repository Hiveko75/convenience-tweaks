package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * New item marks in container screens: a marked inventory slot gets the frame around its item, drawn right after
 * the slot's count ({@code extractSlot}); a left or right click on it clears the mark. The click is taken from the
 * screen's mouse handling, so the clicks ClientSort sends while sorting do not clear marks (the marks follow their
 * items instead, {@link NewItemMarks}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class NewItemScreenMixin {
    @WrapOperation(method = "extractSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemDecorations"
            + "(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void convenienceTweaks$drawNewItemMark(GuiGraphicsExtractor graphics, Font font, ItemStack stack, int x,
            int y, String count, Operation<Void> original, @Local(argsOnly = true) Slot slot) {
        original.call(graphics, font, stack, x, y, count);
        if (!NewItemMarks.isMarked(slot)) return;
        graphics.pose().pushMatrix();
        graphics.pose().translate(x, y);
        NewItemMarks.drawMark(graphics::fill, stack);
        graphics.pose().popMatrix();
    }

    // Use the slot resolved by this click, even when the pointer moved since the last frame.
    @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"))
    private Slot convenienceTweaks$clearNewItemMark(Slot slot, @Local(argsOnly = true) MouseButtonEvent event) {
        if (event.button() <= 1) NewItemMarks.clicked(slot);
        return slot;
    }
}
