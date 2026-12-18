package io.github.hiveko.conveniencetweaks.mixin.highlights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item highlights in inventory screens (26.4: every slot is a SlotWidget, the creative inventory included): the highlight is drawn right before the slot's item, so the item stays on top
 * ({@link ItemHighlights}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(SlotWidget.class)
public abstract class HighlightSlotMixin {
    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        convenienceTweaks$ownLayer(graphics, stack);
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightFakeItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        convenienceTweaks$ownLayer(graphics, stack);
        ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    /** With Smooth Scrolling, a highlighted item's highlight starts its own layer first ({@code ItemHighlights.OWN_LAYER}). */
    @Unique
    private static void convenienceTweaks$ownLayer(GuiGraphicsExtractor graphics, ItemStack stack) {
        if (!ItemHighlights.OWN_LAYER || !ItemHighlights.highlights(stack)) return;
        GuiRenderState state = ((GuiGraphicsStateAccessor) graphics).convenienceTweaks$guiRenderState();
        ItemHighlights.ownLayer(((GuiRenderStateAccessor) state).convenienceTweaks$strata(), graphics::nextStratum);
    }
}
