package io.github.hiveko.conveniencetweaks.mixin.newitems;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.platform.InputConstants;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Clear marks for real mouse clicks only. Sorting mods may also send inventory actions. */
@Mixin(AbstractContainerScreen.class)
public abstract class NewItemClickMixin {
    // Use the slot resolved by this click, even when the pointer moved since the last frame.
    @ModifyExpressionValue(method = "mouseClicked", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/inventory/AbstractContainerScreen;getHoveredSlot(DD)Lnet/minecraft/world/inventory/Slot;"))
    // MixinExtras calls this at the hovered-slot lookup in mouseClicked. skipcq: JAVA-W0324
    private Slot convenienceTweaks$clearNewItemMark(Slot slot, @Local(argsOnly = true) MouseButtonEvent event) {
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT || event.button() == InputConstants.MOUSE_BUTTON_RIGHT) {
            NewItemMarks.clicked(slot);
        }
        return slot;
    }
}
