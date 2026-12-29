package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * {@code walk_speed_scroll}: on foot, holding the "Walking speed" key (Caps Lock at first) and scrolling the mouse
 * wheel makes walking slower or normal again, in four stops: 1.0x, 0.8x, 0.6x and 0.4x of the normal speed. 1.0x is
 * the game's own speed, so the tweak then does nothing. The speed is shown above the hotbar, at each step and the
 * moment the key is pressed. A change eases in: every tick closes a tenth of what is left to the chosen speed.
 * <p>
 * What the Scroll Walk mod (Naw7) does, written anew, with its settings fixed: the range and step Hiveko's packs
 * used, the easing of its first setting, no speedometer.
 * <p>
 * How the speed is set: the game takes a player's walking speed from the base value of the movement speed
 * attribute ({@code Player.aiStep}); sprinting is a 30% bonus on top of it, so it slows down by the same share.
 * This tweak multiplies that base value on the player's own side only, at the start of each of its ticks
 * ({@code mixin.walkspeed}), before the game reads it. The world's server never sees it, so nothing is saved with
 * the world, and it works the same in single player and on servers. (Scroll Walk writes the value on every player
 * object, also the one the single-player world saves.)
 * <p>
 * The value the game or a server gave is kept, not replaced: this tweak remembers the value it wrote last, and a
 * different value found at the next tick is one that came from outside (the server sends it again when the
 * player's attributes change), which becomes the value to multiply. Back at 1.0x that value is put back and the
 * attribute is left alone.
 * <p>
 * The chosen speed is forgotten when leaving the world, and it survives dying and changing dimension. Switching the
 * tweak off eases back to normal. Not while flying (creative or spectator): that is the flying speed tweak's.
 * <p>
 * In a single-player world, a base value below the game's {@value #NORMAL} that is saved with the player is set
 * back to it once, when the world opens ({@link #resetSaved}): Scroll Walk leaves the slowed value in the save, and
 * without that mod nothing would ever raise it again. This touches only the server built into the game, never a
 * real server, so the mod stays client-only. A base value lowered on purpose with {@code /attribute} in a
 * single-player world is reset too.
 * <p>
 * Left out while Scroll Walk is installed ({@link Overlaps#WALK_SPEED}).
 */
public final class WalkSpeed {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");
    /** The game's base value of the movement speed attribute for players ({@code Player.createAttributes}). */
    public static final double NORMAL = 0.1;
    /** Speeds are counted in fifths of the normal speed (0.2x), so the stops are whole numbers: 2 to 5. */
    private static final int UNITS = 5;
    private static final int SLOWEST = 2;
    /** The share of the gap to the chosen speed that one tick closes. */
    private static final double EASE = 0.1;
    /** A gap smaller than this (in multiples of the normal speed) is closed at once. */
    private static final double CLOSE = 1.0E-3;

    private static KeyMapping key = null;
    /** The chosen stop in fifths; {@link #UNITS} is the normal speed. */
    private static int chosen = UNITS;
    /** The multiple of the real speed in use right now; follows {@link #chosen} with the easing. */
    private static double eased = 1.0;
    /** The base value the game or the server gave, which is multiplied. */
    private static double real = NORMAL;
    /** The base value this tweak wrote last, or NaN while it leaves the attribute alone. */
    private static double written = Double.NaN;
    /** The player object {@link #written} belongs to; a new one comes after dying and changing dimension. */
    private static LocalPlayer owner = null;
    /** Scroll that has not made a whole step yet (touchpads send small amounts). */
    private static double pending;
    private static boolean keyWasDown;
    private static boolean savedChecked;

    private WalkSpeed() {}

    /** The "Walking speed" key, set by {@link KeyBinds} when it adds the mod's keys. */
    static void setKey(KeyMapping mapping) {
        key = mapping;
    }

    /**
     * Called first when the mouse wheel turns in the game: with the key held while not flying, changes the chosen
     * walking speed and returns true, so the scroll does nothing else (no hotbar change). Scrolling up is faster.
     */
    public static boolean scroll(Minecraft mc, double amount) {
        if (key == null || !Tweaks.walkSpeedScroll() || ScreenCompat.open() != null) return false;
        LocalPlayer player = mc.player;
        if (player == null || player.getAbilities().flying || !KeyBinds.down(key)) return false;
        pending += amount;
        int steps = (int) pending;
        if (steps == 0) return true;
        pending -= steps;
        chosen = Math.max(SLOWEST, Math.min(UNITS, chosen + steps));
        show(player);
        return true;
    }

    /**
     * Called at the start of every tick of the player's own player object, before the game reads the walking
     * speed: sets the base value for this tick. Costs one attribute lookup and two comparisons while the speed is
     * normal.
     */
    public static void playerTick(LocalPlayer player) {
        // The client registers the key before ticking the player. skipcq: JAVA-E1053
        if (key == null) return;
        if (!Tweaks.walkSpeedScroll()) chosen = UNITS;
        // Only the client tick replaces the player reference. skipcq: JAVA-E1053
        if (player != owner) {
            owner = player;
            written = Double.NaN;
        }
        double target = (double) chosen / UNITS;
        boolean idle = Double.isNaN(written);
        if (idle && target == 1.0 && eased == 1.0) return;
        AttributeInstance speed = player.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed == null) return;
        applySpeed(speed, target, idle);
    }

    /** Respawn copies attributes before the next tick. Preserve any newer value sent by the server. */
    public static void beforeAttributeCopy() {
        if (owner == null || Double.isNaN(written)) return;
        AttributeInstance speed = owner.getAttribute(Attributes.MOVEMENT_SPEED);
        if (speed != null && speed.getBaseValue() == written) speed.setBaseValue(real);
        written = Double.NaN;
    }

    /** Ease toward the chosen speed using the latest base value from the game or server. */
    private static void applySpeed(AttributeInstance speed, double target, boolean idle) {
        double base = speed.getBaseValue();
        if (idle || base != written) real = base; // untouched so far, or set anew from outside
        double gap = target - eased;
        eased = Math.abs(gap) < CLOSE ? target : eased + gap * EASE;
        if (eased == 1.0 && target == 1.0) {
            if (base != real) speed.setBaseValue(real);
            written = Double.NaN;
            return;
        }
        written = real * eased;
        if (base != written) speed.setBaseValue(written);
    }

    /**
     * Called at the end of every client tick: forgets everything after leaving the world, checks the saved speed
     * once per world, and shows the chosen speed the moment the key is pressed, before the wheel is turned.
     */
    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            chosen = UNITS;
            eased = 1.0;
            written = Double.NaN;
            owner = null;
            pending = 0;
            keyWasDown = false;
            savedChecked = false;
            return;
        }
        if (key == null) return;
        if (!savedChecked) {
            savedChecked = true;
            resetSaved(mc, player);
        }
        boolean down = KeyBinds.down(key);
        if (down && !keyWasDown && Tweaks.walkSpeedScroll() && ScreenCompat.open() == null
                && !player.getAbilities().flying) {
            show(player);
        }
        keyWasDown = down;
    }

    /**
     * Single player only, with the tweak on and no Scroll Walk: if the base walking speed saved with the player is
     * below the game's, sets it back on the game's built-in server, which saves it with the world and sends it to
     * this side as usual.
     */
    private static void resetSaved(Minecraft mc, LocalPlayer player) {
        IntegratedServer server = mc.getSingleplayerServer();
        if (server == null || !Tweaks.walkSpeedScroll()) return;
        java.util.UUID id = player.getUUID();
        server.execute(() -> {
            ServerPlayer saved = server.getPlayerList().getPlayer(id);
            if (saved == null) return;
            AttributeInstance speed = saved.getAttribute(Attributes.MOVEMENT_SPEED);
            if (speed == null) return;
            double base = speed.getBaseValue();
            if (base <= 0 || base >= NORMAL - 1.0E-6) return;
            speed.setBaseValue(NORMAL);
            LOGGER.info("Walking speed: this world had a slowed base walking speed saved with the player ({}),"
                    + " as Scroll Walk leaves it. Set back to the game's {}.", base, NORMAL);
        });
    }

    /** One decimal, so the message above the hotbar keeps its width: 1.0, 0.8, 0.6, 0.4. */
    private static void show(LocalPlayer player) {
        String speed = String.format(java.util.Locale.ROOT, "%.1f", (double) chosen / UNITS);
        GameCompat.message(player, Component.translatable("convenience-tweaks.message.walk_speed", speed));
    }
}
