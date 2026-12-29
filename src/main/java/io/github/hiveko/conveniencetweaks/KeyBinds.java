package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;

/**
 * The mod's keys, in the game's Controls menu in their own "Convenience Tweaks" section, all changeable there:
 * <ul>
 *   <li>hide all name tags and show your own name tag in third person (no key at first; the Vanilla Finest packs set
 *       Left Alt + F9 and Left Alt + F10 through Multi Key Bindings' modifiers);</li>
 *   <li>switch the elytra swap on or off (no key at first);</li>
 *   <li>flying speed: held while scrolling in creative flight (Left Alt at first, as Fly Speed Modifier, which the
 *       packs used before; read by {@link FlySpeed}, left out with another flying speed mod);</li>
 *   <li>walking speed: held while scrolling on foot (Caps Lock at first, as the Vanilla Finest packs had it for
 *       Scroll Walk; read by {@link WalkSpeed}, left out with Scroll Walk);</li>
 *   <li>see in the dark on or off (G at first, as the Vanilla Finest packs had it for Lumina and Gamma Utils; works
 *       only while {@code see_in_the_dark} is on, left out with those mods);</li>
 *   <li>open behind signs on or off (no key at first, left out with Reach Behind);</li>
 *   <li>back to the previous recipe after a ghost ingredient click (Backspace at first; read by the ghost ingredient
 *       mixins in the crafting screen, only on versions with ghost ingredients);</li>
 *   <li>next music track (no key at first, left out with Simple Music Control): stops the background music and starts
 *       a new track at once, picked by the game from the music that fits the moment, as it picks the next one by
 *       itself, so resource packs that change the music lists apply. It came from Modpack Patches on 27 December
 *       2026.</li>
 * </ul>
 * The first three, open behind signs and see in the dark flip a state in the settings file and show the new state
 * above the hotbar. The keys are added to the game's key list when the options are loaded ({@code OptionsKeysMixin}) and read once per tick
 * ({@code ClientTickMixin}). The elytra swap key is left out while a mod that clashes with the elytra swap is
 * installed ({@link Overlaps}), as the swap itself is then off.
 */
public final class KeyBinds {
    /** No key: the game's own "unknown" key (0 on 26.x, where -1 makes KeyMapping.setAll crash; -1 on 1.21.x). */
    private static final int NONE = InputConstants.UNKNOWN.getValue();

    private static KeyMapping hideNameTags;
    private static KeyMapping ownNameTag;
    private static KeyMapping elytraSwap;
    private static KeyMapping seeInTheDark;
    private static KeyMapping openBehind;
    private static KeyMapping ghostBack;
    private static KeyMapping nextTrack;
    private static List<KeyMapping> all;

    private KeyBinds() {}

    /** The keys to add to the game's list, created the first time they are asked for. */
    public static synchronized List<KeyMapping> mappings() {
        if (all == null) {
            List<KeyMapping> list = new ArrayList<>();
            if (NameTags.HIDE_AVAILABLE) {
                hideNameTags = GameCompat.key("key.convenience-tweaks.hide_name_tags", NONE);
                list.add(hideNameTags);
            }
            if (NameTags.OWN_AVAILABLE) {
                ownNameTag = GameCompat.key("key.convenience-tweaks.own_name_tag", NONE);
                list.add(ownNameTag);
            }
            if (Overlaps.installed(Overlaps.ELYTRA) == null) {
                elytraSwap = GameCompat.key("key.convenience-tweaks.elytra_swap", NONE);
                list.add(elytraSwap);
            }
            if (Overlaps.installed(Overlaps.FLY_SPEED) == null) {
                KeyMapping flySpeed = GameCompat.key("key.convenience-tweaks.fly_speed", InputConstants.KEY_LALT);
                FlySpeed.setKey(flySpeed);
                list.add(flySpeed);
            }
            if (Overlaps.installed(Overlaps.WALK_SPEED) == null) {
                KeyMapping walkSpeed = GameCompat.key("key.convenience-tweaks.walk_speed", InputConstants.KEY_CAPSLOCK);
                WalkSpeed.setKey(walkSpeed);
                list.add(walkSpeed);
            }
            if (Overlaps.installed(Overlaps.SEE_IN_THE_DARK) == null) {
                seeInTheDark = GameCompat.key("key.convenience-tweaks.see_in_the_dark", InputConstants.KEY_G);
                list.add(seeInTheDark);
            }
            if (Overlaps.installed(Overlaps.OPEN_BEHIND) == null) {
                openBehind = GameCompat.key("key.convenience-tweaks.open_behind_signs", NONE);
                list.add(openBehind);
            }
            if (Overlaps.installed(Overlaps.NEXT_TRACK) == null) {
                nextTrack = GameCompat.key("key.convenience-tweaks.next_music_track", NONE);
                list.add(nextTrack);
            }
            if (ScreenCompat.GHOST_INGREDIENTS) {
                ghostBack = GameCompat.key("key.convenience-tweaks.ghost_back", InputConstants.KEY_BACKSPACE);
                list.add(ghostBack);
            }
            all = List.copyOf(list);
        }
        return all;
    }

    /** The key that goes back after a ghost ingredient click, or null when that tweak has no key here. */
    public static KeyMapping ghostBack() {
        return ghostBack;
    }

    /**
     * Whether a key that is held while scrolling is down. Flying speed and walking speed can be set to the same
     * key, as only one of them applies at a time; on 1.21.1 the game then tells only one of the two key bindings
     * that the key is down (one binding per key, read in the 1.21.1 jar; a list per key from 1.21.11 on), so the
     * mod's other bindings on the same key are asked too.
     */
    public static boolean down(KeyMapping key) {
        if (key.isDown()) return true;
        List<KeyMapping> keys = all;
        if (keys == null || key.isUnbound()) return false;
        for (KeyMapping other : keys) {
            if (other != key && other.same(key) && other.isDown()) return true;
        }
        return false;
    }

    /** Called at the end of every client tick: handles the key presses of this tick. */
    public static void tick(Minecraft mc) {
        if (all == null || mc.player == null) return;
        flipIfPressed(mc, hideNameTags, Tweaks.NAME_TAGS_HIDDEN);
        flipIfPressed(mc, ownNameTag, Tweaks.OWN_NAME_TAG_SHOWN);
        flipIfPressed(mc, elytraSwap, Tweaks.ELYTRA_SWAP);
        flipIfPressed(mc, openBehind, Tweaks.OPEN_BEHIND_SIGNS);
        if (seeInTheDark != null && Tweaks.seeInTheDark() && seeInTheDark.consumeClick()) {
            flip(mc, Tweaks.SEEING_IN_THE_DARK);
        }
        if (nextTrack != null && nextTrack.consumeClick()) nextTrack(mc);
        // a key pressed several times within one tick counts once; the ghost key is read in the crafting screen
        for (KeyMapping k : all) {
            while (k.consumeClick()) {
                // drop the extra presses
            }
        }
    }

    /** Stops the music playing now and starts a track that fits the moment, as the game picks one itself. */
    private static void nextTrack(Minecraft mc) {
        MusicManager manager = mc.getMusicManager();
        manager.stopPlaying();
        Music music = mc.getSituationalMusic();
        if (music != null) manager.startPlaying(music);
    }

    private static void flipIfPressed(Minecraft mc, KeyMapping binding, String key) {
        if (binding != null && binding.consumeClick()) flip(mc, key);
    }

    private static void flip(Minecraft mc, String key) {
        boolean on = !Tweaks.isOn(key);
        Tweaks.set(key, on);
        GameCompat.message(mc.player, Component.translatable("convenience-tweaks.message." + key + (on ? ".on" : ".off")));
    }
}
