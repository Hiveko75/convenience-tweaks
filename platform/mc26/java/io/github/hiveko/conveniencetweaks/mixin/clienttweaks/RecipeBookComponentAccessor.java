package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import java.util.List;

import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** The recipe book's ghost slots, recipes, tabs, search field and last placed recipe (1.21.11 and 26.x). */
@Mixin(RecipeBookComponent.class)
public interface RecipeBookComponentAccessor {
    @Accessor("ghostSlots")
    GhostSlots convenienceTweaks$ghostSlots();

    @Accessor("book")
    ClientRecipeBook convenienceTweaks$book();

    @Accessor("tabInfos")
    List<RecipeBookComponent.TabInfo> convenienceTweaks$tabInfos();

    @Accessor("searchBox")
    EditBox convenienceTweaks$searchBox();

    @Accessor("lastPlacedRecipe")
    RecipeDisplayId convenienceTweaks$lastPlacedRecipe();
}
