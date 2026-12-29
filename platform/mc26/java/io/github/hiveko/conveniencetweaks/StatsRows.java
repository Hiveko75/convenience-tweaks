package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.gui.components.AbstractSelectionList;

/** Keep the full set of statistics even when only some rows are visible. */
public final class StatsRows {
    private StatsRows() {}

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
