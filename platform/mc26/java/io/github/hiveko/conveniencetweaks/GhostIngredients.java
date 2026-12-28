package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;

import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostSlotAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostSlotsAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeBookComponentAccessor;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.GhostSlots;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.gui.screens.recipebook.RecipeCollection;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;

/**
 * Ghost ingredient recipes (1.21.11 and 26.x): finds the recipe for the missing ingredient shown in a slot of the
 * crafting grid. Only recipes this recipe book can place are searched (its own tabs), and a recipe the player can
 * craft right now is preferred over one that is missing ingredients itself. Same idea as Client Tweaks'
 * "Navigate to ghost ingredients" (BlayTheNinth), written here on its own.
 */
public final class GhostIngredients {
    private GhostIngredients() {}

    /** A recipe and the recipe book collection it belongs to. */
    public record Found(RecipeCollection collection, RecipeDisplayId id) {}

    /**
     * The items a ghost ingredient in this slot of the crafting grid can be (one, or several for a group such as
     * "any planks"), with the displayed item first. Returns an empty list when there is no usable ingredient.
     */
    public static List<ItemStack> ghostItemsIn(RecipeBookComponent<?> book, Slot slot) {
        if (book == null || slot == null || slot.hasItem()) {
            return List.of(); // a real item covers the ghost one
        }
        GhostSlots ghostSlots = ((RecipeBookComponentAccessor) book).convenienceTweaks$ghostSlots();
        if (ghostSlots == null) {
            return List.of();
        }
        GhostSlotsAccessor ghosts = (GhostSlotsAccessor) ghostSlots;
        Object ghost = ghosts.convenienceTweaks$ingredients().get(slot);
        if (ghost == null || ((GhostSlotAccessor) ghost).convenienceTweaks$isResultSlot()) {
            return List.of();
        }
        List<ItemStack> items = new ArrayList<>();
        ItemStack shown = ((GhostSlotAccessor) ghost).convenienceTweaks$getItem(ghosts.convenienceTweaks$slotSelectTime().currentIndex());
        if (shown != null && !shown.isEmpty()) {
            items.add(shown);
        }
        for (ItemStack item : ((GhostSlotAccessor) ghost).convenienceTweaks$items()) {
            if (item != null && !item.isEmpty() && items.stream().noneMatch(i -> ItemStack.isSameItemSameComponents(i, item))) {
                items.add(item);
            }
        }
        return items;
    }

    /**
     * The recipe that makes one of these items (from {@link #ghostItemsIn}), or null when the open recipe book has none.
     * Only recipes this recipe book can place are searched (its own tabs). A recipe the player can craft right now
     * wins; otherwise one for the item shown in the slot, otherwise the first one found.
     */
    public static Found recipeFor(RecipeBookComponent<?> book, List<ItemStack> items, Level level) {
        if (book == null || items == null || items.isEmpty() || level == null) {
            return null;
        }
        RecipeBookComponentAccessor component = (RecipeBookComponentAccessor) book;
        ClientRecipeBook recipes = component.convenienceTweaks$book();
        if (recipes == null) {
            return null;
        }
        ContextMap context = SlotDisplayContext.fromLevel(level);
        return chooseRecipe(component, recipes, items, context);
    }

    private static Found chooseRecipe(RecipeBookComponentAccessor component, ClientRecipeBook recipes,
            List<ItemStack> items, ContextMap context) {
        ItemStack shown = items.get(0);
        Found forShown = null;
        Found firstMatch = null;
        // ANY includes missing ingredients, but only among recipes selected for this grid.
        for (RecipeCollection collection : collectionsOf(component, recipes)) {
            for (RecipeDisplayEntry entry : collection.getSelectedRecipes(RecipeCollection.CraftableStatus.ANY)) {
                for (ItemStack result : entry.resultItems(context)) {
                    ItemStack match = matchingIngredient(result, items);
                    if (match == null) {
                        continue;
                    }
                    Found found = new Found(collection, entry.id());
                    if (collection.isCraftable(entry.id())) {
                        return found;
                    }
                    if (forShown == null && match == shown) {
                        forShown = found;
                    }
                    if (firstMatch == null) {
                        firstMatch = found;
                    }
                    break;
                }
            }
        }
        return forShown != null ? forShown : firstMatch;
    }

    /** Return the ingredient itself so the caller can recognise the displayed choice by identity. */
    private static ItemStack matchingIngredient(ItemStack result, List<ItemStack> items) {
        for (ItemStack item : items) {
            if (ItemStack.isSameItemSameComponents(result, item)) return item;
        }
        return null;
    }

    /** The collection that holds a recipe, or null (for going back to a recipe placed earlier). */
    public static Found find(RecipeBookComponent<?> book, RecipeDisplayId id) {
        if (book == null || id == null) {
            return null;
        }
        RecipeBookComponentAccessor component = (RecipeBookComponentAccessor) book;
        ClientRecipeBook recipes = component.convenienceTweaks$book();
        if (recipes == null) {
            return null;
        }
        // ANY includes missing ingredients, but only among recipes selected for this grid.
        for (RecipeCollection collection : collectionsOf(component, recipes)) {
            for (RecipeDisplayEntry entry : collection.getSelectedRecipes(RecipeCollection.CraftableStatus.ANY)) {
                if (id.equals(entry.id())) {
                    return new Found(collection, id);
                }
            }
        }
        return null;
    }

    private static Set<RecipeCollection> collectionsOf(RecipeBookComponentAccessor component, ClientRecipeBook recipes) {
        Set<RecipeCollection> all = new LinkedHashSet<>();
        List<RecipeBookComponent.TabInfo> tabs = component.convenienceTweaks$tabInfos();
        if (tabs != null) {
            for (RecipeBookComponent.TabInfo tab : tabs) {
                all.addAll(recipes.getCollection(tab.category()));
            }
        }
        return all;
    }
}
