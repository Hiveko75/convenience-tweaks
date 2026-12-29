package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import io.github.hiveko.conveniencetweaks.GhostIngredients;
import io.github.hiveko.conveniencetweaks.GhostRecipeAccess;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;

@Mixin(AbstractRecipeBookScreen.class)
public abstract class GhostRecipeAccessMixin implements GhostRecipeAccess {
    @Override
    public Slot convenienceTweaks$ingredientSlot(MouseButtonEvent event) {
        return ((HoveredSlotAccessor) this).convenienceTweaks$hoveredSlot(event.x(), event.y());
    }

    @Override
    public void convenienceTweaks$placeIngredient(RecipeBookComponent<?> book, GhostIngredients.Found recipe, boolean all) {
        ((RecipePlaceInvoker) book).convenienceTweaks$tryPlaceRecipe(recipe.collection(), recipe.id(), all);
    }
}
