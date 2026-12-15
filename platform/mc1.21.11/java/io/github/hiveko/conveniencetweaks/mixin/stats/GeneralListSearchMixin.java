package io.github.hiveko.conveniencetweaks.mixin.stats;

import java.util.ArrayList;
import java.util.Collection;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;

import io.github.hiveko.conveniencetweaks.StatsSearch;
import net.minecraft.client.gui.components.AbstractSelectionList;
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
            if (!(row instanceof GeneralEntryAccessor entry)) continue;
            if (StatsSearch.isBlank(query)) {
                shown.add(row);
                continue;
            }
            String name = convenienceTweaks$names.computeIfAbsent(row,
                    r -> StatsSearch.searchText(entry.convenienceTweaks$statDisplay()));
            if (StatsSearch.matches(name, query)) shown.add(row);
        }
        convenienceTweaks$show(shown);
    }

    @Unique
    @SuppressWarnings({"unchecked", "rawtypes"})
    private void convenienceTweaks$show(List<Object> rows) {
        AbstractSelectionList list = (AbstractSelectionList) (Object) this;
        list.replaceEntries((Collection) rows);
        list.setScrollAmount(0);
    }
}
