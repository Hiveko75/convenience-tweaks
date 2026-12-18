package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.ToIntFunction;

import net.minecraft.network.chat.Component;
import net.minecraft.world.level.storage.LevelSummary;

/**
 * World version filter ({@code world_version_filter}): a button next to the search box of the world list opens a
 * drop-down list with "All" and every Minecraft version the worlds were last played in. The list shows only the worlds
 * of the chosen version; each time the world list opens, the running version is chosen, so a world from another
 * version is not opened (and upgraded) by mistake. Each version adds the button and the list to the screen
 * ({@code mixin.worldfilter}); this class keeps the choice, the versions found and the list's layout and drawing.
 * <p>
 * The drop-down list looks like Multi Key Bindings' profile menu (CC0): a dark box with a white edge, rows of 12
 * pixels, the chosen row in aqua, the others grey, the row under the mouse lit, a thin scroll bar when it doesn't fit.
 */
public final class WorldVersionFilter {
    private static final int ROW = 12;
    private static final int PAD = 4;
    private static final int TEXT_INSET = 6;
    private static final int MIN_WIDTH = 80;
    private static final int MAX_WIDTH = 160;
    private static final int MARGIN = 4;
    private static final int BACKGROUND = 0xF01A1A1A;
    private static final int EDGE = 0xFFFFFFFF;
    private static final int CHOSEN = 0xFF55FFFF;
    private static final int OTHER = 0xFFAAAAAA;
    private static final int HOVER = 0x40FFFFFF;
    private static final int SCROLL_BAR = 0x66FFFFFF;

    /** The chosen version name, or null for all versions. */
    private static String selected;
    /** The versions of the listed worlds, newest first; the running version is always among them. */
    private static List<String> versions = List.of();

    private static boolean open;
    private static int x, y, width, height, visibleRows, scroll;

    /** Draws with each version's graphics object. */
    public interface Draw {
        void fill(int x1, int y1, int x2, int y2, int argb);

        void text(String text, int x, int y, int argb);
    }

    private WorldVersionFilter() {}

    /** The world list was opened: the running version is chosen and the list is closed. */
    public static void screenOpened() {
        selected = GameCompat.currentVersionName();
        versions = List.of(selected);
        open = false;
        scroll = 0;
    }

    /** Whether a world is shown with the chosen version (always when the switch is off or "All" is chosen). */
    public static boolean accepts(LevelSummary summary) {
        if (!Tweaks.worldVersionFilter() || selected == null) return true;
        return selected.equals(summary.levelVersion().minecraftVersionName());
    }

    /** The game has read the worlds: their versions, newest first by data version. */
    public static void levelsLoaded(List<LevelSummary> levels) {
        Map<String, Integer> found = new HashMap<>();
        String current = GameCompat.currentVersionName();
        found.put(current, GameCompat.currentDataVersion());
        for (LevelSummary level : levels) {
            String name = level.levelVersion().minecraftVersionName();
            found.merge(name, GameCompat.levelDataVersion(level), Math::max);
        }
        List<String> sorted = new ArrayList<>(found.keySet());
        sorted.sort((a, b) -> {
            int byData = Integer.compare(found.get(b), found.get(a));
            return byData != 0 ? byData : b.compareTo(a);
        });
        versions = List.copyOf(sorted);
    }

    /** The button's text: "Version: 26.4 ▼", or the word for all versions. */
    public static Component buttonLabel() {
        return Component.translatable("selectWorld.version").append(" ").append(rowLabel(selected)).append(" ▼");
    }

    private static Component rowLabel(String version) {
        if (version == null) return Component.translatable("convenience-tweaks.world_filter.all");
        if (version.isEmpty()) return Component.translatable("selectWorld.versionUnknown");
        return Component.literal(version);
    }

    public static boolean isOpen() {
        return open;
    }

    /** Opens the list under the button (x, y, width, height), or closes it when it is open. */
    public static void toggle(int buttonX, int buttonY, int buttonWidth, int buttonHeight, int screenWidth,
            int screenHeight, ToIntFunction<String> textWidth) {
        if (open) {
            open = false;
            return;
        }
        int w = buttonWidth;
        for (int i = 0; i <= versions.size(); i++) w = Math.max(w, textWidth.applyAsInt(row(i)) + TEXT_INSET * 2 + 4);
        width = Math.max(MIN_WIDTH, Math.min(MAX_WIDTH, w));
        int rows = versions.size() + 1;
        y = buttonY + buttonHeight + 1;
        visibleRows = Math.max(1, Math.min(rows, (screenHeight - MARGIN - y - PAD * 2) / ROW));
        height = visibleRows * ROW + PAD * 2;
        x = Math.max(MARGIN, Math.min(buttonX, screenWidth - MARGIN - width));
        scroll = Math.max(0, Math.min(indexOfSelected() - visibleRows + 1, rows - visibleRows));
        open = true;
    }

    public static void close() {
        open = false;
    }

    /** Whether the point is on the open list. */
    public static boolean contains(double mx, double my) {
        return open && mx >= x && mx < x + width && my >= y && my < y + height;
    }

    /**
     * A click while the list is open: a row chooses its version; any click closes the list. Returns true when the
     * choice changed (the world list has to be filtered again).
     */
    public static boolean click(double mx, double my) {
        boolean changed = false;
        int row = rowAt(mx, my);
        if (row >= 0) {
            String chosen = row == 0 ? null : versions.get(row - 1);
            changed = chosen == null ? selected != null : !chosen.equals(selected);
            selected = chosen;
        }
        open = false;
        return changed;
    }

    /** Scrolls the open list; true when the wheel was over it. */
    public static boolean scroll(double mx, double my, double amount) {
        if (!contains(mx, my)) return false;
        int max = Math.max(0, versions.size() + 1 - visibleRows);
        scroll = Math.max(0, Math.min(max, scroll - (int) Math.signum(amount)));
        return true;
    }

    /** Draws the open list; the caller puts it above the rest of the screen first. */
    public static void draw(Draw d, ToIntFunction<String> textWidth, int mouseX, int mouseY) {
        if (!open) return;
        d.fill(x, y, x + width, y + height, BACKGROUND);
        d.fill(x, y, x + width, y + 1, EDGE);
        d.fill(x, y + height - 1, x + width, y + height, EDGE);
        d.fill(x, y + 1, x + 1, y + height - 1, EDGE);
        d.fill(x + width - 1, y + 1, x + width, y + height - 1, EDGE);
        int hover = rowAt(mouseX, mouseY);
        int chosen = indexOfSelected();
        int rows = versions.size() + 1;
        for (int i = scroll; i < Math.min(rows, scroll + visibleRows); i++) {
            int ry = y + PAD + (i - scroll) * ROW;
            if (i == hover) d.fill(x + 1, ry, x + width - 1, ry + ROW, HOVER);
            String text = row(i);
            int room = width - TEXT_INSET * 2 - 4;
            if (textWidth.applyAsInt(text) > room) text = shorten(text, room, textWidth);
            d.text(text, x + TEXT_INSET, ry + 2, i == chosen ? CHOSEN : OTHER);
        }
        if (rows > visibleRows) {
            int track = height - PAD * 2;
            int bar = Math.max(6, track * visibleRows / rows);
            int top = y + PAD + (track - bar) * scroll / Math.max(1, rows - visibleRows);
            d.fill(x + width - 4, top, x + width - 2, top + bar, SCROLL_BAR);
        }
    }

    private static int rowAt(double mx, double my) {
        if (!contains(mx, my)) return -1;
        int i = (int) ((my - y - PAD) / ROW);
        if (my < y + PAD || i >= visibleRows) return -1;
        i += scroll;
        return i <= versions.size() ? i : -1;
    }

    private static String row(int i) {
        return rowLabel(i == 0 ? null : versions.get(i - 1)).getString();
    }

    private static int indexOfSelected() {
        return selected == null ? 0 : versions.indexOf(selected) + 1;
    }

    private static String shorten(String text, int room, ToIntFunction<String> textWidth) {
        while (!text.isEmpty() && textWidth.applyAsInt(text + "...") > room) text = text.substring(0, text.length() - 1);
        return text + "...";
    }
}
