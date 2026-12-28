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
    private record Conflict(String packagePart, String tweak) {}

    /** Check packages in order and ask the loader only about the first match. */
    private static final List<Conflict> CONFLICTS = List.of(
            new Conflict(".mixin.ghast.", Overlaps.GHAST),
            new Conflict(".mixin.doors.", Overlaps.DOORS),
            new Conflict(".mixin.elytra.", Overlaps.ELYTRA),
            new Conflict(".mixin.xpbar.", Overlaps.XP_BAR),
            new Conflict(".mixin.keyoverlay.", Overlaps.KEYS),
            new Conflict(".mixin.newitems.", Overlaps.NEW_ITEMS),
            new Conflict(".mixin.highlights.", Overlaps.HIGHLIGHTS),
            new Conflict(".mixin.backup.", Overlaps.BACKUP),
            new Conflict(".mixin.stats.", Overlaps.STATS),
            new Conflict(".mixin.screenshot.", Overlaps.SCREENSHOTS),
            new Conflict(".mixin.flyspeed.", Overlaps.FLY_SPEED),
            new Conflict(".mixin.walkspeed.", Overlaps.WALK_SPEED),
            new Conflict(".mixin.seeinthedark.", Overlaps.SEE_IN_THE_DARK),
            new Conflict(".mixin.hitthrough.", Overlaps.HIT_THROUGH),
            new Conflict(".mixin.openbehind.", Overlaps.OPEN_BEHIND),
            new Conflict(".mixin.armorbars.", Overlaps.ARMOR_BARS),
            new Conflict(".mixin.locatorheads.", Overlaps.LOCATOR_HEADS));

    @Override
    public void onLoad(String mixinPackage) {
    }

    @Override
    public String getRefMapperConfig() {
        return null;
    }

    @Override
    public boolean shouldApplyMixin(String targetClassName, String mixinClassName) {
        for (Conflict conflict : CONFLICTS) {
            if (mixinClassName.contains(conflict.packagePart())) {
                return Overlaps.installed(conflict.tweak()) == null;
            }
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
