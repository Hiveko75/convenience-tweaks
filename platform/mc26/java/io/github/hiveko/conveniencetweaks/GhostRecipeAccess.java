package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.inventory.Slot;

/** The two recipe screen operations whose signatures changed in 26.4. */
public interface GhostRecipeAccess {
    Slot convenienceTweaks$ingredientSlot(MouseButtonEvent event);

    void convenienceTweaks$placeIngredient(RecipeBookComponent<?> book, GhostIngredients.Found recipe, boolean all);
}
