package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.List;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * The mod's keys, in the game's Controls menu under Miscellaneous: hide all name tags (F9), show your own name tag in
 * third person (F10), hide the boss bar and switch the elytra swap on or off (both unbound). Each press flips a state
 * in the settings file and shows the new state above the hotbar. They are added to the game's key list when the
 * options are loaded ({@code OptionsKeysMixin}) and read once per tick ({@code ClientTickMixin}). The name tag keys
 * are left out when Toggle Nametags is installed, the elytra key when JJElytraSwap is, so the same key never does
 * a thing twice.
 */
public final class KeyBinds {
    public static final String JJ_ELYTRA_SWAP = "jjelytraswap";
    public static final String TOGGLE_NAMETAGS = "togglenametags";

    /** GLFW key codes: F9, F10, and -1 for no key. */
    private static final int F9 = 298, F10 = 299, NONE = -1;

    private static KeyMapping hideNameTags;
    private static KeyMapping ownNameTag;
    private static KeyMapping hideBossBar;
    private static KeyMapping elytraSwap;
    private static List<KeyMapping> all;

    private KeyBinds() {}

    /** The keys to add to the game's list, created the first time they are asked for. */
    public static synchronized List<KeyMapping> mappings() {
        if (all == null) {
            FabricLoader loader = FabricLoader.getInstance();
            List<KeyMapping> list = new ArrayList<>();
            if (!loader.isModLoaded(TOGGLE_NAMETAGS)) {
                hideNameTags = GameCompat.key("key.convenience-tweaks.hide_name_tags", F9);
                ownNameTag = GameCompat.key("key.convenience-tweaks.own_name_tag", F10);
                hideBossBar = GameCompat.key("key.convenience-tweaks.hide_boss_bar", NONE);
                list.add(hideNameTags);
                list.add(ownNameTag);
                list.add(hideBossBar);
            }
            if (!loader.isModLoaded(JJ_ELYTRA_SWAP)) {
                elytraSwap = GameCompat.key("key.convenience-tweaks.elytra_swap", NONE);
                list.add(elytraSwap);
            }
            all = List.copyOf(list);
        }
        return all;
    }

    /** Called at the end of every client tick: handles the key presses of this tick. */
    public static void tick(Minecraft mc) {
        if (all == null || mc.player == null) return;
        if (hideNameTags != null && hideNameTags.consumeClick()) flip(mc, Tweaks.NAME_TAGS_HIDDEN);
        if (ownNameTag != null && ownNameTag.consumeClick()) flip(mc, Tweaks.OWN_NAME_TAG_SHOWN);
        if (hideBossBar != null && hideBossBar.consumeClick()) flip(mc, Tweaks.BOSS_BAR_HIDDEN);
        if (elytraSwap != null && elytraSwap.consumeClick()) flip(mc, Tweaks.ELYTRA_SWAP);
        // a key pressed several times within one tick counts once
        for (KeyMapping k : all) {
            while (k.consumeClick()) {
                // drop the extra presses
            }
        }
    }

    private static void flip(Minecraft mc, String key) {
        boolean on = !Tweaks.isOn(key);
        Tweaks.set(key, on);
        GameCompat.message(mc.player, Component.translatable("convenience-tweaks.message." + key + (on ? ".on" : ".off")));
    }
}
