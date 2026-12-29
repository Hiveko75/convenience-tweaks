package io.github.hiveko.conveniencetweaks.ghast;

import io.github.hiveko.conveniencetweaks.ScreenCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Input;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

/** Adapt Minecraft input and movement to the current pilot's key state. */
public final class GhastControls {
    private GhastControls() {}

    public static GhastKeys read(LocalPlayer pilot, GhastKeys flight) {
        if (!(pilot.getVehicle() instanceof HappyGhast ghast) || ghast.getFirstPassenger() != pilot
                || !ghast.isWearingBodyArmor() || !Tweaks.happyGhastControls()) {
            return null;
        }
        Minecraft game = Minecraft.getInstance();
        if (flight == null) flight = new GhastKeys();
        Input input = pilot.input.keyPresses;
        boolean menu = ScreenCompat.open() != null;
        // the game's Sneak option: Toggle turns every press into a change of state (see GhastKeys)
        boolean leave = !menu && flight.sample(ghast, input.shift(),
                game.options.toggleCrouch().get(), input.forward(), input.sprint(), game.options.sprintWindow().get());
        if (menu) flight.reset();
        // Sneak reaches the game, and through it the server, only as the dismount request
        if (input.shift() != leave) {
            pilot.input.keyPresses = new Input(input.forward(), input.backward(), input.left(), input.right(),
                    input.jump(), leave, input.sprint());
        }
        return flight;
    }

    /** Return the original vector unchanged when vanilla should handle the input. */
    public static Vec3 steer(HappyGhast ghast, Player rider, Vec3 vanilla) {
        if (!(rider instanceof GhastPilot pilot)) return vanilla;
        GhastKeys keys = pilot.convenienceTweaks$ghastKeys();
        if (keys == null || !keys.active(ghast) || !Tweaks.happyGhastControls()) return vanilla;
        double scale = keys.longitudinalScale(rider.zza, Tweaks.happyGhastBoost());
        boolean jumping = rider.isJumping();
        if (scale == 1.0 && !jumping && !keys.descending()) return vanilla;
        // Match HappyGhast.getRiddenInput's coefficient and the current mount's actual attribute.
        double unit = 3.9F * ghast.getAttributeValue(Attributes.FLYING_SPEED);
        return new Vec3(vanilla.x, keys.vertical(vanilla.y, unit, jumping, scale), vanilla.z * scale);
    }
}
