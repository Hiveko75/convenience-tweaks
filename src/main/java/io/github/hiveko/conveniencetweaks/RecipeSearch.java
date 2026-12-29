package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.RecipeBookType;

/** The recipe book refreshes via a responder on 26.4 and an explicit callback on older targets. */
public final class RecipeSearch {
    private RecipeSearch() {}

    public static boolean restore(RecipeBookType type, EditBox box) {
        if (!Tweaks.keepRecipeSearches() || box == null || type == null) return false;
        String kept = Tweaks.RECIPE_SEARCHES.get(type);
        if (kept == null || kept.equals(box.getValue())) return false;
        box.setValue(kept);
        return true;
    }

    public static void save(RecipeBookType type, EditBox box) {
        if (Tweaks.keepRecipeSearches() && box != null && type != null) {
            Tweaks.RECIPE_SEARCHES.put(type, box.getValue());
        }
    }
}
