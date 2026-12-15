package io.github.hiveko.conveniencetweaks.mixin.options;

import java.io.File;
import java.util.Map;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.GameCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import io.github.hiveko.conveniencetweaks.UnusedOptions;
import net.minecraft.client.Options;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Keep unused options: notes the options as {@code load} has them after the game's version upgrade ({@code dataFix}),
 * and after {@code save} writes back the ones the save left out ({@link UnusedOptions}). The names are the same in
 * every supported version; reading the loaded values differs ({@link GameCompat#optionLines}). The switch is read at
 * save time, not at load, so the game's options are loaded before Convenience Tweaks' own settings are needed. Not
 * applied when Remember My Txt is installed ({@code MixinPlugin}).
 */
@Mixin(Options.class)
public abstract class KeepUnusedOptionsMixin {
    @Shadow
    @Final
    private File optionsFile;

    @Unique
    private Map<String, String> convenienceTweaks$loadedOptions = Map.of();

    @ModifyExpressionValue(method = "load", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/Options;dataFix(Lnet/minecraft/nbt/CompoundTag;)Lnet/minecraft/nbt/CompoundTag;"))
    private CompoundTag convenienceTweaks$noteLoadedOptions(CompoundTag options) {
        convenienceTweaks$loadedOptions = GameCompat.optionLines(options);
        return options;
    }

    @Inject(method = "save", at = @At("RETURN"))
    private void convenienceTweaks$keepUnusedOptions(CallbackInfo ci) {
        if (Tweaks.keepUnusedOptions()) UnusedOptions.writeBack(optionsFile, convenienceTweaks$loadedOptions);
    }
}
