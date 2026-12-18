package io.github.hiveko.conveniencetweaks.mixin.highlights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import net.minecraft.client.gui.render.state.GuiRenderState;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item highlights in inventory screens (the creative inventory included): the highlight is drawn right before the slot's item, so the item stays on top
 * ({@link ItemHighlights}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class HighlightSlotMixin {
    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightItem(GuiGraphics graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        convenienceTweaks$ownLayer(graphics, stack);
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderFakeItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightFakeItem(GuiGraphics graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        convenienceTweaks$ownLayer(graphics, stack);
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    /** With Smooth Scrolling, a highlighted item's highlight starts its own layer first ({@code ItemHighlights.OWN_LAYER}). */
    @Unique
    private static void convenienceTweaks$ownLayer(GuiGraphics graphics, ItemStack stack) {
        if (!ItemHighlights.OWN_LAYER || !ItemHighlights.highlights(stack)) return;
        GuiRenderState state = ((GuiGraphicsStateAccessor) graphics).convenienceTweaks$guiRenderState();
        ItemHighlights.ownLayer(((GuiRenderStateAccessor) state).convenienceTweaks$strata(), graphics::nextStratum);
    }
}
