package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.waypoints.ClientWaypointManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.TextColor;
import net.minecraft.network.chat.contents.TranslatableContents;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.raid.Raider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.LodestoneTracker;
import net.minecraft.world.level.Level;
import net.minecraft.world.waypoints.TrackedWaypoint;
import net.minecraft.world.waypoints.Waypoint;
import net.minecraft.world.waypoints.WaypointStyleAsset;
import net.minecraft.world.waypoints.WaypointStyleAssets;

/**
 * Locator markers ({@code locator_markers}): extra waypoints on the locator bar, added on the player's side only, so
 * they work on any server.
 * <ul>
 *   <li>Compasses: every lodestone compass in the inventory, the offhand or a bundle points to its lodestone, and a
 *       recovery compass to the place of the last death, when that place is in the current dimension.</li>
 *   <li>Raiders: while the game's raid boss bar shows (its name is the game's "Raid" text, not the victory or defeat
 *       text), every raider the client knows of gets a marker. The client isn't told which mobs belong to the raid,
 *       so a patrol or a witch nearby gets one too. The client only knows mobs within the server's tracking range. The
 *       marker is drawn as a pillager head from the game's own texture ({@link LocatorHeads}).</li>
 * </ul>
 * The compass part is taken from Locator Lodestones by Pneumono_ (MIT licence, see licenses/ in the jar):
 * WaypointTracking (the inventory and bundle scan, the waypoint ids, the update of the game's waypoint list) and
 * ColorHandler (a colour in the compass's name, like "#FF0000" or "&amp;c", colours its marker), along with its
 * marker pictures (lodestone and death). Unlike there, the scan runs at most once per tick and only after the inventory changed
 * ({@link #inventoryChanged}), and waypoints get a UUID made from their kind and place, so no player can have it.
 * <p>
 * Raiders are kept in a list as the client starts and stops tracking them ({@link #entityTracked}), so nothing
 * searches the world; their markers move when the raider moves to another block. When the setting is switched off or
 * the raid ends, the markers are taken off again. Leave the waypoint manager alone if another mod supplies them.
 */
public final class LocatorMarkers {
    // GameCompat calls tick independently of the mixins that track entities and expose the boss bars.
    private static final boolean ELSEWHERE = Overlaps.installed(Overlaps.MARKERS) != null;

    public static final ResourceKey<WaypointStyleAsset> LODESTONE_STYLE = style("lodestone");
    public static final ResourceKey<WaypointStyleAsset> DEATH_STYLE = style("death");
    /** The recovery compass's marker colour, as in Locator Lodestones. Lodestones get the game's colour from the id. */
    private static final int DEATH_COLOUR = 0xFFBCE0EB;
    /** Raider markers: the game's default dot style; the dot is drawn as a pillager head ({@link LocatorHeads}). */
    private static final int RAIDER_COLOUR = 0xFFFFFFFF;

    private static final Pattern HEX = Pattern.compile("#[0-9a-fA-F]{6}");
    private static final Pattern CODE = Pattern.compile("[§&][0-9a-f]");

    /** The compass markers on the game's list now, by their waypoint UUID. */
    private static final Map<UUID, TrackedWaypoint> COMPASSES = new HashMap<>();
    /** Raiders the client tracks right now. */
    private static final Map<Raider, Boolean> RAIDERS = new IdentityHashMap<>();
    /** The raider markers on the game's list now, with the block each was put at. */
    private static final Map<Raider, RaiderMark> RAIDER_MARKS = new IdentityHashMap<>();
    /** The waypoint UUIDs of the raider markers, for {@link LocatorHeads}. */
    private static final java.util.Set<UUID> RAIDER_IDS = new java.util.HashSet<>();

    private record RaiderMark(UUID id, BlockPos pos) {}

    private static boolean dirty = true;
    private static ClientWaypointManager manager = null;
    private static LocalPlayer player = null;
    private static Level level = null;

    private LocatorMarkers() {}

    private static ResourceKey<WaypointStyleAsset> style(String name) {
        return ResourceKey.create(WaypointStyleAssets.ROOT_ID, Identifier.fromNamespaceAndPath("convenience-tweaks", name));
    }

    /** Whether a waypoint UUID is one of the raider markers. */
    public static boolean isRaiderMarker(UUID id) {
        return RAIDER_IDS.contains(id);
    }

    /** The inventory changed (a slot was set, or the selected item dropped): scan it again at the next tick. */
    public static void inventoryChanged() {
        dirty = true;
    }

    /** The client started ({@code tracked}) or stopped tracking an entity. */
    public static void entityTracked(Entity entity, boolean tracked) {
        if (!(entity instanceof Raider raider)) return;
        if (tracked) RAIDERS.put(raider, Boolean.TRUE);
        else RAIDERS.remove(raider);
    }

    /** Once per client tick. */
    public static void tick(Minecraft mc) {
        if (ELSEWHERE) return;
        LocalPlayer self = mc.player;
        ClientPacketListener connection = mc.getConnection();
        if (self == null || connection == null) {
            // left the world: the game's waypoint list goes with the connection
            manager = null;
            player = null;
            level = null;
            COMPASSES.clear();
            RAIDER_MARKS.clear();
            RAIDER_IDS.clear();
            RAIDERS.clear();
            dirty = true;
            return;
        }
        ClientWaypointManager waypoints = connection.getWaypointManager();
        // Only the client tick updates the waypoint manager. skipcq: JAVA-E1053
        if (waypoints != manager) {
            manager = waypoints;
            COMPASSES.clear();
            RAIDER_MARKS.clear();
            RAIDER_IDS.clear();
            dirty = true;
        }
        // The client tick checks for a respawn or dimension change. skipcq: JAVA-E1053
        if (self != player || self.level() != level) {
            // respawn or another dimension
            player = self;
            level = self.level();
            dirty = true;
            RAIDERS.keySet().removeIf(r -> r.level() != level);
        }
        updateMarkers(mc, self, waypoints);
    }

    private static void updateMarkers(Minecraft mc, LocalPlayer self, ClientWaypointManager waypoints) {
        String mode = Tweaks.locatorMarkers();
        boolean on = !"off".equals(mode);

        if (on) {
            if (dirty) {
                dirty = false;
                updateCompasses(self, waypoints);
            }
        } else if (!COMPASSES.isEmpty()) {
            for (TrackedWaypoint w : COMPASSES.values()) waypoints.untrackWaypoint(w);
            COMPASSES.clear();
            dirty = true;
        }

        if (on && Tweaks.LOCATOR_MARKERS_ALL.equals(mode) && raidShown(mc)) {
            updateRaiders(waypoints);
        } else if (!RAIDER_MARKS.isEmpty()) {
            for (RaiderMark mark : RAIDER_MARKS.values()) waypoints.untrackWaypoint(TrackedWaypoint.empty(mark.id()));
            RAIDER_MARKS.clear();
            RAIDER_IDS.clear();
        }
    }

    /** Whether the game's raid boss bar is on screen; a few entries at most are checked. */
    private static boolean raidShown(Minecraft mc) {
        for (net.minecraft.client.gui.components.LerpingBossEvent event : GameCompat.bossEvents(mc)) {
            if (event.getName().getContents() instanceof TranslatableContents text
                    && "event.minecraft.raid".equals(text.getKey())) {
                return true;
            }
        }
        return false;
    }

    private static void updateRaiders(ClientWaypointManager waypoints) {
        // markers of raiders that died, left tracking range or are in another level
        for (Iterator<Map.Entry<Raider, RaiderMark>> it = RAIDER_MARKS.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<Raider, RaiderMark> e = it.next();
            Raider r = e.getKey();
            if (!RAIDERS.containsKey(r) || !r.isAlive() || r.level() != level) {
                waypoints.untrackWaypoint(TrackedWaypoint.empty(e.getValue().id()));
                RAIDER_IDS.remove(e.getValue().id());
                it.remove();
            }
        }
        for (Raider r : RAIDERS.keySet()) {
            if (!r.isAlive() || r.level() != level) continue;
            BlockPos pos = r.blockPosition();
            RaiderMark mark = RAIDER_MARKS.get(r);
            if (mark != null && mark.pos().equals(pos)) continue;
            UUID id = mark != null ? mark.id() : markId("raider", r.getUUID().toString());
            Waypoint.Icon icon = new Waypoint.Icon();
            icon.style = WaypointStyleAssets.DEFAULT;
            icon.color = Optional.of(RAIDER_COLOUR);
            waypoints.trackWaypoint(TrackedWaypoint.setPosition(id, icon, pos));
            RAIDER_MARKS.put(r, new RaiderMark(id, pos.immutable()));
            RAIDER_IDS.add(id);
        }
    }

    // ---- compasses: from Locator Lodestones' WaypointTracking ----

    private static void updateCompasses(LocalPlayer self, ClientWaypointManager waypoints) {
        Map<UUID, TrackedWaypoint> found = new HashMap<>();
        ResourceKey<Level> dimension = self.level().dimension();
        Optional<GlobalPos> death = self.getLastDeathLocation();
        List<ItemStack> stacks = new ArrayList<>(self.getInventory().getNonEquipmentItems());
        stacks.add(self.getOffhandItem());
        for (ItemStack stack : stacks) addFromStack(stack, dimension, death, found, 0);

        for (Iterator<Map.Entry<UUID, TrackedWaypoint>> it = COMPASSES.entrySet().iterator(); it.hasNext(); ) {
            Map.Entry<UUID, TrackedWaypoint> e = it.next();
            if (!found.containsKey(e.getKey())) {
                waypoints.untrackWaypoint(e.getValue());
                it.remove();
            }
        }
        for (Map.Entry<UUID, TrackedWaypoint> e : found.entrySet()) {
            TrackedWaypoint old = COMPASSES.get(e.getKey());
            // a marker that is already there only changes its colour (a renamed compass); the place is in the id
            if (old != null && old.icon().color.equals(e.getValue().icon().color)) continue;
            waypoints.trackWaypoint(e.getValue());
            COMPASSES.put(e.getKey(), e.getValue());
        }
    }

    private static void addFromStack(ItemStack stack, ResourceKey<Level> dimension, Optional<GlobalPos> death,
            Map<UUID, TrackedWaypoint> found, int depth) {
        if (stack.isEmpty()) return;
        if (death.isPresent() && stack.is(Items.RECOVERY_COMPASS)) {
            GlobalPos pos = death.get();
            if (pos.dimension() == dimension) {
                add(found, "death", pos.pos(), DEATH_STYLE, colourOf(stack).orElse(DEATH_COLOUR));
            }
        }
        LodestoneTracker tracker = stack.get(DataComponents.LODESTONE_TRACKER);
        if (tracker != null && tracker.target().isPresent()) {
            GlobalPos pos = tracker.target().get();
            if (pos.dimension() == dimension) {
                add(found, "lodestone", pos.pos(), LODESTONE_STYLE, colourOf(stack).orElse(null));
            }
        }
        // bundles inside bundles: the game allows them, so a few levels are followed
        if (depth < 4) {
            for (ItemStack inner : GameCompat.bundleItems(stack)) addFromStack(inner, dimension, death, found, depth + 1);
        }
    }

    private static void add(Map<UUID, TrackedWaypoint> found, String kind, BlockPos pos,
            ResourceKey<WaypointStyleAsset> style, Integer colour) {
        UUID id = markId(kind, pos.toShortString());
        if (found.containsKey(id)) return;
        Waypoint.Icon icon = new Waypoint.Icon();
        icon.style = style;
        // no colour: the game picks one from the id, as for players
        icon.color = Optional.ofNullable(colour);
        found.put(id, TrackedWaypoint.setPosition(id, icon, pos));
    }

    /** A waypoint UUID made from the marker's kind and place, so it stays the same and no player can have it. */
    private static UUID markId(String kind, String where) {
        return UUID.nameUUIDFromBytes(("convenience-tweaks:" + kind + ":" + where).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** From Locator Lodestones' ColorHandler: a colour written in the compass's name, "#RRGGBB" or "&amp;c"/"§c". */
    private static Optional<Integer> colourOf(ItemStack stack) {
        Optional<Integer> colour = colourOf(stack.get(DataComponents.CUSTOM_NAME));
        return colour.isPresent() ? colour : colourOf(stack.get(DataComponents.ITEM_NAME));
    }

    private static Optional<Integer> colourOf(Component name) {
        if (name == null) return Optional.empty();
        String text = name.getString();
        Matcher hex = HEX.matcher(text);
        if (hex.find()) return Optional.of(0xFF000000 | Integer.parseInt(hex.group(), 1, 7, 16));
        Matcher code = CODE.matcher(text);
        if (code.find()) {
            ChatFormatting formatting = ChatFormatting.getByCode(code.group().charAt(1));
            TextColor colour = formatting == null ? null : TextColor.fromLegacyFormat(formatting);
            if (colour != null) return Optional.of(0xFF000000 | colour.getValue());
        }
        return Optional.empty();
    }
}
