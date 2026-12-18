package io.github.hiveko.conveniencetweaks;

import java.math.BigDecimal;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Abilities;

/**
 * {@code fly_speed_scroll}: in creative mode, while flying, holding the "Flying speed" key (Left Alt at first) and
 * scrolling the mouse wheel makes flying faster or slower, in steps from {@value #MIN}x to {@value #MAX}x of the
 * game's normal flying speed. The speed is shown above the hotbar.
 * <p>
 * The speed is always counted from the game's normal flying speed ({@value #NORMAL}), never from the speed the player
 * has now: Axiom saves its own flying speed in the world (it tells the server, which keeps it with the player), so a
 * world flown fast with Axiom starts fast without it too. A mod that multiplies the current speed then speeds it up
 * twice. Here the first scroll starts from the real speed (shown as, say, 3x) and every step sets the speed itself.
 * <p>
 * Only the player's own side is changed ({@link Abilities#setFlyingSpeed} on the client), so nothing is saved in the
 * world, and it works on servers, which pull a player back who moves more than about 10 blocks in one tick. The
 * chosen speed is set again every tick while flying (the server resets it when the game mode changes, for example)
 * and is forgotten when leaving the world. Switching the tweak off puts back the speed from before the first scroll.
 * Left out while a mod that changes the flying speed is installed ({@link Overlaps#FLY_SPEED}). Spectator mode keeps
 * the game's own scroll for its speed.
 */
public final class FlySpeed {
    /** The game's normal creative flying speed (Abilities' default). */
    public static final float NORMAL = 0.05F;
    public static final double MIN = 0.25;
    public static final double MAX = 20;
    /** The speeds the wheel steps through, as multiples of the normal speed. */
    private static final double[] STEPS = {0.25, 0.5, 0.75, 1, 1.25, 1.5, 2, 2.5, 3, 4, 5, 6, 8, 10, 12, 15, 20};

    private static KeyMapping key;
    /** The chosen multiple of the normal speed, or 0 when the player has not scrolled in this world. */
    private static double chosen;
    /** The flying speed before the first scroll in this world, put back when the tweak is switched off. */
    private static float before;
    /** Scroll that has not made a whole step yet (touchpads send small amounts). */
    private static double pending;

    private FlySpeed() {}

    /** The "Flying speed" key, set by {@link KeyBinds} when it adds the mod's keys. */
    static void setKey(KeyMapping mapping) {
        key = mapping;
    }

    /**
     * Called first when the mouse wheel turns in the game: with the key held while flying in creative mode, changes
     * the flying speed and returns true, so the scroll does nothing else (no hotbar change).
     */
    public static boolean scroll(Minecraft mc, double amount) {
        if (key == null || !Tweaks.flySpeedScroll() || ScreenCompat.open() != null || !key.isDown()) return false;
        LocalPlayer player = mc.player;
        if (player == null || player.isSpectator() || !player.getAbilities().flying
                || !player.getAbilities().mayfly) return false;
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

    /** Called every client tick: keeps the chosen speed, forgets it after leaving the world. */
    public static void tick(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null) {
            chosen = 0;
            pending = 0;
            return;
        }
        if (chosen == 0) return;
        Abilities abilities = player.getAbilities();
        if (!Tweaks.flySpeedScroll()) {
            abilities.setFlyingSpeed(before);
            chosen = 0;
            return;
        }
        float speed = (float) (NORMAL * chosen);
        if (abilities.getFlyingSpeed() != speed) abilities.setFlyingSpeed(speed);
    }

    /** The next step up or down from {@code speed}; a speed between two steps goes to the nearer one that way. */
    private static double step(double speed, boolean up) {
        if (up) {
            for (double s : STEPS) if (s > speed + 1e-6) return s;
            return MAX;
        }
        for (int i = STEPS.length - 1; i >= 0; i--) if (STEPS[i] < speed - 1e-6) return STEPS[i];
        return MIN;
    }

    /** 2, 0.25, 1.5: no trailing zeros. */
    private static String format(double speed) {
        return BigDecimal.valueOf(speed).stripTrailingZeros().toPlainString();
    }
}
