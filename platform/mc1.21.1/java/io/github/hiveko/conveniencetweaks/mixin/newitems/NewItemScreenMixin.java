package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * New item marks in container screens: a marked inventory slot gets the star in its top left corner, drawn right after
 * the slot's count ({@code renderSlot}); a left or right click on it clears the mark. The click is taken from the
 * screen's mouse handling, so the clicks ClientSort sends while sorting do not clear marks (the marks follow their
 * items instead, {@link NewItemMarks}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class NewItemScreenMixin {
    @Shadow
    protected Slot hoveredSlot;

    @WrapOperation(method = "renderSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphics;renderItemDecorations"
            + "(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V"))
    private void convenienceTweaks$drawNewItemMark(GuiGraphics graphics, Font font, ItemStack stack, int x, int y,
            String count, Operation<Void> original, @Local(argsOnly = true) Slot slot) {
        original.call(graphics, font, stack, x, y, count);
        if (!NewItemMarks.isMarked(slot)) return;
        graphics.pose().pushPose();
        // depth 200, as the stack count: this GUI still uses depth, and the items are drawn raised
        graphics.pose().translate((float) x, y - NewItemMarks.lift(), 200.0F);
        NewItemMarks.drawStar(graphics::fill);
        graphics.pose().popPose();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void convenienceTweaks$clearNewItemMark(double mouseX, double mouseY, int button,
            CallbackInfoReturnable<Boolean> cir) {
        if (button <= 1) NewItemMarks.clicked(hoveredSlot);
    }
}
