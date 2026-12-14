package io.github.hiveko.conveniencetweaks.mixin.experimental;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * No experimental warnings, world creation screen: choosing data packs that turn on experimental features does not
 * ask for confirmation first ({@code tryApplyNewDataPacks}'s "ask" argument is false). Not applied when Yeetus
 * Experimentus is installed ({@code MixinPlugin}).
 */
@Mixin(CreateWorldScreen.class)
public abstract class ExperimentalPacksWarningMixin {
    @ModifyVariable(method = "tryApplyNewDataPacks", at = @At("HEAD"), argsOnly = true)
    private boolean convenienceTweaks$noConfirmation(boolean askFirst) {
        return askFirst && !Tweaks.noExperimentalWarnings();
    }
}
