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
import net.minecraft.client.gui.components.inventory.SlotWidget;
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
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && !mc.player.containerMenu.getCarried().isEmpty()) {
            return; // an item on the cursor goes into the slot as usual
        }
        SlotWidget hovered = ((HoveredSlot264Invoker) this).convenienceTweaks$getHoveredSlot();
        List<ItemStack> ghost = GhostIngredients.ghostItemsIn(book, hovered == null ? null : hovered.slot());
        if (ghost.isEmpty()) {
            return;
        }
        GhostIngredients.Found found = GhostIngredients.recipeFor(book, ghost, mc.level);
        if (found == null) {
            cir.setReturnValue(true); // no crafting recipe for it (a smelted item, say): the ghost recipe stays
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
