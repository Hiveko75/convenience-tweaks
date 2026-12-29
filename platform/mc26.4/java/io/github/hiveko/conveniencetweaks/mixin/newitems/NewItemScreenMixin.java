package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * New item marks in container screens: a left or right click on a marked inventory slot clears its mark. The click is
 * taken from the screen's mouse handling, so the clicks ClientSort sends while sorting do not clear marks (the marks
 * follow their items instead, {@link NewItemMarks}). 26.4 draws slots as widgets: the frame is drawn in {@link
 * NewItemSlotWidgetMixin}. Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(AbstractContainerScreen.class)
public abstract class NewItemScreenMixin {
    @Shadow
    protected abstract SlotWidget getHoveredSlot();

    @Inject(method = "mouseClicked", at = @At("HEAD"))
    private void convenienceTweaks$clearNewItemMark(MouseButtonEvent event, boolean doubleClick,
            CallbackInfoReturnable<Boolean> cir) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT && event.button() != InputConstants.MOUSE_BUTTON_RIGHT) return;
        SlotWidget hovered = getHoveredSlot();
        if (hovered != null) NewItemMarks.clicked(hovered.slot());
    }
}
