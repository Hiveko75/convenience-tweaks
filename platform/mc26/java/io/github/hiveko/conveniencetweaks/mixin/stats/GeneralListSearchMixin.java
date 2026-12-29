package io.github.hiveko.conveniencetweaks.mixin.stats;

import io.github.hiveko.conveniencetweaks.StatsSearch;
import io.github.hiveko.conveniencetweaks.StatsRows;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Search in statistics: the General list, by the stat names (worked out once per row, on the first search). The rows
 * are kept as the game built them; a search shows the matching ones with {@code replaceEntries} and scrolls back to the
 * top ({@link StatsSearch}).
 */
@Mixin(targets = "net.minecraft.client.gui.screens.achievement.StatsScreen$GeneralStatisticsList")
public abstract class GeneralListSearchMixin implements StatsSearch.SearchableList {
    @Unique
    private StatsRows convenienceTweaks$rows;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void convenienceTweaks$keepRows(CallbackInfo ci) {
        convenienceTweaks$rows = new StatsRows(this);
    }

    @Override
    public void convenienceTweaks$applySearch(String query) {
        StatsRows.show(this, convenienceTweaks$rows.filter(query, GeneralEntryAccessor.class, false,
                GeneralEntryAccessor::convenienceTweaks$statDisplay));
    }
}
