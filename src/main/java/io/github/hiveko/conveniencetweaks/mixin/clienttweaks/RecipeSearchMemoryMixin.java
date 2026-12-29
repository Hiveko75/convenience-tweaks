package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import io.github.hiveko.conveniencetweaks.RecipeSearch;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The version adapter supplies the menu type and refresh policy on the same recipe book. */
@Mixin(RecipeBookComponent.class)
public abstract class RecipeSearchMemoryMixin {
    @Shadow private EditBox searchBox;

    @Inject(method = "initVisuals", at = @At("TAIL"))
    private void convenienceTweaks$restore(CallbackInfo ci) {
        RecipeSearch.Book book = (RecipeSearch.Book) this;
        if (RecipeSearch.restore(book.convenienceTweaks$type(), searchBox)) book.convenienceTweaks$refresh();
    }

    @Inject(method = "checkSearchStringUpdate", at = @At("TAIL"))
    private void convenienceTweaks$save(CallbackInfo ci) {
        RecipeSearch.Book book = (RecipeSearch.Book) this;
        RecipeSearch.save(book.convenienceTweaks$type(), searchBox);
    }
}
