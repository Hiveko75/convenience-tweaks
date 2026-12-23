package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.LivingEntity;

/**
 * {@code see_in_the_dark}: a key (G at first) lights up everything the player sees, and a second press brings the
 * normal light back. The switch only decides whether the key works; what the key last chose is kept in the settings
 * file as {@code seeing_in_the_dark}.
 * <p>
 * Two places are changed, both on the player's own side only ({@code mixin.seeinthedark}):
 * <ul>
 *   <li>the game's light texture, which Sodium's and other mods' terrain use too, is made as with Night Vision at
 *       full strength and the brightness setting at 100%. The setting itself is not touched, so nothing has to be put
 *       back and options.txt keeps the player's own value;</li>
 *   <li>the game's function for the strength of Night Vision answers "full" for the player. Iris asks it for the
 *       {@code nightVision} value it hands to shader packs, which make their own light and ignore the first change.</li>
 * </ul>
 * The player does not get the effect: no icon, and the game's own fog and sky colours, which it brightens only for a
 * player who really has Night Vision, stay as they are. The Darkness effect still darkens the view.
 * <p>
 * Left out while Lumina or Gamma Utils is installed ({@link Overlaps#SEE_IN_THE_DARK}).
 */
public final class SeeInTheDark {
    private SeeInTheDark() {}

    /** Whether the dark is lit up right now. */
    public static boolean active() {
        return Tweaks.seeInTheDark() && Tweaks.seeingInTheDark();
    }

    /** Whether the strength of this entity's Night Vision is to be "full": the player, while the dark is lit up. */
    public static boolean activeFor(LivingEntity entity) {
        return active() && entity == Minecraft.getInstance().player;
    }

    /**
     * The brightness for the light texture, as if the setting were at 100%.
     *
     * @param setting the player's brightness setting, 0 to 1
     * @param used    what the game made of it: the setting less the Darkness effect's share, never below 0
     */
    public static float fullBrightness(float setting, float used) {
        return Math.max(used, 1.0F - Math.max(0.0F, setting - used));
    }
}
