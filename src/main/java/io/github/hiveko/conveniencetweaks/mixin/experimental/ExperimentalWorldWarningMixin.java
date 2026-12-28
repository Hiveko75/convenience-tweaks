package io.github.hiveko.conveniencetweaks.mixin.experimental;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.mojang.serialization.Lifecycle;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * No experimental warnings, creating and opening worlds: the game asks before it creates a world with
 * experimental settings, and offers a backup before it opens one. With the switch on, the world's settings count as
 * stable in both checks, so the world is created or opened at once. The backup question for worlds made with the
 * old "Customized" world type stays.
 */
@Mixin(WorldOpenFlows.class)
public abstract class ExperimentalWorldWarningMixin {
    @ModifyVariable(method = "confirmWorldCreation", at = @At("HEAD"), argsOnly = true)
    // Called by Mixin. skipcq: JAVA-W0324
    private static Lifecycle convenienceTweaks$stableOnCreate(Lifecycle lifecycle) {
        return Tweaks.noExperimentalWarnings() ? Lifecycle.stable() : lifecycle;
    }

    @ModifyExpressionValue(method = "openWorldCheckWorldStemCompatibility", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/WorldData;worldGenSettingsLifecycle()Lcom/mojang/serialization/Lifecycle;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private Lifecycle convenienceTweaks$stableOnOpen(Lifecycle lifecycle) {
        return Tweaks.noExperimentalWarnings() ? Lifecycle.stable() : lifecycle;
    }
}
