package io.github.hiveko.conveniencetweaks;

import java.lang.ref.WeakReference;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Search in statistics ({@code stats_search}): a search box next to Done on the statistics screen filters its three
 * lists (General, Items, Mobs) by the names shown in them, ignoring case. Each list keeps all of its rows from when
 * the game built it and shows the matching ones ({@code mixin.stats}); the open tab and the item list's sort order
 * stay as they are. The text is kept while the screen is open (also when the game rebuilds the lists, for example
 * after a resize) and starts empty each time the screen is opened. Not in 1.21.1, whose statistics screen is the older
 * kind without tabs ({@link GameCompat#STATS_TABS}).
 */
public final class StatsSearch {
    /** A statistics list that can show only the rows whose name contains the search text. */
    public interface SearchableList {
        void convenienceTweaks$applySearch(String query);
    }

    private static String query = "";
    /** The current list of each kind; the game builds new ones when the statistics arrive or the screen is resized. */
    private static final Map<Class<?>, WeakReference<SearchableList>> LISTS = new LinkedHashMap<>();

    private StatsSearch() {}

    /** A new statistics screen: no search text, no lists yet. */
    public static void reset() {
        query = "";
        LISTS.clear();
    }

    public static String query() {
        return query;
    }

    /** A list the game has just built: remembered, and filtered at once if there is search text. */
    public static void register(SearchableList list) {
        LISTS.put(list.getClass(), new WeakReference<>(list));
        if (!query.isEmpty()) list.convenienceTweaks$applySearch(query);
    }

    /** The search box changed. */
    public static void setQuery(String text) {
        query = text == null ? "" : text;
        for (WeakReference<SearchableList> ref : LISTS.values()) {
            SearchableList list = ref.get();
            if (list != null) list.convenienceTweaks$applySearch(query);
        }
    }

    /** Whether a shown name contains the search text, ignoring case and spaces around the text. */
    public static boolean matches(String name, String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return q.isEmpty() || (name != null && name.toLowerCase(Locale.ROOT).contains(q));
    }
}
