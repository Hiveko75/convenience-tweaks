package io.github.hiveko.conveniencetweaks.mixin.stats;

import java.util.Comparator;

import io.github.hiveko.conveniencetweaks.StatsSearch;
import io.github.hiveko.conveniencetweaks.StatsRows;
import net.minecraft.stats.StatType;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Search in statistics: the Items list, by the items' names (worked out once per row, on the first search). The column
 * header row with the sort buttons always stays. When a column is sorted, the shown rows are sorted again the way the
 * game sorts them. The rows are kept as the game built them; a search shows the matching ones with {@code
 * replaceEntries} and scrolls back to the top ({@link StatsSearch}).
 */
@Mixin(targets = "net.minecraft.client.gui.screens.achievement.StatsScreen$ItemStatisticsList")
public abstract class ItemListSearchMixin implements StatsSearch.SearchableList {
    @Shadow
    protected StatType<?> sortColumn;

    @Shadow
    @Final
    @SuppressWarnings("rawtypes")
    protected Comparator itemStatSorter;

    @Shadow
    @SuppressWarnings("rawtypes")
    protected abstract void sortItems(Comparator comparator);

    @Unique
    private StatsRows convenienceTweaks$rows;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void convenienceTweaks$keepRows(CallbackInfo ci) {
        convenienceTweaks$rows = new StatsRows(this);
    }

    @Override
    public void convenienceTweaks$applySearch(String query) {
        StatsRows.show(this, convenienceTweaks$rows.filter(query, ItemRowAccessor.class, true,
                item -> item.convenienceTweaks$item().getDefaultInstance().getHoverName()));
        if (sortColumn != null) sortItems(itemStatSorter);
    }
}
