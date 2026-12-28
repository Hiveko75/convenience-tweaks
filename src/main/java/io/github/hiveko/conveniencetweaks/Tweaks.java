package io.github.hiveko.conveniencetweaks;

import java.util.EnumMap;
import java.util.Map;
import java.util.function.BooleanSupplier;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.network.chat.Component;
import net.minecraft.world.inventory.RecipeBookType;

/**
 * Convenience Tweaks: small gameplay tweaks, each with its own switch in config/convenience-tweaks.properties
 * (all on by default except {@code pvp_mode} and {@code see_in_the_dark}; the file is written with every switch the first time the game starts):
 * <ul>
 *   <li>{@code keep_searches}: the creative inventory's and the recipe book's search keep their text until the game
 *       closes, and a right click on the search field empties it;</li>
 *   <li>{@code strip_logs_only_with_shift}: an axe strips a log (or wood, stem, hyphae, bamboo block) only while
 *       Shift is held;</li>
 *   <li>{@code double_doors}: opening or closing one door of a pair by hand also clicks the other door, from the
 *       client, so it works on servers without the mod and never through redstone ({@link DoubleDoors});</li>
 *   <li>{@code ghost_ingredient_recipes}: clicking a missing ("ghost") ingredient in the crafting grid shows its
 *       recipe; a key (Backspace at first) goes back;</li>
 *   <li>{@code keep_flying_on_ground}: in creative mode, touching the ground does not end flying;</li>
 *   <li>{@code no_hotbar_wrap}: scrolling the hotbar stops at the first and last slot;</li>
 *   <li>{@code hotbar_axiom_slot}: with Axiom and {@code no_hotbar_wrap}, the scroll goes on from slot 9 into Axiom's
 *       builder tool slot and stops there ({@link HotbarScroll});</li>
 *   <li>{@code no_experimental_warnings}: no warning screens about experimental settings when creating or opening
 *       a world;</li>
 *   <li>{@code elytra_swap}: jumping in the air puts on the best elytra from the inventory in place of the chestplate,
 *       and landing puts the best chestplate back ({@link ElytraSwap}); a key switches it on and off;</li>
 *   <li>{@code key_overlay}: the hotbar slots show the key that selects them, in their top left or top right
 *       corner, or not at all ({@code off}, {@code top_left}, {@code top_right}; {@link HotbarKeyLabels});</li>
 *   <li>{@code locator_on_xp_bar}: the XP bar stays when waypoints exist, with the locator drawn on it and on the
 *       jump bar, under the level number ({@code mixin.xpbar}); on the locator, wherever it shows, players' dots show
 *       their faces and N, E, S and W mark the directions ({@code LocatorHeads}, {@code mixin.locatorheads}; not in
 *       1.21.1, which has no locator bar);</li>
 *   <li>{@code locator_markers}: extra markers on the locator: off, compasses (lodestone compasses and the recovery
 *       compass in the inventory, the offhand or a bundle) or compasses_and_raids (also the raiders while the raid
 *       bar shows) ({@code LocatorMarkers}; not in 1.21.1);</li>
 *   <li>{@code silent_screenshots}: a saved screenshot plays the menu click instead of writing a chat message; the
 *       message goes to the game log ({@link SilentScreenshots});</li>
 *   <li>{@code stats_search}: a search box on the statistics screen filters its lists by name ({@link StatsSearch};
 *       not in 1.21.1, whose statistics screen has no tabs);</li>
 *   <li>{@code longer_chat_history}: the chat keeps {@value #CHAT_HISTORY_LINES} lines instead of 100, and the up
 *       arrow reaches back as many sent messages;</li>
 *   <li>lines of options.txt that no installed mod reads are written back after every save, always
 *       ({@link UnusedOptions}; the old {@code keep_unused_options} switch is no longer read);</li>
 *   <li>{@code longer_command_history}: up to {@value #SAVED_COMMANDS} commands are kept in command_history.txt
 *       instead of 50, and server login commands are never saved there ({@link #isLoginCommand});</li>
 *   <li>{@code new_item_marks}: an item you pick up gets a pulsing frame in its inventory slot, in inventory screens
 *       and on the hotbar, until you click the slot or select it; the frame follows the item when the inventory is sorted
 *       ({@link NewItemMarks});</li>
 *   <li>{@code item_highlights}: chosen items get a coloured background in inventory screens and on the hotbar, by
 *       rules in config/convenience-tweaks-highlights.json ({@link ItemHighlights});</li>
 *   <li>{@code enchantment_order}: the enchantments in item tooltips are listed by their highest possible level,
 *       then by name in the game's language, sorted on the player's side so it works on servers too
 *       ({@link EnchantmentOrder});</li>
 *   <li>{@code pvp_mode}: with the elytra swap, a jump while gliding brings the chestplate back at once,
 *       which ends the glide; the next jump in the air glides again; off at first ({@link ElytraSwap});</li>
 *   <li>{@code fly_speed_scroll}: in creative mode, holding a key (Left Alt at first) while flying and scrolling
 *       changes the flying speed, counted from the game's normal speed ({@link FlySpeed});</li>
 *   <li>{@code walk_speed_scroll}: on foot, holding a key (Caps Lock at first) and scrolling makes walking slower
 *       or normal again, 1.0x to 0.4x in steps of 0.2, on the player's own side only ({@link WalkSpeed});</li>
 *   <li>{@code see_in_the_dark}: a key (G at first) lights up everything the player sees, and switches it off again,
 *       also with shader packs that support Night Vision; off at first ({@link SeeInTheDark});</li>
 *   <li>{@code hit_through_plants}: tall grass and other blocks you can walk through don't stop a hit on the mob behind
 *       them ({@link HitThroughPlants});</li>
 *   <li>{@code open_behind_signs}: a right click on a wall sign, banner or item frame opens the chest or other block
 *       with a screen that it hangs on ({@link OpenBehind});</li>
 *   <li>{@code no_enderman_grief}: endermen don't pick up blocks, in singleplayer and worlds opened to LAN, where the
 *       world's server runs in this game ({@code mixin.enderman}); on other servers the server decides;</li>
 *   <li>{@code backup_before_upgrade}: a world last played in an older Minecraft version gets the game's backup
 *       question before it opens ({@code mixin.backup});</li>
 *   <li>{@code commands_in_hardcore}: "Allow Commands" can be switched on in a hardcore world on the World Options
 *       screen (and, in 26.2, the Open to LAN screen), which 26.2 to 26.4 grey out ({@code mixin.hardcore}; 26.1.2 and
 *       older don't lock it).</li>
 * </ul>
 * On the settings screen the two hotbar switches are one button, {@value #HOTBAR_SCROLL}: off ({@code no_hotbar_wrap}
 * off), hotbar ({@code no_hotbar_wrap} on, {@code hotbar_axiom_slot} off) or axiom (both on; offered only with Axiom).
 * Three states are switched with keys and kept in the same file, all off at first: {@code name_tags_hidden} (no
 * name tags at all), {@code own_name_tag_shown} (your own name tag in third person) and {@code seeing_in_the_dark}
 * (what the key of {@code see_in_the_dark} switches) ({@link KeyBinds}).
 * The switches are read once and kept in memory, so the checks in the game cost one field read. Double doors, the
 * elytra swap, locator on XP bar, key overlay, new item marks, item highlights, search in statistics, backup
 * before upgrade, silent screenshots, the flying speed scroll, the walking speed scroll and see in the dark are left
 * off while a mod that clashes with them is installed
 * ({@link Overlaps}); the other tweaks run whatever else is installed.
 */
public final class Tweaks {
    public static final String KEEP_SEARCHES = "keep_searches";
    public static final String STRIP_LOGS_ONLY_WITH_SHIFT = "strip_logs_only_with_shift";
    public static final String DOUBLE_DOORS = "double_doors";
    public static final String GHOST_INGREDIENT_RECIPES = "ghost_ingredient_recipes";
    public static final String KEEP_FLYING_ON_GROUND = "keep_flying_on_ground";
    public static final String NO_HOTBAR_WRAP = "no_hotbar_wrap";
    public static final String HOTBAR_AXIOM_SLOT = "hotbar_axiom_slot";
    public static final String NO_EXPERIMENTAL_WARNINGS = "no_experimental_warnings";
    public static final String ELYTRA_SWAP = "elytra_swap";
    public static final String PVP_MODE = "pvp_mode";
    public static final String KEY_OVERLAY = "key_overlay";
    public static final String LOCATOR_ON_XP_BAR = "locator_on_xp_bar";
    /** The values of {@code key_overlay}, in the order the settings button cycles through them. */
    public static final java.util.List<String> KEY_OVERLAY_VALUES = java.util.List.of("off", "top_left", "top_right");
    public static final String LOCATOR_MARKERS = "locator_markers";
    /** The {@code locator_markers} value with raiders too. */
    public static final String LOCATOR_MARKERS_ALL = "compasses_and_raids";
    /** The values of {@code locator_markers}, in the order the settings button cycles through them. */
    public static final java.util.List<String> LOCATOR_MARKERS_VALUES = java.util.List.of("off", "compasses",
            LOCATOR_MARKERS_ALL);
    public static final String SILENT_SCREENSHOTS = "silent_screenshots";
    public static final String ARMOR_BARS = "armor_bars";
    public static final String STATS_SEARCH = "stats_search";
    public static final String LONGER_CHAT_HISTORY = "longer_chat_history";
    public static final String LONGER_COMMAND_HISTORY = "longer_command_history";
    public static final String NEW_ITEM_MARKS = "new_item_marks";
    public static final String ITEM_HIGHLIGHTS = "item_highlights";
    public static final String ENCHANTMENT_ORDER = "enchantment_order";
    public static final String FLY_SPEED_SCROLL = "fly_speed_scroll";
    public static final String WALK_SPEED_SCROLL = "walk_speed_scroll";
    public static final String SEE_IN_THE_DARK = "see_in_the_dark";
    public static final String HIT_THROUGH_PLANTS = "hit_through_plants";
    public static final String OPEN_BEHIND_SIGNS = "open_behind_signs";
    public static final String COMMANDS_IN_HARDCORE = "commands_in_hardcore";
    public static final String BACKUP_BEFORE_UPGRADE = "backup_before_upgrade";
    public static final String NO_ENDERMAN_GRIEF = "no_enderman_grief";
    public static final String GHAST_CONTROLS = "happy_ghast_controls";
    public static final String GHAST_BOOST = "happy_ghast_speed_boost";
    public static final String GHAST_PARK = "happy_ghast_prevent_roaming";
    /** The settings screen's single button for {@code no_hotbar_wrap} and {@code hotbar_axiom_slot}; not in the file. */
    public static final String HOTBAR_SCROLL = "hotbar_scroll";
    /** The values of {@code hotbar_scroll}, in the order the settings button cycles through them. */
    public static final java.util.List<String> HOTBAR_SCROLL_VALUES = java.util.List.of("off", "hotbar", "axiom");
    /**
     * Switches whose button names what the tweak removes, so the button shows OFF while the tweak is on: the
     * experimental warnings, the screenshot chat message and endermen taking blocks.
     */
    public static final java.util.Set<String> SHOWN_INVERTED = java.util.Set.of("no_experimental_warnings",
            "silent_screenshots", "no_enderman_grief");
    /** Chat lines (and sent messages) kept with {@code longer_chat_history}; the game keeps 100. */
    public static final int CHAT_HISTORY_LINES = 1000;
    /** Commands kept in command_history.txt with {@code longer_command_history}; the game keeps 50. */
    public static final int SAVED_COMMANDS = 500;
    /**
     * First words of the commands that login plugins of offline-mode servers use (AuthMe and the like) and that
     * carry a password; with {@code longer_command_history} they are not written to command_history.txt.
     */
    private static final java.util.Set<String> LOGIN_COMMANDS = java.util.Set.of("login", "l", "log", "register",
            "reg", "changepassword", "changepass", "unregister", "unreg");
    /** States switched with keys, not on the settings screen; off when missing from the file. */
    public static final String NAME_TAGS_HIDDEN = "name_tags_hidden";
    public static final String OWN_NAME_TAG_SHOWN = "own_name_tag_shown";
    public static final String SEEING_IN_THE_DARK = "seeing_in_the_dark";

    // First-run defaults. Each getter still loads the player's settings before returning its value.
    private static volatile boolean keepSearches = true;
    private static volatile boolean stripLogsOnlyWithShift = true;
    private static volatile boolean doubleDoors = true;
    private static volatile boolean ghostIngredientRecipes = true;
    private static volatile boolean keepFlyingOnGround = true;
    private static volatile boolean noHotbarWrap = true;
    private static volatile boolean hotbarAxiomSlot = true;
    private static volatile boolean noExperimentalWarnings = true;
    private static volatile boolean elytraSwap = true;
    private static volatile boolean pvpMode = false;
    private static volatile String keyOverlay = "top_left";
    private static volatile boolean locatorOnXpBar = true;
    private static volatile String locatorMarkers = LOCATOR_MARKERS_ALL;
    private static volatile boolean silentScreenshots = true;
    private static volatile boolean armorBars = true;
    private static volatile boolean statsSearch = true;
    private static volatile boolean longerChatHistory = true;
    private static volatile boolean longerCommandHistory = true;
    private static volatile boolean newItemMarks = true;
    private static volatile boolean itemHighlights = true;
    private static volatile boolean enchantmentOrder = true;
    private static volatile boolean flySpeedScroll = true;
    private static volatile boolean walkSpeedScroll = true;
    private static volatile boolean seeInTheDark = false;
    private static volatile boolean hitThroughPlants = true;
    private static volatile boolean openBehindSigns = true;
    private static volatile boolean commandsInHardcore = true;
    private static volatile boolean backupBeforeUpgrade = true;
    private static volatile boolean noEndermanGrief = true;
    private static volatile boolean ghastControls = GameCompat.HAPPY_GHAST;
    private static volatile boolean ghastPark = GameCompat.HAPPY_GHAST;
    private static volatile double ghastBoost = GameCompat.HAPPY_GHAST ? 3.0 : 0.0;
    private static volatile boolean nameTagsHidden = false;
    private static volatile boolean ownNameTagShown = false;
    private static volatile boolean seeingInTheDark = false;
    private static volatile boolean loaded = false;

    /** The last creative search, kept while the game runs. */
    private static String creativeSearch = "";
    /** The last recipe book search per book (crafting, furnace, blast furnace, smoker). */
    public static final Map<RecipeBookType, String> RECIPE_SEARCHES = new EnumMap<>(RecipeBookType.class);

    private Tweaks() {}

    public static String creativeSearch() {
        return creativeSearch;
    }

    public static void setCreativeSearch(String text) {
        creativeSearch = text == null ? "" : text;
    }

    public static boolean keepSearches() {
        ensureLoaded();
        return keepSearches;
    }

    public static boolean stripLogsOnlyWithShift() {
        ensureLoaded();
        return stripLogsOnlyWithShift;
    }

    public static boolean doubleDoors() {
        ensureLoaded();
        return doubleDoors;
    }

    public static boolean ghostIngredientRecipes() {
        ensureLoaded();
        return ghostIngredientRecipes;
    }

    public static boolean keepFlyingOnGround() {
        ensureLoaded();
        return keepFlyingOnGround;
    }

    public static boolean noHotbarWrap() {
        ensureLoaded();
        return noHotbarWrap;
    }

    public static boolean hotbarAxiomSlot() {
        ensureLoaded();
        return hotbarAxiomSlot;
    }

    public static boolean noExperimentalWarnings() {
        ensureLoaded();
        return noExperimentalWarnings;
    }

    public static boolean elytraSwap() {
        ensureLoaded();
        return elytraSwap;
    }

    public static boolean pvpMode() {
        ensureLoaded();
        return pvpMode;
    }

    /** Where the hotbar key labels go: "off", "top_left" or "top_right". */
    public static String keyOverlay() {
        ensureLoaded();
        return keyOverlay;
    }

    /** Whether a setting has more than two values (a button that cycles through them, not an on/off switch). */
    public static boolean isChoice(String key) {
        return KEY_OVERLAY.equals(key) || HOTBAR_SCROLL.equals(key) || LOCATOR_MARKERS.equals(key)
                || GHAST_BOOST.equals(key);
    }

    /** The current value of a setting with several values. */
    public static String value(String key) {
        if (GHAST_BOOST.equals(key)) return Double.toString(happyGhastBoost());
        if (KEY_OVERLAY.equals(key)) return keyOverlay();
        if (LOCATOR_MARKERS.equals(key)) return locatorMarkers();
        if (HOTBAR_SCROLL.equals(key)) {
            if (!noHotbarWrap()) return "off";
            return hotbarAxiomSlot() && FabricLoader.getInstance().isModLoaded("axiom") ? "axiom" : "hotbar";
        }
        return Boolean.toString(isOn(key));
    }

    /** Moves a setting with several values to the next one and writes it to the settings file. */
    public static void cycle(String key) {
        if (GHAST_BOOST.equals(key)) {
            double old = happyGhastBoost();
            TweaksSettings.set(key, Double.toString(old >= 5.0 ? 1.0 : Math.floor(old) + 1.0));
            reload();
            return;
        }
        if (HOTBAR_SCROLL.equals(key)) {
            // off -> hotbar -> axiom (only with Axiom) -> off
            switch (value(HOTBAR_SCROLL)) {
                case "off" -> {
                    TweaksSettings.set(NO_HOTBAR_WRAP, "true");
                    TweaksSettings.set(HOTBAR_AXIOM_SLOT, "false");
                }
                case "hotbar" -> {
                    if (FabricLoader.getInstance().isModLoaded("axiom")) TweaksSettings.set(HOTBAR_AXIOM_SLOT, "true");
                    else TweaksSettings.set(NO_HOTBAR_WRAP, "false");
                }
                default -> TweaksSettings.set(NO_HOTBAR_WRAP, "false");
            }
            reload();
            return;
        }
        if (LOCATOR_MARKERS.equals(key)) {
            int next = (LOCATOR_MARKERS_VALUES.indexOf(locatorMarkers()) + 1) % LOCATOR_MARKERS_VALUES.size();
            TweaksSettings.set(LOCATOR_MARKERS, LOCATOR_MARKERS_VALUES.get(next));
            reload();
            return;
        }
        if (!KEY_OVERLAY.equals(key)) {
            set(key, !isOn(key));
            return;
        }
        int next = (KEY_OVERLAY_VALUES.indexOf(keyOverlay()) + 1) % KEY_OVERLAY_VALUES.size();
        TweaksSettings.set(KEY_OVERLAY, KEY_OVERLAY_VALUES.get(next));
        reload();
    }

    /** What a setting is written as when it is missing from the settings file. */
    static String defaultValue(String key) {
        if (GHAST_BOOST.equals(key)) return "3.0";
        if (LOCATOR_MARKERS.equals(key)) return LOCATOR_MARKERS_ALL;
        if (PVP_MODE.equals(key) || SEE_IN_THE_DARK.equals(key)) return "false";
        return KEY_OVERLAY.equals(key) ? "top_left" : "true";
    }

    public static boolean locatorOnXpBar() {
        ensureLoaded();
        return locatorOnXpBar;
    }

    /** Which extra markers the locator shows: "off", "compasses" or "compasses_and_raids". */
    public static String locatorMarkers() {
        ensureLoaded();
        return locatorMarkers;
    }

    public static boolean silentScreenshots() {
        ensureLoaded();
        return silentScreenshots;
    }

    public static boolean armorBars() {
        ensureLoaded();
        return armorBars;
    }

    public static boolean statsSearch() {
        ensureLoaded();
        return statsSearch;
    }

    public static boolean longerChatHistory() {
        ensureLoaded();
        return longerChatHistory;
    }

    /** Always on: options.txt keeps the lines of mods that are not installed right now. */
    public static boolean keepUnusedOptions() {
        return true;
    }

    public static boolean newItemMarks() {
        ensureLoaded();
        return newItemMarks;
    }

    public static boolean itemHighlights() {
        ensureLoaded();
        return itemHighlights;
    }

    public static boolean longerCommandHistory() {
        ensureLoaded();
        return longerCommandHistory;
    }

    /**
     * Whether a sent chat line is a login plugin command: "/login ...", "/register ...", also with a namespace
     * ("/authme:login ..."), in any letter case. The line is checked as the game passes it to its command history,
     * with the slash.
     */
    public static boolean isLoginCommand(String line) {
        if (line == null || !line.startsWith("/")) return false;
        String first = line.substring(1).strip();
        int space = first.indexOf(' ');
        if (space >= 0) first = first.substring(0, space);
        int colon = first.indexOf(':');
        if (colon >= 0) first = first.substring(colon + 1);
        return LOGIN_COMMANDS.contains(first.toLowerCase(java.util.Locale.ROOT));
    }

    public static boolean enchantmentOrder() {
        ensureLoaded();
        return enchantmentOrder;
    }

    public static boolean flySpeedScroll() {
        ensureLoaded();
        return flySpeedScroll;
    }

    public static boolean walkSpeedScroll() {
        ensureLoaded();
        return walkSpeedScroll;
    }

    /** Whether the key that lights up the dark works. */
    public static boolean seeInTheDark() {
        ensureLoaded();
        return seeInTheDark;
    }

    /** What that key last switched; counts only while {@link #seeInTheDark()} is on. */
    public static boolean seeingInTheDark() {
        ensureLoaded();
        return seeingInTheDark;
    }

    /** Whether plants and the like let a hit on a mob through. */
    public static boolean hitThroughPlants() {
        ensureLoaded();
        return hitThroughPlants;
    }

    /** Whether a click on a sign, banner or item frame opens the block behind it. */
    public static boolean openBehindSigns() {
        ensureLoaded();
        return openBehindSigns;
    }

    public static boolean commandsInHardcore() {
        ensureLoaded();
        return commandsInHardcore;
    }

    public static boolean backupBeforeUpgrade() {
        ensureLoaded();
        return backupBeforeUpgrade;
    }

    public static boolean noEndermanGrief() {
        ensureLoaded();
        return noEndermanGrief;
    }

    public static boolean happyGhastControls() {
        ensureLoaded();
        return ghastControls;
    }

    public static boolean happyGhastPreventRoaming() {
        ensureLoaded();
        return ghastPark;
    }

    public static double happyGhastBoost() {
        ensureLoaded();
        return ghastBoost;
    }

    private static double readGhastBoost() {
        try {
            double n = Double.parseDouble(TweaksSettings.get(GHAST_BOOST, defaultValue(GHAST_BOOST)));
            if (Double.isFinite(n)) return Math.max(1.0, Math.min(5.0, n));
        } catch (NumberFormatException ignored) {
            // Leave a hand-edited value intact and use the pack default for this session.
        }
        return 3.0;
    }

    public static boolean nameTagsHidden() {
        ensureLoaded();
        return nameTagsHidden;
    }

    public static boolean ownNameTagShown() {
        ensureLoaded();
        return ownNameTagShown;
    }

    /** Build the lookup on first use. The getters read the current settings even after a reload. */
    private static final class SwitchReaders {
        static final Map<String, BooleanSupplier> BY_KEY = Map.ofEntries(
                Map.entry(KEEP_SEARCHES, Tweaks::keepSearches),
                Map.entry(STRIP_LOGS_ONLY_WITH_SHIFT, Tweaks::stripLogsOnlyWithShift),
                Map.entry(DOUBLE_DOORS, Tweaks::doubleDoors),
                Map.entry(GHOST_INGREDIENT_RECIPES, Tweaks::ghostIngredientRecipes),
                Map.entry(KEEP_FLYING_ON_GROUND, Tweaks::keepFlyingOnGround),
                Map.entry(NO_HOTBAR_WRAP, Tweaks::noHotbarWrap),
                Map.entry(HOTBAR_AXIOM_SLOT, Tweaks::hotbarAxiomSlot),
                Map.entry(NO_EXPERIMENTAL_WARNINGS, Tweaks::noExperimentalWarnings),
                Map.entry(ELYTRA_SWAP, Tweaks::elytraSwap),
                Map.entry(PVP_MODE, Tweaks::pvpMode),
                Map.entry(KEY_OVERLAY, () -> !"off".equals(keyOverlay())),
                Map.entry(LOCATOR_ON_XP_BAR, Tweaks::locatorOnXpBar),
                Map.entry(LOCATOR_MARKERS, () -> !"off".equals(locatorMarkers())),
                Map.entry(SILENT_SCREENSHOTS, Tweaks::silentScreenshots),
                Map.entry(ARMOR_BARS, Tweaks::armorBars),
                Map.entry(STATS_SEARCH, Tweaks::statsSearch),
                Map.entry(LONGER_CHAT_HISTORY, Tweaks::longerChatHistory),
                Map.entry(LONGER_COMMAND_HISTORY, Tweaks::longerCommandHistory),
                Map.entry(HOTBAR_SCROLL, Tweaks::noHotbarWrap),
                Map.entry(NEW_ITEM_MARKS, Tweaks::newItemMarks),
                Map.entry(ITEM_HIGHLIGHTS, Tweaks::itemHighlights),
                Map.entry(ENCHANTMENT_ORDER, Tweaks::enchantmentOrder),
                Map.entry(FLY_SPEED_SCROLL, Tweaks::flySpeedScroll),
                Map.entry(WALK_SPEED_SCROLL, Tweaks::walkSpeedScroll),
                Map.entry(SEE_IN_THE_DARK, Tweaks::seeInTheDark),
                Map.entry(HIT_THROUGH_PLANTS, Tweaks::hitThroughPlants),
                Map.entry(OPEN_BEHIND_SIGNS, Tweaks::openBehindSigns),
                Map.entry(COMMANDS_IN_HARDCORE, Tweaks::commandsInHardcore),
                Map.entry(BACKUP_BEFORE_UPGRADE, Tweaks::backupBeforeUpgrade),
                Map.entry(NO_ENDERMAN_GRIEF, Tweaks::noEndermanGrief),
                Map.entry(GHAST_CONTROLS, Tweaks::happyGhastControls),
                Map.entry(GHAST_BOOST, () -> happyGhastBoost() > 1.0),
                Map.entry(GHAST_PARK, Tweaks::happyGhastPreventRoaming),
                Map.entry(NAME_TAGS_HIDDEN, Tweaks::nameTagsHidden),
                Map.entry(OWN_NAME_TAG_SHOWN, Tweaks::ownNameTagShown),
                Map.entry(SEEING_IN_THE_DARK, Tweaks::seeingInTheDark));
    }

    /** The current value of a switch, by its key. */
    public static boolean isOn(String key) {
        BooleanSupplier reader = SwitchReaders.BY_KEY.get(key);
        return reader != null && reader.getAsBoolean();
    }

    /**
     * Why a switch has no effect in this game, or null when it works: another mod does the same (its mixins are
     * left out, {@code MixinPlugin}), this Minecraft version lacks what it needs, or it needs Axiom or another switch.
     */
    public static Component unavailable(String key) {
        // PvP mode is part of the elytra swap and is off with the same mods
        String overlap = (GHAST_BOOST.equals(key) || GHAST_PARK.equals(key)) ? GHAST_CONTROLS : key;
        String other = Overlaps.installedName(PVP_MODE.equals(key) ? ELYTRA_SWAP : overlap);
        if (other != null) return Component.translatable("convenience-tweaks.unavailable.other_mod", other);
        if (supportedByGame(key)) return null;
        if (COMMANDS_IN_HARDCORE.equals(key)) {
            return Component.translatable("convenience-tweaks.unavailable.not_needed");
        }
        return Component.translatable("convenience-tweaks.unavailable.version");
    }

    private static boolean supportedByGame(String key) {
        return switch (key) {
            case STATS_SEARCH -> GameCompat.STATS_TABS;
            case LOCATOR_ON_XP_BAR, LOCATOR_MARKERS -> GameCompat.LOCATOR_BAR;
            case COMMANDS_IN_HARDCORE -> ScreenCompat.HARDCORE_COMMANDS_LOCKED;
            case GHOST_INGREDIENT_RECIPES -> ScreenCompat.GHOST_INGREDIENTS;
            default -> true;
        };
    }

    /** Sets a switch, writes it to the settings file and uses it at once. */
    public static void set(String key, boolean on) {
        TweaksSettings.set(key, Boolean.toString(on));
        reload();
    }

    /** All switches, in the order they are written to the settings file. */
    public static final java.util.List<String> KEYS = settingsKeys();

    private static java.util.List<String> settingsKeys() {
        var keys = new java.util.ArrayList<>(java.util.List.of(KEEP_SEARCHES,
            STRIP_LOGS_ONLY_WITH_SHIFT, DOUBLE_DOORS, GHOST_INGREDIENT_RECIPES, KEEP_FLYING_ON_GROUND, NO_HOTBAR_WRAP,
            HOTBAR_AXIOM_SLOT, NO_EXPERIMENTAL_WARNINGS, ELYTRA_SWAP, PVP_MODE, KEY_OVERLAY,
            LOCATOR_ON_XP_BAR,
            LOCATOR_MARKERS, SILENT_SCREENSHOTS, ARMOR_BARS,
            STATS_SEARCH, LONGER_CHAT_HISTORY, LONGER_COMMAND_HISTORY, NEW_ITEM_MARKS, ITEM_HIGHLIGHTS,
            ENCHANTMENT_ORDER,
            FLY_SPEED_SCROLL, WALK_SPEED_SCROLL, SEE_IN_THE_DARK, HIT_THROUGH_PLANTS, OPEN_BEHIND_SIGNS,
            NO_ENDERMAN_GRIEF, COMMANDS_IN_HARDCORE,
            BACKUP_BEFORE_UPGRADE));
        if (GameCompat.HAPPY_GHAST) keys.addAll(java.util.List.of(GHAST_CONTROLS, GHAST_BOOST, GHAST_PARK));
        return java.util.List.copyOf(keys);
    }

    /** The key-switched states, written after the switches. */
    public static final java.util.List<String> STATES = java.util.List.of(NAME_TAGS_HIDDEN, OWN_NAME_TAG_SHOWN,
            SEEING_IN_THE_DARK);

    /** Reads the switches from the settings file again. */
    public static synchronized void reload() {
        TweaksSettings.writeMissing(KEYS);
        keepSearches = read(KEEP_SEARCHES);
        stripLogsOnlyWithShift = read(STRIP_LOGS_ONLY_WITH_SHIFT);
        doubleDoors = read(DOUBLE_DOORS);
        ghostIngredientRecipes = read(GHOST_INGREDIENT_RECIPES);
        keepFlyingOnGround = read(KEEP_FLYING_ON_GROUND);
        noHotbarWrap = read(NO_HOTBAR_WRAP);
        hotbarAxiomSlot = read(HOTBAR_AXIOM_SLOT);
        noExperimentalWarnings = read(NO_EXPERIMENTAL_WARNINGS);
        elytraSwap = read(ELYTRA_SWAP);
        pvpMode = readState(PVP_MODE); // off unless switched on
        keyOverlay = readKeyOverlay();
        locatorOnXpBar = read(LOCATOR_ON_XP_BAR);
        locatorMarkers = readLocatorMarkers();
        silentScreenshots = read(SILENT_SCREENSHOTS);
        armorBars = read(ARMOR_BARS);
        statsSearch = read(STATS_SEARCH);
        longerChatHistory = read(LONGER_CHAT_HISTORY);
        longerCommandHistory = read(LONGER_COMMAND_HISTORY);
        newItemMarks = read(NEW_ITEM_MARKS);
        itemHighlights = read(ITEM_HIGHLIGHTS);
        enchantmentOrder = read(ENCHANTMENT_ORDER);
        flySpeedScroll = read(FLY_SPEED_SCROLL);
        walkSpeedScroll = read(WALK_SPEED_SCROLL);
        seeInTheDark = readState(SEE_IN_THE_DARK); // off unless switched on
        hitThroughPlants = read(HIT_THROUGH_PLANTS);
        openBehindSigns = read(OPEN_BEHIND_SIGNS);
        commandsInHardcore = read(COMMANDS_IN_HARDCORE);
        backupBeforeUpgrade = read(BACKUP_BEFORE_UPGRADE);
        noEndermanGrief = read(NO_ENDERMAN_GRIEF);
        if (GameCompat.HAPPY_GHAST) {
            ghastControls = read(GHAST_CONTROLS);
            ghastBoost = readGhastBoost();
            ghastPark = read(GHAST_PARK);
        }
        nameTagsHidden = readState(NAME_TAGS_HIDDEN);
        ownNameTagShown = readState(OWN_NAME_TAG_SHOWN);
        seeingInTheDark = readState(SEEING_IN_THE_DARK);
        loaded = true;
        if (!keepSearches) {
            creativeSearch = "";
            RECIPE_SEARCHES.clear();
        }
    }

    private static void ensureLoaded() {
        if (!loaded) {
            reload();
        }
    }

    private static boolean read(String key) {
        return !"false".equalsIgnoreCase(TweaksSettings.get(key, "true").trim());
    }

    /** {@code key_overlay}: off, top_left or top_right; a hand-written true or false counts as top_left or off. */
    private static String readKeyOverlay() {
        String v = TweaksSettings.get(KEY_OVERLAY, "top_left").trim().toLowerCase(java.util.Locale.ROOT);
        if (v.equals("off") || v.equals("false")) return "off";
        return v.equals("top_right") ? "top_right" : "top_left";
    }

    /** {@code locator_markers}: off, compasses or compasses_and_raids; a hand-written false counts as off. */
    private static String readLocatorMarkers() {
        String v = TweaksSettings.get(LOCATOR_MARKERS, LOCATOR_MARKERS_ALL).trim().toLowerCase(java.util.Locale.ROOT);
        if (v.equals("off") || v.equals("false")) return "off";
        return v.equals("compasses") ? "compasses" : LOCATOR_MARKERS_ALL;
    }

    private static boolean readState(String key) {
        return "true".equalsIgnoreCase(TweaksSettings.get(key, "false").trim());
    }
}
