package io.github.hiveko.conveniencetweaks.mixin.worldfilter;

import java.util.List;

import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

/**
 * World version filter: lists the read worlds again with the same search text. The game's updateFilter does nothing
 * when the text hasn't changed, so a new version choice needs fillLevels itself. The same members in every supported
 * version.
 */
@Mixin(WorldSelectionList.class)
public interface WorldListAccessor {
    @Accessor("currentlyDisplayedLevels")
    List<LevelSummary> convenienceTweaks$levels();

    @Accessor("filter")
    String convenienceTweaks$filter();

    @Invoker("fillLevels")
    void convenienceTweaks$fillLevels(String filter, List<LevelSummary> levels);
}
