package io.github.hiveko.conveniencetweaks.mixin.xpbar;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.LocatorVisibility;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import com.mojang.datafixers.util.Pair;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Locator on XP bar ({@code locator_on_xp_bar}). When waypoints exist the game shows the locator bar instead of the
 * XP bar, except for a few seconds after the XP changes ({@code willPrioritizeExperienceInfo}). With the switch on:
 * <ul>
 *   <li>the game's "prefer XP?" answer is yes, so the XP bar stays (creative has no XP and keeps the locator bar);</li>
 *   <li>the locator bar's foreground (the waypoint dots, or the heads and compass letters of Head Tracker, which hooks
 *       the locator bar's own drawing) is drawn right after the XP or jump bar's background, so the level number
 *       stays on top of it. One locator bar is kept for this HUD, not one per frame.</li>
 * </ul>
 * Whether the locator is wanted follows the game's own decision: the "prefer jump?" and "prefer XP?" questions are
 * only asked inside its "waypoints exist" branch, after Head Tracker has had its say there (it can force waypoints on,
 * or off in its border mode). The two bars keep their own drawing untouched. Not applied when a mod that clashes with
 * it is installed ({@code Overlaps}).
 */
@Mixin(Hud.class)
public abstract class LocatorVisibilityMixin implements LocatorVisibility {
    @Shadow private Pair<?, ?> contextualInfoBar;

    @Unique
    private final LocatorVisibility.Selection convenienceTweaks$selection = new LocatorVisibility.Selection();

    @Inject(method = "nextContextualInfoState", at = @At("HEAD"))
    private void convenienceTweaks$resetLocator(CallbackInfoReturnable<?> cir) {
        convenienceTweaks$selection.reset();
    }

    /**
     * With the switch on the locator counts as wanted even without waypoints, so the compass letters always show (as
     * Head Tracker's "force locator bar" did in the packs).
     */
    @ModifyExpressionValue(method = "nextContextualInfoState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/waypoints/ClientWaypointManager;hasWaypoints()Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$alwaysLocator(boolean original) {
        return convenienceTweaks$selection.hasWaypoints(original);
    }

    @ModifyExpressionValue(method = "nextContextualInfoState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;willPrioritizeJumpInfo()Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$jumpWithLocator(boolean original) {
        return convenienceTweaks$selection.prioritizeJump(original);
    }

    @ModifyExpressionValue(method = "nextContextualInfoState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Hud;willPrioritizeExperienceInfo()Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$preferXp(boolean original) {
        return convenienceTweaks$selection.prioritizeExperience(original);
    }

    @Override
    public boolean convenienceTweaks$drawWaypoints() {
        return convenienceTweaks$selection.draw() && contextualInfoBar != null
                && !(contextualInfoBar.getSecond() instanceof LocatorBar);
    }
}
