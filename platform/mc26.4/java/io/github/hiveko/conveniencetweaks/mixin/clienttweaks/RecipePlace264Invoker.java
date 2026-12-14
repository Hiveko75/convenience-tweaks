package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** Places a recipe the way a click on it in the recipe book does (26.4, returns nothing). */
@Mixin(RecipeBookComponent.class)
public interface RecipePlace264Invoker {
    @Invoker("tryPlaceRecipe")
    void convenienceTweaks$tryPlaceRecipe(RecipeCollection collection, RecipeDisplayId id, boolean placeAll);
}
