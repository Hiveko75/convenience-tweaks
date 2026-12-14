package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import java.util.ArrayDeque;
import java.util.Deque;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.hiveko.conveniencetweaks.GhostIngredients;
import io.github.hiveko.conveniencetweaks.KeyBinds;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.inventory.AbstractRecipeBookScreen;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Ghost ingredient recipes, 26.4: as {@code GhostIngredientsMixin}, but 26.4 finds the slot under the mouse through a
 * slot widget, and placing a recipe returns nothing.
 */
@Mixin(AbstractRecipeBookScreen.class)
public abstract class GhostIngredients264Mixin {
    @Unique private final Deque<RecipeDisplayId> convenienceTweaks$history = new ArrayDeque<>();

    @Inject(method = "mouseClicked", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$clickGhost(MouseButtonEvent event, boolean doubleClick, CallbackInfoReturnable<Boolean> cir) {
        if (!Tweaks.ghostIngredientRecipes() || event.button() != InputConstants.MOUSE_BUTTON_LEFT) {
            return;
        }
        RecipeBookComponent<?> book = convenienceTweaks$book();
        if (book == null) {
            return;
        }
        SlotWidget hovered = ((HoveredSlot264Invoker) this).convenienceTweaks$getHoveredSlot();
        GhostIngredients.Found found = GhostIngredients.recipeForGhostIn(book,
                hovered == null ? null : hovered.slot(), Minecraft.getInstance().level);
        if (found == null) {
            return;
        }
        RecipeDisplayId current = ((RecipeBookComponentAccessor) book).convenienceTweaks$lastPlacedRecipe();
        if (current != null && !current.equals(found.id())) {
            convenienceTweaks$history.push(current);
        }
        ((RecipePlace264Invoker) book).convenienceTweaks$tryPlaceRecipe(found.collection(), found.id(), event.hasShiftDown());
        cir.setReturnValue(true);
    }

    @Inject(method = "keyPressed", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$back(KeyEvent event, CallbackInfoReturnable<Boolean> cir) {
        KeyMapping back = KeyBinds.ghostBack();
        if (!Tweaks.ghostIngredientRecipes() || back == null || !back.matches(event)
                || convenienceTweaks$history.isEmpty()) {
            return;
        }
        RecipeBookComponent<?> book = convenienceTweaks$book();
        if (book == null) {
            return;
        }
        EditBox search = ((RecipeBookComponentAccessor) book).convenienceTweaks$searchBox();
        if (search != null && search.isFocused()) {
            return; // the key (Backspace at first) edits the search text
        }
        GhostIngredients.Found previous = GhostIngredients.find(book, convenienceTweaks$history.pop());
        if (previous != null) {
            ((RecipePlace264Invoker) book).convenienceTweaks$tryPlaceRecipe(previous.collection(), previous.id(), false);
            cir.setReturnValue(true);
        }
    }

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
