package io.github.hiveko.conveniencetweaks.mixin.worldfilter;

import java.util.List;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.WorldVersionFilter;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * World version filter, the world list ({@link WorldVersionFilter}): a world is listed only when it matches the search
 * text and the chosen version; the versions of the read worlds fill the drop-down list. The same methods in every
 * supported version.
 */
@Mixin(WorldSelectionList.class)
public abstract class WorldListFilterMixin {
    @ModifyReturnValue(method = "filterAccepts", at = @At("RETURN"))
    private boolean convenienceTweaks$filterVersion(boolean accepted, @Local(argsOnly = true) LevelSummary summary) {
        return accepted && WorldVersionFilter.accepts(summary);
    }

    @Inject(method = "handleNewLevels", at = @At("HEAD"))
    private void convenienceTweaks$collectVersions(List<LevelSummary> levels, CallbackInfo ci) {
        WorldVersionFilter.levelsLoaded(levels);
    }
}
