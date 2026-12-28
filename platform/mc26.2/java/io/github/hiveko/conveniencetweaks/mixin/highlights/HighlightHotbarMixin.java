package io.github.hiveko.conveniencetweaks.mixin.highlights;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Item highlights on the hotbar (and the offhand slot beside it): drawn right before each slot's item
 * ({@link ItemHighlights}). Not applied when a mod that clashes with it is installed ({@code Overlaps}).
 */
@Mixin(Hud.class)
public abstract class HighlightHotbarMixin {
    @WrapOperation(method = "extractSlot", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;item(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;III)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$highlightHotbarItem(GuiGraphicsExtractor graphics, LivingEntity entity, ItemStack stack, int x,
            int y, int seed, Operation<Void> original) {
        ItemHighlights.draw(graphics::fill, stack, x, y, true);
        original.call(graphics, entity, stack, x, y, seed);
    }
}
