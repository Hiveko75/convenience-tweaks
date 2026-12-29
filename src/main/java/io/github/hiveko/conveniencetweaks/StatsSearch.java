package io.github.hiveko.conveniencetweaks;

import java.lang.ref.WeakReference;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Supplier;

import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;

/**
 * Search in statistics ({@code stats_search}): a search box next to Done on the statistics screen filters its three
 * lists (General, Items, Mobs) by the names shown in them, ignoring case. Each list keeps all of its rows from when the
 * game built it and shows the matching ones ({@code mixin.stats}); the open tab and the item list's sort order stay as
 * they are. The text is kept while the screen is open (also when the game rebuilds the lists, for example after a
 * resize) and starts empty each time the screen is opened. With Language Reload's multilingual search, a row also
 * matches by its name in the other selected languages ({@link SearchLanguages}). Not in 1.21.1, whose statistics screen
 * is the older kind without tabs ({@link GameCompat#STATS_TABS}).
 */
public final class StatsSearch {
    /** A statistics list that can show only the rows whose name contains the search text. */
    public interface SearchableList {
        void convenienceTweaks$applySearch(String query);
    }

    /** The search text for one list, valid until the game next loads translations. */
    public static final class RowNames {
        private final Map<Object, String> names = new IdentityHashMap<>();
        private Language language = Language.getInstance();

        public String get(Object row, Supplier<Component> displayName) {
            Language current = Language.getInstance();
            if (current != language) {
                names.clear();
                language = current;
            }
            String name = names.get(row);
            if (name == null) {
                name = searchText(displayName.get());
                names.put(row, name);
            }
            return name;
        }
    }

    private static String query = "";
    /** The current list of each kind; the game builds new ones when the statistics arrive or the screen is resized. */
    private static final Map<Class<?>, WeakReference<SearchableList>> LISTS = new LinkedHashMap<>();

    private StatsSearch() {}

    /** A new statistics screen: no search text, no lists yet. */
    public static void reset() {
        query = "";
        LISTS.clear();
        SearchLanguages.recheck();
    }

    public static String query() {
        return query;
    }

    /** Leave new lists intact until the game has checked which tabs contain statistics. */
    public static void register(SearchableList list) {
        LISTS.put(list.getClass(), new WeakReference<>(list));
    }

    /** Restore a search entered while waiting for the server or before a screen rebuild. */
    public static void listsReady() {
        if (!isBlank(query)) applyQuery();
    }

    /** The search box changed. */
    public static void setQuery(String text) {
        query = text == null ? "" : text;
        applyQuery();
    }

    private static void applyQuery() {
        for (WeakReference<SearchableList> ref : LISTS.values()) {
            SearchableList list = ref.get();
            if (list != null) list.convenienceTweaks$applySearch(query);
        }
    }

    /** Whether there is no search text to filter by, so every row is shown. */
    public static boolean isBlank(String query) {
        return query.isBlank();
    }

    /**
     * The text a row is searched by, worked out once per row: its name as shown and, with Language Reload's
     * multilingual search, its name in each of the other selected languages, one per line. A name that isn't a plain
     * translated text (one key, no appended parts) is searched only as shown.
     */
    public static String searchText(Component shown) {
        String text = shown.getString();
        if (!(shown.getContents() instanceof TranslatableContents translatable) || !shown.getSiblings().isEmpty()) {
            return text;
        }
        StringBuilder result = new StringBuilder(text);
        for (Map<String, String> language : SearchLanguages.others()) {
            String other = translate(translatable, language);
            if (other != null && !other.equals(text)) result.append('\n').append(other);
        }
        return result.toString();
    }

    private static String translate(TranslatableContents translatable, Map<String, String> language) {
        String template = language.get(translatable.getKey());
        if (template == null) return null;
        Object[] args = translatable.getArgs();
        if (args.length == 0) return template;
        Object[] strings = new Object[args.length];
        for (int i = 0; i < args.length; i++) {
            strings[i] = args[i] instanceof Component component ? component.getString() : String.valueOf(args[i]);
        }
        try {
            return String.format(Locale.ROOT, template, strings);
        } catch (RuntimeException e) {
            return template;
        }
    }

    /** Whether a row's search text contains the search text, ignoring case and spaces around the text. */
    public static boolean matches(String text, String query) {
        String q = query.strip().toLowerCase(Locale.ROOT);
        return q.isEmpty() || (text != null && text.toLowerCase(Locale.ROOT).contains(q));
    }
}
