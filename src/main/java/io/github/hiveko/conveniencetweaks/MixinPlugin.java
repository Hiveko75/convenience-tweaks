package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Set;

import net.fabricmc.loader.api.FabricLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

/**
 * Leaves a tweak's mixins out when a mod that does the same is installed, so the two never hook the same place:
 * Client Tweaks (searches, own particles, log stripping, ghost ingredients), A Minor Convenience (flying on the
 * ground), Disable Hotbar Wrap, Yeetus Experimentus, JJElytraSwap (elytra swap), Toggle Nametags (name tags) and
 * More Chat History (the chat line limit; the command history tweak is not affected), Silent Screenshots or Essential
 * (silent screenshots), DualBar (locator on XP bar), Remember My Txt (keep unused options), Key Overlay (key overlay),
 * Search Stats (search in statistics), Highlighter (new item marks), and Double Doors or Open Together (double doors:
 * either would toggle the partner door a second time).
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
        FabricLoader loader = FabricLoader.getInstance();
        if (mixinClassName.contains(".mixin.clienttweaks.")) return !loader.isModLoaded("clienttweaks");
        if (mixinClassName.contains(".mixin.flight.")) return !loader.isModLoaded("a-minor-convenience");
        if (mixinClassName.contains(".mixin.hotbar.")) return !loader.isModLoaded("disablehotbarwrap");
        if (mixinClassName.contains(".mixin.experimental.")) return !loader.isModLoaded("yeetusexperimentus");
        if (mixinClassName.contains(".mixin.elytra.")) return !loader.isModLoaded(KeyBinds.JJ_ELYTRA_SWAP);
        if (mixinClassName.contains(".mixin.nametags.")) return !loader.isModLoaded(KeyBinds.TOGGLE_NAMETAGS);
        if (mixinClassName.contains(".mixin.doors.")) {
            return !loader.isModLoaded(Tweaks.DOUBLE_DOORS_MOD) && !loader.isModLoaded(Tweaks.OPEN_TOGETHER);
        }
        if (mixinClassName.contains(".mixin.screenshot.")) {
            // Essential checked here, not through Tweaks.essentialLoaded(): calling into Tweaks would load that class,
            // and the game classes it touches, before the mixins are applied (constants are inlined and safe).
            return !loader.isModLoaded(Tweaks.SILENT_SCREENSHOTS_MOD) && !loader.isModLoaded("essential")
                    && !loader.isModLoaded("essential-container");
        }
        if (mixinClassName.contains(".mixin.xpbar.")) return !loader.isModLoaded(Tweaks.DUALBAR);
        if (mixinClassName.contains(".mixin.keyoverlay.")) return !loader.isModLoaded(Tweaks.KEY_OVERLAY_MOD);
        if (mixinClassName.contains(".mixin.stats.")) return !loader.isModLoaded(Tweaks.SEARCH_STATS);
        if (mixinClassName.contains(".mixin.options.")) return !loader.isModLoaded(Tweaks.REMEMBER_MY_TXT);
        if (mixinClassName.contains(".mixin.newitems.")) return !loader.isModLoaded(Tweaks.HIGHLIGHTER);
        if (mixinClassName.endsWith(".mixin.chat.ChatHistoryMixin")) return !loader.isModLoaded(Tweaks.MORE_CHAT_HISTORY);
        return true;
    }

    @Override
    public void acceptTargets(Set<String> myTargets, Set<String> otherTargets) {
    }

    @Override
    public List<String> getMixins() {
        return null;
    }

    @Override
    public void preApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }

    @Override
    public void postApply(String targetClassName, ClassNode targetClass, String mixinClassName, IMixinInfo mixinInfo) {
    }
}
