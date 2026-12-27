package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;

/**
 * Mods that do the same as a tweak in a way that clashes when both run, so the tweak stays off while one of them is
 * installed (its mixins are left out by {@code MixinPlugin}, its switch is greyed out by {@code Tweaks.unavailable}).
 * Only tweaks that go wrong twice are listed:
 * <ul>
 *   <li>double doors: a second mod toggles the partner door again, so it ends up where it started;</li>
 *   <li>elytra swap: two automatic swaps on the same jump or landing click the same slots and undo each other;</li>
 *   <li>locator on XP bar: two mods deciding between the XP bar and the locator bar draw the dots twice or fight over
 *       which bar shows;</li>
 *   <li>key overlay, new item marks and item highlights: two labels, marks or backgrounds drawn on the same slot;</li>
 *   <li>search in statistics: two search boxes on the same screen;</li>
 *   <li>backup before upgrade: Cherished Worlds asks the same question with a setting of its own (all worlds,
 *       favourites or none), which this tweak would override;</li>
 *   <li>silent screenshots: Essential has its own screenshot sound, preview and message settings;</li>
 *   <li>faces on the locator bar (player faces and letters of locator on XP bar, the raiders' pillager head):
 *       Locator Heads replaces the same drawing call outright, so the two hooks can't both apply; then the raider
 *       markers keep the plain dot. Head Locator chains with it (one face is drawn, the letters land on the same
 *       spot), and Locator Lodestones' or Raid Bar's markers only lie on top of ours, so those run alongside;</li>
 *   <li>flying speed on the wheel: two mods setting the flying speed (Axiom also on the wheel) undo or multiply
 *       each other's speed;</li>
 *   <li>walking speed on the wheel: Scroll Walk writes the same walking speed value every tick, so the two would
 *       overwrite each other;</li>
 *   <li>see in the dark: Lumina and Gamma Utils change the same light with a key of their own, G in the Vanilla
 *       Finest packs too, so one press would switch both;</li>
 *   <li>hit through plants and open behind signs: Cut Through and Reach Behind do the same at the same places, with
 *       settings and, for Reach Behind, a key of their own, so switching the tweak off would change nothing;</li>
 *   <li>armor bars: microDurability and microDurability Armor Bars draw the same bars on the same spot;</li>
 *   <li>next music track: Simple Music Control has a key for the same, so ours is left out.</li>
 * </ul>
 * Tweaks that only do the same thing twice (no hotbar wrap, flying on the ground, the experimental warnings, name
 * tags, the Client Tweaks features, keep unused options, longer chat history, Silent Screenshots) run alongside the
 * other mod. Mod ids were read from each mod's fabric.mod.json (16 Dec 2026); several mods share the id
 * {@code doubledoors} or {@code autoelytra}. The shown name is taken from the installed mod itself.
 * <p>
 * Uses no game classes: {@code MixinPlugin} calls it before the mixins are applied.
 */
public final class Overlaps {
    public static final String DOORS = "double_doors";
    public static final String ELYTRA = "elytra_swap";
    public static final String XP_BAR = "locator_on_xp_bar";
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
    public static final String ARMOR_BARS = "armor_bars";
    /** The "Next music track" key; not a switch of its own. */
    public static final String NEXT_TRACK = "next_music_track";
    /**
     * The locator bar's face drawing (player faces, letters, the raiders' pillager head); not a switch of its own.
     * Locator Heads replaces the same dot drawing call outright (@Redirect), so the two can't both hook it.
     */
    public static final String LOCATOR_HEADS = "locator_heads";

    private static final Map<String, List<String>> MODS = Map.ofEntries(
            Map.entry(DOORS, List.of("doubledoors", "opentogether", "doubledoorslite", "smooth-double-doors",
                    "assorteddoubledoors", "connected-doors", "connected-doors-continued", "mr_ks_doubledoors",
                    "mr_double_doorsdp")),
            Map.entry(ELYTRA, List.of("jjelytraswap", "autoelytra", "quickelytra", "elytraweee", "legitelytraswap")),
            Map.entry(XP_BAR, List.of("dualbar", "xdbar", "always-on-locator-bar", "dontdisruptmylocatorbar",
                    "toggleableradar", "locator_compass", "rpglocatorbar", "locatorbar")),
            Map.entry(KEYS, List.of("keyoverlay", "keyboardoverlays")),
            Map.entry(NEW_ITEMS, List.of("highlighter")),
            // Highlights, Item Borders, and Highlighter V2, which has the id of the older Highlighter (new item marks)
            // and is told apart by its own class (checked as a file, nothing is loaded)
            Map.entry(HIGHLIGHTS, List.of("highlights", "itemborders",
                    "highlighter@themasterkitty/highlighter/Main.class")),
            // Cherished Worlds asks before upgrading a world since 15.2.0 (1.21.11 to 26.3; its backupWorldType
            // setting: all, favourites or none); the 1.21.1 version (10.1.1) doesn't, so its class is checked
            Map.entry(BACKUP, List.of(
                    "cherishedworlds@com/illusivesoulworks/cherishedworlds/mixin/core/MixinWorldOpenFlows.class")),
            Map.entry(STATS, List.of("searchstats")),
            // Essential's jar is a container (essential-container) that loads the mod itself (essential); both are
            // checked, as the inner one may not be known yet when mixins are chosen
            Map.entry(SCREENSHOTS, List.of("essential", "essential-container")),
            // ids read from each mod's fabric.mod.json on 18 Dec 2026: Fly Speed Modifier, Creative Fly, Axiom,
            // Fly Speed Change, FlightSpeed, Fly Boost, Accelerate
            Map.entry(FLY_SPEED, List.of("fly-speed-modifier", "evilcreativefly", "axiom", "flyspeedchange",
                    "flyspeed", "fly-boost", "accelerate")),
            // id read from the fabric.mod.json of Scroll Walk 1.0 and 1.2+26.1 (Naw7, Modrinth) and of the four
            // Hiveko port builds, 20 Dec 2026
            Map.entry(WALK_SPEED, List.of("scrollwalk")),
            // ids read from the fabric.mod.json of Lumina 0.2.0 and of the Gamma Utils file of the 1.21.11 pack,
            // 23 Dec 2026
            Map.entry(SEE_IN_THE_DARK, List.of("lumina", "gammautils")),
            // ids read from the fabric.mod.json of Cut Through and Reach Behind (Fuzs) in all six packs, 23 Dec 2026
            Map.entry(HIT_THROUGH, List.of("cutthrough")),
            Map.entry(OPEN_BEHIND, List.of("reachbehind")),
            Map.entry(GHAST, List.of("ghastcontrols")),
            // ids read from each mod's fabric.mod.json on 21 Dec 2026: microDurability Armor Bars 1.0.3, and
            // microDurability 0.4.0 (ReviversMC), MicroDurability Maintained 1.0.0 and pajic's microDurability, which
            // share one id
            Map.entry(ARMOR_BARS, List.of("microdurability-armor-bars", "microdurability")),
            // Simple Music Control has its own key for the next track (id as Modpack Patches, where this key was
            // until 27 Dec 2026, checked for it)
            Map.entry(NEXT_TRACK, List.of("simple_music_control")),
            // id read from its fabric.mod.json on 19 Dec 2026: Locator Heads
            Map.entry(LOCATOR_HEADS, List.of("locator-heads")));

    private Overlaps() {}

    /** The mod id of an installed mod that clashes with this tweak, or null when there is none. */
    public static String installed(String tweak) {
        List<String> ids = MODS.get(tweak);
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
