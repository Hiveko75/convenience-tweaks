package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.client.resources.WaypointStyle;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.waypoints.TrackedWaypoint;

/**
 * Faces on the locator bar, and its compass letters ({@code mixin.locatorheads}):
 * <ul>
 *   <li>with locator on XP bar ({@code locator_on_xp_bar}) on, a player's dot shows that player's face, and N, E, S
 *       and W show at the dots' height where they lie within the bar's 120 degrees;</li>
 *   <li>a raider marker of the locator markers ({@link LocatorMarkers}) shows a pillager's head.</li>
 * </ul>
 * Both are drawn inside the locator bar's own drawing, so they show on the locator bar and on the XP bar alike. Only
 * the game's 9x9 waypoint dot is swapped, so other markers keep their pictures and the arrows above and below stay.
 * <p>
 * Sizes follow the dot picture the game picks for the distance (closer than the style's near distance the first, past
 * its far distance the last, in between the middle ones): a box of 9, 7 or 5 GUI pixels in the 9x9 space of the dot.
 * Everything is placed in screen pixels (the GUI scale), so nothing lands between pixels:
 * <ul>
 *   <li>a player face is (box - 1) GUI pixels square, so 8x8 in the nearest step, every skin pixel a whole block of
 *       screen pixels; around it a frame of one screen pixel in the dot's own colour, without its corner pixels. At
 *       GUI scale 1 the face is (box - 2) and the frame one pixel;</li>
 *   <li>the pillager head comes from the game's own pillager texture, so it follows resource packs: the face without
 *       its two top rows (8x8 of the 8x10 face) and the nose box, which hangs one pixel below, so 8x9 at 1:1 in the
 *       nearest step, and as tall as the box in the smaller ones. No frame.</li>
 * </ul>
 * The player face part is taken from Head Locator (HeadTracker) by Kartonekk (MIT licence, see licenses/ in the jar):
 * the dot swap for waypoints whose id is a player in the player list, the face drawn by the game's own face drawing
 * with the hat layer if that player shows it, and the letters with the game's angle to screen position. Player
 * faces and letters are off while a mod that clashes with locator on XP bar is installed; the whole face drawing is
 * left out with Locator Heads ({@link Overlaps}). With Head Locator both hooks chain: the first one that draws a face
 * stops there, and the two sets of letters land on the same spot.
 */
public final class LocatorHeads {
    /** The language keys of the letters, and below the direction each one faces, as a camera yaw. */
    private static final List<String> LETTERS = List.of("convenience-tweaks.locator.north", "convenience-tweaks.locator.east",
            "convenience-tweaks.locator.south", "convenience-tweaks.locator.west");
    private static final float[] YAWS = {180.0F, -90.0F, 0.0F, 90.0F};
    /** Returned by {@link #letterOffset} for a letter outside the bar. */
    public static final int HIDDEN = Integer.MIN_VALUE;

    public record TextureRegion(float u0, float u1, float v0, float v1) {}

    /** The game's pillager texture (64x64 in the game; a resource pack's larger one works the same). */
    public static final Identifier PILLAGER = Identifier.withDefaultNamespace("textures/entity/illager/pillager.png");
    /** The pillager's face without its two top rows (u 8 to 16, v 10 to 18 of 64) and its nose box front (u 26 to 28, v 2 to 6). */
    public static final TextureRegion PILLAGER_FACE_UV = new TextureRegion(8 / 64F, 16 / 64F, 10 / 64F, 18 / 64F);
    public static final TextureRegion PILLAGER_NOSE_UV = new TextureRegion(26 / 64F, 28 / 64F, 2 / 64F, 6 / 64F);

    /** Whether the locator on XP bar switch can't work (a mod that clashes with it is installed). */
    private static final boolean ELSEWHERE = Overlaps.installed(Overlaps.XP_BAR) != null;

    private LocatorHeads() {}

    /** The player whose face replaces this waypoint's dot, or null. */
    public static PlayerInfo player(TrackedWaypoint waypoint) {
        if (ELSEWHERE || !Tweaks.locatorOnXpBar()) return null;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return null;
        UUID id = waypoint.id().left().orElse(null);
        return id == null ? null : connection.getPlayerInfo(id);
    }

    /** Whether this waypoint is a raider marker, which shows the pillager head. */
    public static boolean raider(TrackedWaypoint waypoint) {
        UUID id = waypoint.id().left().orElse(null);
        return id != null && LocatorMarkers.isRaiderMarker(id);
    }

    /** The player's skin texture, whose face is drawn. */
    public static Identifier skin(PlayerInfo player) {
        return player.getSkin().body().texturePath();
    }

    /** The GUI scale: screen pixels per GUI pixel. */
    public static int scale() {
        return Math.max(1, Minecraft.getInstance().getWindow().getGuiScale());
    }

    /**
     * The box size in GUI pixels for the dot picture the game picked: 9 for its first (nearest) picture, 5 for its
     * last, 7 for the ones in between.
     */
    public static int box(TrackedWaypoint waypoint, Identifier sprite) {
        WaypointStyle style = GameCompat.waypointStyle(waypoint.icon().style);
        if (style == null) return 9;
        List<Identifier> sprites = style.spriteLocations();
        int i = sprites.indexOf(sprite);
        if (i <= 0) return 9;
        return i >= sprites.size() - 1 ? 5 : 7;
    }

    /**
     * Where a player face goes, in screen pixels, for the dot at GUI position (x, y): the frame's corners
     * (x0, y0, x1, y1), then the face's top left corner and size.
     */
    public static int[] playerLayout(int x, int y, int box, int scale) {
        int bx = (x + (9 - box) / 2) * scale;
        int by = (y + (9 - box) / 2) * scale;
        int face = (scale >= 2 ? box - 1 : box - 2) * scale;
        int total = face + 2;
        int margin = (box * scale - total) / 2;
        int x0 = bx + margin;
        int y0 = by + margin;
        return new int[] {x0, y0, x0 + total, y0 + total, x0 + 1, y0 + 1, face};
    }

    /**
     * Where the pillager head goes, in screen pixels, for the dot at GUI position (x, y): the face (x0, y0, x1, y1),
     * then the nose (x0, y0, x1, y1). The head is 9 units tall: the face 8x8 units, the nose 2x4 units at units 3 to
     * 5 across and 5 to 9 down.
     */
    public static int[] raiderLayout(int x, int y, int box, int scale) {
        int bx = (x + (9 - box) / 2) * scale;
        int by = (y + (9 - box) / 2) * scale;
        int height = box * scale;
        float unit = height / 9.0F;
        int width = Math.round(8 * unit);
        int left = bx + (height - width) / 2;
        return new int[] {left, by, left + width, by + width,
                left + Math.round(3 * unit), by + Math.round(5 * unit), left + Math.round(5 * unit), by + height};
    }

    public static int letterCount() {
        return LETTERS.size();
    }

    /** A letter in the game's language (N, E, S, W in English). */
    public static String letter(int index) {
        return I18n.get(LETTERS.get(index));
    }

    /** Whether the letters are drawn now. */
    public static boolean lettersShown() {
        return !ELSEWHERE && Tweaks.locatorOnXpBar();
    }

    /** The camera's yaw for this frame, or NaN without a camera. */
    public static float cameraYaw() {
        Minecraft mc = Minecraft.getInstance();
        Entity camera = mc.getCameraEntity();
        if (camera == null) return Float.NaN;
        return camera.getViewYRot(mc.getDeltaTracker().getGameTimeDeltaPartialTick(true));
    }

    /**
     * How far from the bar's middle letter {@code i} goes, in GUI pixels (the game's dot formula), or {@link #HIDDEN}
     * when it is outside the bar's 60 degrees to either side.
     */
    public static int letterOffset(int i, float cameraYaw) {
        float angle = Mth.wrapDegrees(YAWS[i] - cameraYaw);
        if (angle <= -60.0F || angle > 60.0F) return HIDDEN;
        return Mth.floor(angle * 173.0F / 2.0F / 60.0F);
    }
}
