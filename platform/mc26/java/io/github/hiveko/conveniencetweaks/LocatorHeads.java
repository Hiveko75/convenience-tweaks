package io.github.hiveko.conveniencetweaks;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.waypoints.TrackedWaypoint;

/**
 * Player heads and compass letters on the locator bar, part of locator on XP bar ({@code locator_on_xp_bar}): with
 * the switch on, a player's dot shows that player's face, and N, E, S and W show at the dots' height where they lie
 * within the bar's 120 degrees. Both are drawn inside the locator bar's own drawing ({@code mixin.locatorheads}), so
 * they show on the locator bar and on the XP bar alike.
 * <p>
 * Taken from Head Locator (HeadTracker) by Kartonekk (MIT licence, see licenses/ in the jar): its
 * LocatorBarRendererMixin. Only the game's 9x9 waypoint dot is swapped, and only for a waypoint whose id is a player
 * in the player list, so other markers keep their pictures, and the arrows above and below stay. The face is 7x7
 * with a 1 pixel ring in the dot's own colour, drawn by the game's own face drawing, with the hat layer if that
 * player shows it. The letters use the same angle to screen position as the game's dots. Not applied while Head
 * Locator or Locator Heads is installed ({@link Overlaps}).
 */
public final class LocatorHeads {
    /** The letters and the direction each one faces, as a camera yaw. */
    public static final String[] LETTERS = {"N", "E", "S", "W"};
    private static final float[] YAWS = {180.0F, -90.0F, 0.0F, 90.0F};
    /** Returned by {@link #letterOffset} for a letter outside the bar. */
    public static final int HIDDEN = Integer.MIN_VALUE;

    private LocatorHeads() {}

    /** The player whose face replaces this waypoint's dot, or null for the plain dot. */
    public static PlayerInfo player(TrackedWaypoint waypoint) {
        if (!Tweaks.locatorOnXpBar()) return null;
        ClientPacketListener connection = Minecraft.getInstance().getConnection();
        if (connection == null) return null;
        UUID id = waypoint.id().left().orElse(null);
        return id == null ? null : connection.getPlayerInfo(id);
    }

    /** The player's skin texture, whose face is drawn. */
    public static Identifier skin(PlayerInfo player) {
        return player.getSkin().body().texturePath();
    }

    /** Whether the letters are drawn now. */
    public static boolean lettersShown() {
        return Tweaks.locatorOnXpBar();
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
