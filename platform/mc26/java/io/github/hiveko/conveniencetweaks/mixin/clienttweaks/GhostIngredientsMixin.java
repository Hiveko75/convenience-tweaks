package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.hiveko.conveniencetweaks.GhostIngredients;
import io.github.hiveko.conveniencetweaks.KeyBinds;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ghost ingredient recipes (1.21.11 to 26.3): a left click on a missing ingredient in the crafting grid places that
 * ingredient's recipe, the same as clicking it in the recipe book (Shift places as many as possible). The "back" key
 * ({@code KeyBinds.ghostBack}, Backspace at first, changeable in Controls) goes back to the recipe before, while the
 * recipe book's search field is not being typed in. A mouse binding also works while the search field has focus.
 * History starts empty each time a crafting screen opens. 26.4 has its own version.
 */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class GhostIngredientsMixin {
    @Unique private final Deque<RecipeDisplayId> convenienceTweaks$history = new ArrayDeque<>();

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$clickGhost(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!Tweaks.ghostIngredientRecipes()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.containerMenu.getCarried().isEmpty()) {
            return; // an item on the cursor goes into the slot as usual
        }
        KeyMapping back = KeyBinds.ghostBack();
        if (back != null && back.matchesMouse(event) && convenienceTweaks$goBack(false)) {
            cir.setReturnValue(true);
            return;
        }
        if (event.button() == InputConstants.MOUSE_BUTTON_LEFT && convenienceTweaks$openIngredient(mc, event)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private boolean convenienceTweaks$openIngredient(Minecraft mc, MouseButtonEvent event) {
        RecipeBookComponent<?> book = convenienceTweaks$book();
        if (book == null) return false;
        List<ItemStack> ghost = GhostIngredients.ghostItemsIn(book,
                ((HoveredSlotAccessor) this).convenienceTweaks$hoveredSlot(event.x(), event.y()));
        if (ghost.isEmpty()) return false;
        GhostIngredients.Found found = GhostIngredients.recipeFor(book, ghost, mc.level);
        if (found == null) {
            return true; // no crafting recipe for it (a smelted item, say): the ghost recipe stays
        }
        RecipeDisplayId current = ((RecipeBookComponentAccessor) book).convenienceTweaks$lastPlacedRecipe();
        if (current != null && !current.equals(found.id())) {
            convenienceTweaks$history.push(current);
        }
        ((RecipePlaceInvoker) book).convenienceTweaks$tryPlaceRecipe(found.collection(), found.id(), event.hasShiftDown());
        return true;
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$back(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        KeyMapping back = KeyBinds.ghostBack();
        if (Tweaks.ghostIngredientRecipes() && back != null && back.matches(event) && convenienceTweaks$goBack(true)) {
            cir.setReturnValue(true);
        }
    }

    @Unique
    private boolean convenienceTweaks$goBack(boolean keyboardInput) {
        if (convenienceTweaks$history.isEmpty()) return false;
        RecipeBookComponent<?> book = convenienceTweaks$book();
        if (book == null) return false;
        if (keyboardInput) {
            EditBox search = ((RecipeBookComponentAccessor) book).convenienceTweaks$searchBox();
            if (search != null && search.isFocused()) return false; // Backspace edits the search text
        }
        GhostIngredients.Found previous = GhostIngredients.find(book, convenienceTweaks$history.pop());
        if (previous == null) return false;
        ((RecipePlaceInvoker) book).convenienceTweaks$tryPlaceRecipe(previous.collection(), previous.id(), false);
        return true;
    }

    /** The recipe book of this screen when it is open and usable, else null. */
    @Unique
    private RecipeBookComponent<?> convenienceTweaks$book() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || mc.player == null || mc.player.isSpectator()) {
            return null;
        }
        RecipeBookComponent<?> book = ((AbstractRecipeBookScreenAccessor) this).convenienceTweaks$recipeBook();
        return book != null && book.isVisible() ? book : null;
    }
}
