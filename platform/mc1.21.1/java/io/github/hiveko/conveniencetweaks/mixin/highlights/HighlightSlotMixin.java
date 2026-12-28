package io.github.hiveko.conveniencetweaks.mixin.highlights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item highlights in inventory screens (the creative inventory included): the highlight is drawn right before the slot's item, so the item stays on top
 * ({@link ItemHighlights}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HighlightSlotMixin {
    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$highlightItem(GuiGraphics graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderFakeItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$highlightFakeItem(GuiGraphics graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }
}
