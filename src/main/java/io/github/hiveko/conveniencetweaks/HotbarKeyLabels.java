package io.github.hiveko.conveniencetweaks;

import java.util.Locale;
import java.util.Map;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;

/**
 * Key overlay ({@code key_overlay}): each hotbar slot shows the key that selects it, small, in its top left or top
 * right corner. The look is fixed at what the Vanilla Finest packs set for Key Overlay: light grey (#CCCCCC), no
 * shadow, no background, scale 0.7, two pixels outside the item on the chosen side and one pixel above it, on every
 * slot including the selected one. A top right label ends where a top left one starts, mirrored around the item.
 * <p>
 * Common keys have fixed abbreviations in every language. Space is SPC, the left and right Shift, Ctrl and Alt
 * are LSH, RSH, LCT, RCT, LAL and RAL, Enter ENT, Escape ESC, Tab TAB,
 * Caps Lock CAP, Backspace BSP, F keys F1 and so on, number pad keys their number, mouse buttons LMB, RMB, MMB or M4
 * and up. Other keys show the game's translated name, cut to three characters. A label is refreshed when the slot's
 * binding changes or the game reloads its translations. Each version's {@code mixin.keyoverlay} hook draws
 * the labels after the hotbar's items.
 */
public final class HotbarKeyLabels {
    public static final int COLOUR = 0xFFCCCCCC;
    public static final float SCALE = 0.7F;

    private static final Map<String, String> ABBREVIATIONS = Map.ofEntries(
            Map.entry("key.keyboard.space", "SPC"),
            Map.entry("key.keyboard.left.shift", "LSH"),
            Map.entry("key.keyboard.right.shift", "RSH"),
            Map.entry("key.keyboard.left.control", "LCT"),
            Map.entry("key.keyboard.right.control", "RCT"),
            Map.entry("key.keyboard.left.alt", "LAL"),
            Map.entry("key.keyboard.right.alt", "RAL"),
            Map.entry("key.keyboard.enter", "ENT"),
            Map.entry("key.keyboard.keypad.enter", "ENT"),
            Map.entry("key.keyboard.escape", "ESC"),
            Map.entry("key.keyboard.tab", "TAB"),
            Map.entry("key.keyboard.caps.lock", "CAP"),
            Map.entry("key.keyboard.backspace", "BSP"),
            Map.entry("key.mouse.left", "LMB"),
            Map.entry("key.mouse.right", "RMB"),
            Map.entry("key.mouse.middle", "MMB"));

    private static final Language[] LANGUAGES = new Language[9];
    private static final String[] KEYS = new String[9];
    private static final String[] LABELS = new String[9];

    private HotbarKeyLabels() {}

    /** The label of a hotbar slot (0 to 8), or "" when its key is not bound. */
    public static String label(Minecraft mc, int slot) {
        KeyMapping key = mc.options.keyHotbarSlots[slot];
        String saved = key.saveString();
        Language language = Language.getInstance();
        if (language != LANGUAGES[slot] || !saved.equals(KEYS[slot])) {
            LABELS[slot] = make(key, saved);
            KEYS[slot] = saved;
            LANGUAGES[slot] = language;
        }
        return LABELS[slot];
    }

    /** Whether the labels go to the right corner (key_overlay = top_right). */
    public static boolean right() {
        return "top_right".equals(Tweaks.keyOverlay());
    }

    /** The left edge of a label: the hotbar is 182 wide and centred, the first item 3 in from its edge, 20 apart. */
    public static int x(int guiWidth, int slot, int scaledTextWidth, boolean right) {
        int item = (guiWidth - 182) / 2 + 3 + slot * 20;
        return right ? item + 18 - scaledTextWidth : item - 2;
    }

    /** The top edge of a label: one pixel above the items, which sit 19 above the bottom of the screen. */
    public static int y(int guiHeight) {
        return guiHeight - 20 - 1;
    }

    private static String make(KeyMapping key, String saved) {
        if (key.isUnbound()) return "";
        String abbreviation = ABBREVIATIONS.get(saved);
        if (abbreviation != null) return abbreviation;
        String keypad = numberAfter(saved, "key.keyboard.keypad.");
        if (keypad != null) return keypad;
        String function = numberAfter(saved, "key.keyboard.f");
        if (function != null) return "F" + function;
        String mouse = numberAfter(saved, "key.mouse.");
        if (mouse != null) return "M" + mouse;
        String name = key.getTranslatedKeyMessage().getString().strip();
        if (name.codePointCount(0, name.length()) > 3) name = name.substring(0, name.offsetByCodePoints(0, 3));
        return name.toUpperCase(Locale.ROOT);
    }

    private static String numberAfter(String saved, String prefix) {
        if (!saved.startsWith(prefix) || saved.length() == prefix.length()) return null;
        for (int i = prefix.length(); i < saved.length(); i++) {
            if (!Character.isDigit(saved.charAt(i))) return null;
        }
        return saved.substring(prefix.length());
    }
}
