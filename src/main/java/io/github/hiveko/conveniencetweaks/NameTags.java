package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.Entity;

/**
 * Name tags: whether an entity's name tag is drawn, with the hide key and the own name tag key ({@link KeyBinds}).
 * The game never draws your own name tag; with {@code own_name_tag_shown} on it is drawn in third person, unless
 * the HUD is hidden (F1). Two field reads per entity per frame.
 */
public final class NameTags {
    // A saved toggle must not keep affecting rendering when its key is absent.
    static final boolean HIDE_AVAILABLE = Overlaps.installed(Overlaps.HIDE_NAMES) == null;
    static final boolean OWN_AVAILABLE = Overlaps.installed(Overlaps.OWN_NAME) == null;

    private NameTags() {}

    /** The game's answer ({@code vanilla}) changed by the keys' states. */
    public static boolean show(Entity entity, boolean vanilla) {
        if (HIDE_AVAILABLE && Tweaks.nameTagsHidden()) return false;
        if (vanilla || !OWN_AVAILABLE || !Tweaks.ownNameTagShown()) return vanilla;
        Minecraft mc = Minecraft.getInstance();
        return entity == mc.player && entity == mc.getCameraEntity()
                && !mc.options.getCameraType().isFirstPerson() && !GameCompat.hudHidden(mc);
    }
}
