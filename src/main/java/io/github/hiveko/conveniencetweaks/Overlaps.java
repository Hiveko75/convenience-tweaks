package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/**
 * Conflict checks shared by {@link MixinPlugin}, key registration and the settings screen.
 * Match only the feature that competes for the same action, setting or drawing operation.
 * A mod with its own switch keeps control even when its switch is off. See the compatibility notes in the README.
 * Check a class file as well as the mod id where unrelated mods use the same id.
 * <p>
 * Uses no game classes: {@code MixinPlugin} calls it before the mixins are applied.
 */
public final class Overlaps {
    public static final String SEARCHES = "keep_searches";
    public static final String CREATIVE_SEARCH = "creative_search";
    public static final String RECIPE_SEARCH = "recipe_search";
    public static final String CHAT_HISTORY = "longer_chat_history";
    public static final String COMMAND_LIMIT = "command_limit";
    public static final String HIDE_NAMES = "name_tags_hidden";
    public static final String OWN_NAME = "own_name_tag_shown";
    public static final String DOORS = "double_doors";
    public static final String ELYTRA = "elytra_swap";
    public static final String XP_BAR = "locator_on_xp_bar";
    public static final String MARKERS = "locator_markers";
    public static final String KEYS = "key_overlay";
    public static final String NEW_ITEMS = "new_item_marks";
    public static final String HIGHLIGHTS = "item_highlights";
    public static final String BACKUP = "backup_before_upgrade";
    public static final String STATS = "stats_search";
    public static final String SCREENSHOTS = "silent_screenshots";
    public static final String FLY_SPEED = "fly_speed_scroll";
    public static final String WALK_SPEED = "walk_speed_scroll";
    public static final String SEE_IN_THE_DARK = "see_in_the_dark";
    public static final String HIT_THROUGH = "hit_through_plants";
    public static final String OPEN_BEHIND = "open_behind_signs";
    public static final String GHAST = "happy_ghast_controls";
    public static final String GHAST_PARK = "happy_ghast_prevent_roaming";
    public static final String ARMOR_BARS = "armor_bars";
    /** The "Next music track" key; not a switch of its own. */
    public static final String NEXT_TRACK = "next_music_track";
    /** A redirect of the waypoint sprite call also prevents drawing our raider heads. */
    public static final String LOCATOR_HEADS = "locator_heads";

    private static final Map<String, List<String>> MODS = Map.ofEntries(
            // Persistent Inventory Search 1.x only restores creative text. 3.0 owns both fields and clearing.
            Map.entry(SEARCHES, List.of("persistentinventorysearch@com/serilum/"
                    + "persistentinventorysearch_common_fabric/mixin/RecipeBookComponentMixin.class")),
            Map.entry(CREATIVE_SEARCH, List.of("persistentinventorysearch")),
            Map.entry(RECIPE_SEARCH, List.of("keep-recipe-search")),
            Map.entry(CHAT_HISTORY, List.of("chatpatches@obro1961/chatpatches/mixin/gui/ChatComponentMixin.class")),
            // Both overwrites remove the constant 50. Login filtering still applies to addCommand.
            Map.entry(COMMAND_LIMIT, List.of("extended-command-history", "commandhistorycontext")),
            Map.entry(HIDE_NAMES, List.of("togglenametags@sh/ndy/mixin/client/MixinRenderNameTag.class")),
            Map.entry(OWN_NAME, List.of("togglenametags@sh/ndy/mixin/client/MixinRenderSelfNameTag.class",
                    "thirdpersonnametags", "selfnametag", "mynametag")),
            Map.entry(DOORS, List.of("doubledoors", "opentogether", "doubledoorslite", "smooth-double-doors",
                    "assorteddoubledoors", "connected-doors", "connected-doors-continued", "mr_ks_doubledoors",
                    "mr_double_doorsdp", "geos_double_doors", "twindoors", "better-doors", "betterdoors",
                    "doorchestra", "doorsreloaded", "mr_twin_doors")),
            // Require the swap hook on releases using Quick Elytra's earlier, more general id.
            Map.entry(ELYTRA, List.of("jjelytraswap", "autoelytra", "quickelytra", "elytraweee", "legitelytraswap",
                    "quick_hotkeys@net/glitchifyed/quick_hotkeys/mixin/ElytraSwapMixin.class",
                    "elytraassistant", "ncelytrautils", "nccontrolutils", "utilsswap", "elytraflow",
                    "elytraregear", "elytra_replacer")),
            // Our XP setting owns the bar, player faces and direction letters together.
            // Reworked Locator shares its id with Locator Menu GUI, which adds no renderer.
            Map.entry(XP_BAR, List.of("dualbar", "xdbar", "always-on-locator-bar", "dontdisruptmylocatorbar",
                    "toggleableradar", "locator_compass", "rpglocatorbar", "locatorbar", "headtracker",
                    "locator-tweaks", "player-locator-plus", "player-locator-bar", "locatorcolors",
                    "locatorbarextended", "crowbar", "locator-border", "cardinalhud",
                    "locator@ned/sad/mixin/InGameHudMixin.class")),
            // Separate waypoint sources can register the same destination under different ids.
            Map.entry(MARKERS, List.of("locator_lodestones", "mr_raid_bar")),
            Map.entry(KEYS, List.of("keyoverlay", "keyboardoverlays", "hotbar-keys", "visualkeybinds",
                    "showkeybinds", "hotbarslots", "hudk", "keybind-viewer")),
            // Two authors use highlighter for different features. Match each positively.
            Map.entry(NEW_ITEMS, List.of("pickuphighlight",
                    "highlighter@com/anthonyhilyard/highlighter/fabric/HighlighterFabric.class")),
            Map.entry(HIGHLIGHTS, List.of("highlights", "itemborders",
                    "highlighter@themasterkitty/highlighter/Main.class")),
            // Cherished Worlds asks before upgrading a world since 15.2.0 (1.21.11 to 26.3; its backupWorldType
            // setting: all, favourites or none); the 1.21.1 version (10.1.1) doesn't, so its class is checked
            Map.entry(BACKUP, List.of(
                    "cherishedworlds@com/illusivesoulworks/cherishedworlds/mixin/core/MixinWorldOpenFlows.class")),
            Map.entry(STATS, List.of("searchstats")),
            // Essential's jar is a container (essential-container) that loads the mod itself (essential); both are
            // checked, as the inner one may not be known yet when mixins are chosen
            // CopyPic attaches its button to the very message we would consume.
            Map.entry(SCREENSHOTS, List.of("essential", "essential-container", "copypic")),
            Map.entry(FLY_SPEED, List.of("fly-speed-modifier", "evilcreativefly", "axiom", "flyspeedchange",
                    "flyspeed", "fly-boost", "accelerate", "creativefly", "bedrockflight")),
            // id read from the fabric.mod.json of Scroll Walk 1.0 and 1.2+26.1 (Naw7, Modrinth) and of the four
            // Hiveko port builds, 20 Dec 2026
            Map.entry(WALK_SPEED, List.of("scrollwalk")),
            // Both Full Brightness Toggle projects bind G. Only some of the mods named fullbright do.
            Map.entry(SEE_IN_THE_DARK, List.of("lumina", "gammautils", "fullbrightnesstoggle",
                    "fullbright@fun/fullbright/fullbright/client/FullBrightClient.class",
                    "fullbright@com/mayank/fullbright/LightingManager.class")),
            Map.entry(HIT_THROUGH, List.of("cutthrough", "attackthroughgrass",
                    "atg@mc/mian/atg/mixin/GameRendererMixin.class", "cleancut", "swingthrough")),
            Map.entry(OPEN_BEHIND, List.of("reachbehind", "clickthrough", "clickignoring", "unobstructed")),
            // Better Happy Ghast Controls handles both. The other mods only own one of these settings.
            Map.entry(GHAST, List.of("ghastcontrols", "happyghastcontrols")),
            Map.entry(GHAST_PARK, List.of("ghastcontrols", "happy_ghast_parking")),
            // ids read from each mod's fabric.mod.json on 21 Dec 2026: microDurability Armor Bars 1.0.3, and
            // microDurability 0.4.0 (ReviversMC), MicroDurability Maintained 1.0.0 and pajic's microDurability, which
            // share one id
            Map.entry(ARMOR_BARS, List.of("microdurability-armor-bars", "microdurability")),
            // Simple Music Control has its own key for the next track (id as Modpack Patches, where this key was
            // until 27 Dec 2026, checked for it)
            Map.entry(NEXT_TRACK, List.of("simple_music_control")),
            // Face Bar and Locator Bar Skins share the facebar id.
            Map.entry(LOCATOR_HEADS, List.of("locator-heads", "facebar")));

    private Overlaps() {}

    /** The mod id of an installed mod that clashes with this tweak, or null when there is none. */
    public static String installed(String tweak) {
        String match = firstInstalled(MODS.get(tweak));
        // A sprite redirect also takes over the player faces included in the XP setting.
        if (match == null && XP_BAR.equals(tweak)) return firstInstalled(MODS.get(LOCATOR_HEADS));
        return match;
    }

    private static String firstInstalled(List<String> ids) {
        if (ids == null) return null;
        FabricLoader loader = FabricLoader.getInstance();
        for (String entry : ids) {
            // "id@path": the mod counts only when it has that file (two mods with the same id)
            int at = entry.indexOf('@');
            String id = at < 0 ? entry : entry.substring(0, at);
            if (!loader.isModLoaded(id)) continue;
            if (at >= 0 && loader.getModContainer(id).flatMap(m -> m.findPath(entry.substring(at + 1))).isEmpty()) {
                continue;
            }
            return id;
        }
        return null;
    }

    /** The name of an installed mod that clashes with this tweak, as that mod gives it, or null when there is none. */
    public static String installedName(String tweak) {
        String id = installed(tweak);
        if (id == null) return null;
        if (id.startsWith("essential")) return "Essential";
        return FabricLoader.getInstance().getModContainer(id)
                .map(ModContainer::getMetadata).map(m -> m.getName()).filter(n -> !n.isBlank()).orElse(id);
    }
}
