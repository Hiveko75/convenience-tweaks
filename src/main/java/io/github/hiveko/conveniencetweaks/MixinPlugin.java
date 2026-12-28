package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Leaves a tweak's mixins out when a mod that clashes with it is installed ({@link Overlaps}): double doors, the
 * elytra swap, locator on XP bar, key overlay, new item marks, item highlights, search in statistics, backup
 * before upgrade with Cherished Worlds, silent screenshots with Essential, and the flying speed scroll with another
 * flying speed mod (Axiom among them), the walking speed scroll with Scroll Walk, see in the dark with Lumina or
 * Gamma Utils, the armor bars with a
 * microDurability mod, and the locator bar's face drawing with Locator Heads, which replaces the same drawing call
 * outright. Every other tweak is applied whatever else is installed.
 */
public class MixinPlugin implements IMixinConfigPlugin {
    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        if (mixinClassName.contains(".mixin.ghast.")) return Overlaps.installed(Overlaps.GHAST) == null;
        if (mixinClassName.contains(".mixin.doors.")) return Overlaps.installed(Overlaps.DOORS) == null;
        if (mixinClassName.contains(".mixin.elytra.")) return Overlaps.installed(Overlaps.ELYTRA) == null;
        if (mixinClassName.contains(".mixin.xpbar.")) return Overlaps.installed(Overlaps.XP_BAR) == null;
        if (mixinClassName.contains(".mixin.keyoverlay.")) return Overlaps.installed(Overlaps.KEYS) == null;
        if (mixinClassName.contains(".mixin.newitems.")) return Overlaps.installed(Overlaps.NEW_ITEMS) == null;
        if (mixinClassName.contains(".mixin.highlights.")) return Overlaps.installed(Overlaps.HIGHLIGHTS) == null;
        if (mixinClassName.contains(".mixin.backup.")) return Overlaps.installed(Overlaps.BACKUP) == null;
        if (mixinClassName.contains(".mixin.stats.")) return Overlaps.installed(Overlaps.STATS) == null;
        if (mixinClassName.contains(".mixin.screenshot.")) return Overlaps.installed(Overlaps.SCREENSHOTS) == null;
        if (mixinClassName.contains(".mixin.flyspeed.")) return Overlaps.installed(Overlaps.FLY_SPEED) == null;
        if (mixinClassName.contains(".mixin.walkspeed.")) return Overlaps.installed(Overlaps.WALK_SPEED) == null;
        if (mixinClassName.contains(".mixin.seeinthedark.")) {
            return Overlaps.installed(Overlaps.SEE_IN_THE_DARK) == null;
        }
        if (mixinClassName.contains(".mixin.hitthrough.")) return Overlaps.installed(Overlaps.HIT_THROUGH) == null;
        if (mixinClassName.contains(".mixin.openbehind.")) return Overlaps.installed(Overlaps.OPEN_BEHIND) == null;
        if (mixinClassName.contains(".mixin.armorbars.")) return Overlaps.installed(Overlaps.ARMOR_BARS) == null;
        if (mixinClassName.contains(".mixin.locatorheads.")) {
            return Overlaps.installed(Overlaps.LOCATOR_HEADS) == null;
        }
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return List.of();
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
