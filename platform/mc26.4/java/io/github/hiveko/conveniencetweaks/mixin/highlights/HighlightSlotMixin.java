package io.github.hiveko.conveniencetweaks.mixin.highlights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item highlights in inventory screens (26.4: every slot is a SlotWidget, the creative inventory included): the highlight is drawn right before the slot's item, so the item stays on top
 * ({@link ItemHighlights}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(SlotWidget.class)
public abstract class HighlightSlotMixin {
    @Shadow
    @Final
    private Slot slot;

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        if (!convenienceTweaks$skipped(slot)) ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    @WrapOperation(method = "extractWidgetRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;fakeItem(Lnet/minecraft/world/item/ItemStack;III)V"))
    private void convenienceTweaks$highlightFakeItem(GuiGraphicsExtractor graphics, ItemStack stack, int x, int y, int seed,
            Operation<Void> original) {
        if (!convenienceTweaks$skipped(slot)) ItemHighlights.draw(graphics::fill, stack, x, y, false);
        original.call(graphics, stack, x, y, seed);
    }

    /**
     * With a Smooth Scrolling build that draws rows of the creative item list outside the slots, that list gets no
     * highlights ({@code ItemHighlights.SMOOTH_SCROLLING}).
     */
    @Unique
    private static boolean convenienceTweaks$skipped(Slot slot) {
        return ItemHighlights.SMOOTH_SCROLLING && slot.container == CreativeContainerAccessor.convenienceTweaks$container();
    }
}
