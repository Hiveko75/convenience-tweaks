package io.github.hiveko.conveniencetweaks.mixin.stats;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import io.github.hiveko.conveniencetweaks.StatsSearch;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.stats.StatType;
import net.minecraft.world.item.ItemStack;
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
    private List<Object> convenienceTweaks$allRows = List.of();

    @Unique
    private final Map<Object, String> convenienceTweaks$names = new IdentityHashMap<>();

    @Inject(method = "<init>", at = @At("RETURN"))
    private void convenienceTweaks$keepRows(CallbackInfo ci) {
        convenienceTweaks$allRows = new ArrayList<>(((AbstractSelectionList<?>) (Object) this).children());
        StatsSearch.register(this);
    }

    @Override
    public void convenienceTweaks$applySearch(String query) {
        List<Object> shown = new ArrayList<>();
        for (Object row : convenienceTweaks$allRows) {
            if (!(row instanceof ItemRowAccessor item) || StatsSearch.isBlank(query)) {
                shown.add(row); // the column header, or every row when there is no search text
                continue;
            }
            String name = convenienceTweaks$names.computeIfAbsent(row,
                    r -> StatsSearch.searchText(new ItemStack(item.convenienceTweaks$item()).getHoverName()));
            if (StatsSearch.matches(name, query)) shown.add(row);
        }
        convenienceTweaks$show(shown);
        if (sortColumn != null) sortItems(itemStatSorter);
    }

    @Unique
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void convenienceTweaks$show(List<Object> rows) {
        AbstractSelectionList list = (AbstractSelectionList) (Object) this;
        list.replaceEntries((Collection) rows);
        list.setScrollAmount(0);
    }
}
