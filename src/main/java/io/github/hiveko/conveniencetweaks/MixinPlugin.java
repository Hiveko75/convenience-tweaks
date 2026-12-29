package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Set;

import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Skip the affected mixins before they can replace another mod's input or rendering hooks.
 * The settings screen and key registration use the same rules in {@link Overlaps}.
 */
public class MixinPlugin implements IMixinConfigPlugin {
    private record Conflict(String packagePart, String tweak) {}

    /** Check packages in order and ask the loader only about the first match. */
    private static final List<Conflict> CONFLICTS = List.of(
            // The roaming goal is independent of steering. Match it before the rest of the package.
            new Conflict(".mixin.ghast.GhastRoamingMixin", Overlaps.GHAST_PARK),
            new Conflict(".mixin.ghast.", Overlaps.GHAST),
            new Conflict(".mixin.clienttweaks.CreativeSearchKeepMixin", Overlaps.CREATIVE_SEARCH),
            new Conflict(".mixin.clienttweaks.CreativeSearchClick", Overlaps.SEARCHES),
            new Conflict(".mixin.clienttweaks.RecipeSearch", Overlaps.SEARCHES),
            new Conflict(".mixin.chat.ChatHistoryMixin", Overlaps.CHAT_HISTORY),
            new Conflict(".mixin.chat.CommandLimitMixin", Overlaps.COMMAND_LIMIT),
            new Conflict(".mixin.doors.", Overlaps.DOORS),
            new Conflict(".mixin.elytra.", Overlaps.ELYTRA),
            new Conflict(".mixin.xpbar.", Overlaps.XP_BAR),
            new Conflict(".mixin.locatormarkers.", Overlaps.MARKERS),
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
        // The same rendering hooks implement both keys. A self-only mod still needs our global hide switch.
        if (mixinClassName.contains(".mixin.nametags.")) {
            return Overlaps.installed(Overlaps.HIDE_NAMES) == null || Overlaps.installed(Overlaps.OWN_NAME) == null;
        }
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
