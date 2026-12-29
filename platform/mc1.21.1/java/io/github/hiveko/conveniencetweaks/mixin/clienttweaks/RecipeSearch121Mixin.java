package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import io.github.hiveko.conveniencetweaks.RecipeSearch;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Keep searches, recipe book, 1.21.1 (the old recipe book): as {@code RecipeSearchMixin} of the newer versions. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeSearch121Mixin implements RecipeSearch.Book {
    @Shadow private EditBox searchBox;
    @Shadow protected RecipeBookMenu<?, ?> menu;

    @Shadow
    private void checkSearchStringUpdate() {
        throw new AssertionError(); // replaced by the game's own method
    }

    @Shadow
    public abstract boolean isVisible();

    @Override
    public void convenienceTweaks$refresh() {
        checkSearchStringUpdate();
    }

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$rightClickClears(double mouseX, double mouseY, int button,
                                               CallbackInfoReturnable<Boolean> cir) {
        if (Tweaks.keepSearches() && RecipeSearch.clear(searchBox, button, mouseX, mouseY,
                () -> isVisible())) {
            searchBox.setFocused(true);
            checkSearchStringUpdate();
            cir.setReturnValue(true);
        }
    }

    @Override
    public RecipeBookType convenienceTweaks$type() {
        return menu == null ? null : menu.getRecipeBookType();
    }
}
