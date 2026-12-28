package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Abilities;

/**
 * {@code fly_speed_scroll}: in creative or spectator mode, while flying, holding the "Flying speed" key (Left Alt at first) and
 * scrolling the mouse wheel makes flying faster or slower, from {@value #MIN}x to {@value #MAX}x of the game's normal
 * flying speed: in steps of 0.05 below 1x and 0.5 above. The speed is shown above the hotbar.
 * <p>
 * The speed is always counted from the game's normal flying speed ({@value #NORMAL}), never from the speed the player
 * has now: Axiom saves its own flying speed in the world (it tells the server, which keeps it with the player), so a
 * world flown fast with Axiom starts fast without it too. A mod that multiplies the current speed then speeds it up
 * twice. Here the first scroll starts from the real speed (shown as, say, 3x) and every step sets the speed itself.
 * <p>
 * The chosen speed is set on the player's own side only ({@link Abilities#setFlyingSpeed} on the client), so it is
 * never saved in the world, and it works on servers, which pull a player back who moves more than about 10 blocks in one tick. The
 * chosen speed is set again every tick while flying (the server resets it when the game mode changes, for example)
 * and is forgotten when leaving the world. Switching the tweak off puts back the speed from before the first scroll.
 * Left out while a mod that changes the flying speed is installed ({@link Overlaps#FLY_SPEED}).
 * <p>
 * Spectator mode also has the game's own speed scroll (the wheel without a key, up to 4x). It keeps working: a plain
 * scroll there is noted ({@link #plainSpectatorScroll}), and the speed the game set becomes the chosen one at the next
 * tick instead of being put back.
 * <p>
 * In a single-player world the flying speed saved with the player is set back to normal once, when the world opens
 * ({@link #resetSaved}): vanilla never sets it on the server side (only the client's spectator scroll and the
 * abilities packet call {@code setFlyingSpeed}, read in 26.4.1), so a different saved speed is left over from a mod
 * such as Axiom. This touches only the server built into the game, never a real server, so the mod stays client-only.
 */
public final class FlySpeed {
    /** The game's normal creative flying speed (Abilities' default). */
    public static final float NORMAL = 0.05F;
    public static final double MIN = 0.05;
    public static final double MAX = 20;
    /** Speeds are counted in twentieths of the normal speed (0.05x), so the steps add up without rounding errors. */
    private static final int UNITS = 20;
    /** Step below 1x (1 twentieth = 0.05x) and from 1x up (10 twentieths = 0.5x). */
    private static final int SMALL_STEP = 1;
    private static final int BIG_STEP = 10;

    private static KeyMapping key;
    /** The chosen multiple of the normal speed, or 0 when the player has not scrolled in this world. */
    private static double chosen = 0.0;
    /** The flying speed before the first scroll in this world, put back when the tweak is switched off. */
    private static float before;
    /** Scroll that has not made a whole step yet (touchpads send small amounts). */
    private static double pending;
    /** Whether the saved speed of this world was checked already. */
    private static boolean savedChecked;
    /** Whether the key was down at the last tick, to tell the moment it is pressed. */
    private static boolean keyWasDown;
    /** A scroll without the key came in while a spectator had a chosen speed: the game may have changed the speed. */
    private static boolean plainSpectatorScroll;

    private FlySpeed() {}

    /** The "Flying speed" key, set by {@link KeyBinds} when it adds the mod's keys. */
    static void setKey(KeyMapping mapping) {
        key = mapping;
    }

    /**
     * Called first when the mouse wheel turns in the game: with the key held while flying in creative or spectator
     * mode, changes the flying speed and returns true, so the scroll does nothing else (no hotbar change, and not the
     * game's own spectator scroll).
     */
    public static boolean scroll(Minecraft mc, double amount) {
        if (key == null || !Tweaks.flySpeedScroll() || ScreenCompat.open() != null) return false;
        LocalPlayer player = mc.player;
        if (player == null || !player.getAbilities().flying || !player.getAbilities().mayfly) return false;
        if (!KeyBinds.down(key)) {
            if (chosen != 0 && player.isSpectator()) plainSpectatorScroll = true;
            return false;
        }
        pending += amount;
        int steps = (int) pending;
        if (steps == 0) return true;
        pending -= steps;
        Abilities abilities = player.getAbilities();
        if (chosen == 0) before = abilities.getFlyingSpeed();
        double speed = chosen != 0 ? chosen : abilities.getFlyingSpeed() / NORMAL;
        for (int i = 0; i < Math.abs(steps); i++) speed = step(speed, steps > 0);
        chosen = speed;
        abilities.setFlyingSpeed((float) (NORMAL * chosen));
        GameCompat.message(player, Component.translatable("convenience-tweaks.message.fly_speed", format(chosen)));
        return true;
    }

    /**
     * Called every client tick: keeps the chosen speed, forgets it after leaving the world, and shows the current
     * speed the moment the key is pressed, before the wheel is turned.
     */
    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            chosen = 0;
            pending = 0;
            savedChecked = false;
            keyWasDown = false;
            plainSpectatorScroll = false;
            return;
        }
        if (!savedChecked) {
            savedChecked = true;
            resetSaved(mc, player);
        }
        showSpeedOnPress(player);
        applyChosenSpeed(player);
    }

    private static void showSpeedOnPress(LocalPlayer player) {
        boolean down = key != null && KeyBinds.down(key);
        if (down && !keyWasDown && Tweaks.flySpeedScroll() && ScreenCompat.open() == null
                && player.getAbilities().flying && player.getAbilities().mayfly) {
            double shown = chosen != 0 ? chosen : player.getAbilities().getFlyingSpeed() / NORMAL;
            GameCompat.message(player, Component.translatable("convenience-tweaks.message.fly_speed", format(shown)));
        }
        keyWasDown = down;
    }

    private static void applyChosenSpeed(LocalPlayer player) {
        boolean plainScroll = plainSpectatorScroll;
        plainSpectatorScroll = false;
        if (chosen == 0) return;
        Abilities abilities = player.getAbilities();
        if (plainScroll && Tweaks.flySpeedScroll() && player.isSpectator()
                && abilities.getFlyingSpeed() != (float) (NORMAL * chosen)) {
            // The game's own spectator scroll changed the speed: take it over (it can go down to 0, we stop at MIN).
            double taken = Math.round(abilities.getFlyingSpeed() / NORMAL * 1000.0) / 1000.0;
            chosen = Math.max(MIN, Math.min(MAX, taken));
            GameCompat.message(player, Component.translatable("convenience-tweaks.message.fly_speed", format(chosen)));
        }
        if (!Tweaks.flySpeedScroll()) {
            abilities.setFlyingSpeed(before);
            chosen = 0;
            return;
        }
        float speed = (float) (NORMAL * chosen);
        if (abilities.getFlyingSpeed() != speed) abilities.setFlyingSpeed(speed);
    }

    /**
     * Single player only, with the tweak on and no other flying speed mod: if the flying speed saved with the player
     * is not the normal one, sets it back on the game's built-in server, which saves it with the world and sends it
     * to this side as usual.
     */
    private static void resetSaved(Minecraft mc, LocalPlayer player) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || key == null || !Tweaks.flySpeedScroll() || Overlaps.installed(Overlaps.FLY_SPEED) != null) {
            return;
        }
        java.util.UUID id = player.getUUID();
        server.execute(() -> {
            ServerPlayer saved = server.getPlayerList().getPlayer(id);
            if (saved == null || Math.abs(saved.getAbilities().getFlyingSpeed() - NORMAL) < 1e-6) return;
            saved.getAbilities().setFlyingSpeed(NORMAL);
            saved.onUpdateAbilities();
        });
    }

    /**
     * The next step up or down from {@code speed}: 0.05x below 1x, 0.5x from 1x up. A speed between two steps (one
     * that Axiom saved, say) goes to the nearest step that way.
     */
    private static double step(double speed, boolean up) {
        double units = speed * UNITS;
        int next;
        if (up) {
            int step = units < UNITS - 1e-6 ? SMALL_STEP : BIG_STEP;
            next = (int) (Math.floor(units / step + 1e-6) + 1) * step;
            if (units < UNITS - 1e-6 && next > UNITS) next = UNITS;
        } else {
            int step = units > UNITS + 1e-6 ? BIG_STEP : SMALL_STEP;
            next = (int) (Math.ceil(units / step - 1e-6) - 1) * step;
            if (units > UNITS + 1e-6 && next < UNITS) next = UNITS;
        }
        return Math.max(MIN * UNITS, Math.min(MAX * UNITS, next)) / UNITS;
    }

    /**
     * Always four digits, so the message above the hotbar keeps its width and does not jump while scrolling: two
     * decimals below 10x (0.05, 0.95, 2.50, 9.50), one from 10x up (10.0, 20.0). In the game's font every digit is
     * equally wide, and the point is the same width wherever it stands.
     */
    private static String format(double speed) {
        return String.format(java.util.Locale.ROOT, speed < 10 - 1e-6 ? "%.2f" : "%.1f", speed);
    }
}
