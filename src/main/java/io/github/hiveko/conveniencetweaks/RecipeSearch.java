package io.github.hiveko.conveniencetweaks;

import java.util.function.BooleanSupplier;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.world.inventory.RecipeBookType;

/** The recipe book refreshes via a responder on 26.4 and an explicit callback on older targets. */
public final class RecipeSearch {
    private RecipeSearch() {}

    public interface Book {
        RecipeBookType convenienceTweaks$type();
        void convenienceTweaks$refresh();
    }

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

    /** Leave focus and refresh to the version-specific recipe book. */
    public static boolean clear(EditBox box, int button, double x, double y, BooleanSupplier visible) {
        if (button != InputConstants.MOUSE_BUTTON_RIGHT || !visible.getAsBoolean()) return false;
        var player = Minecraft.getInstance().player;
        if (player == null || player.isSpectator() || box == null || !box.isVisible() || !box.isMouseOver(x, y)) {
            return false;
        }
        box.setValue("");
        return true;
    }
}
