package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;

import net.minecraft.network.chat.Component;

import net.minecraft.client.gui.components.AbstractSelectionList;

/** Keep the full set of statistics even when only some rows are visible. */
public final class StatsRows {
    private final StatsSearch.RowNames names = new StatsSearch.RowNames();
    private final List<Object> rows;

    public StatsRows(StatsSearch.SearchableList owner) {
        rows = snapshot(owner);
        StatsSearch.register(owner);
    }

    /** Item lists have a non-item header. Other lists only display accessible entries. */
    public <T> List<Object> filter(String query, Class<T> type, boolean retainHeader, Function<T, Component> title) {
        List<Object> shown = new ArrayList<>();
        boolean blank = StatsSearch.isBlank(query);
        for (Object row : rows) {
            if (!type.isInstance(row)) {
                if (retainHeader) shown.add(row);
            } else if (blank || StatsSearch.matches(names.get(row, () -> title.apply(type.cast(row))), query)) {
                shown.add(row);
            }
        }
        return shown;
    }

    public static List<Object> snapshot(StatsSearch.SearchableList owner) {
        return new ArrayList<>(((AbstractSelectionList<?>) owner).children());
    }

    @SuppressWarnings({"unchecked", "rawtypes"})
    public static void show(StatsSearch.SearchableList owner, List<Object> rows) {
        AbstractSelectionList list = (AbstractSelectionList) owner;
        list.replaceEntries(rows);
        list.setScrollAmount(0);
    }
}
