package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Draw a new item mark after the slot count. NewItemClickMixin handles mouse clicks. */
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
}
