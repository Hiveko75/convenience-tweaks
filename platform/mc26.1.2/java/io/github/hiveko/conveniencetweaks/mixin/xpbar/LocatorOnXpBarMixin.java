package io.github.hiveko.conveniencetweaks.mixin.xpbar;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import org.apache.commons.lang3.tuple.Pair;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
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
@Mixin(Gui.class)
public abstract class LocatorOnXpBarMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Shadow
    private Pair<?, ?> contextualInfoBar;

    @Unique
    private boolean convenienceTweaks$locatorWanted;

    @Unique
    private LocatorBarRenderer convenienceTweaks$locator;

    @Inject(method = "nextContextualInfoState", at = @At("HEAD"))
    private void convenienceTweaks$resetLocator(CallbackInfoReturnable<?> cir) {
        convenienceTweaks$locatorWanted = false;
    }

    /**
     * With the switch on the locator counts as wanted even without waypoints, so the compass letters always show (as
     * Head Tracker's "force locator bar" did in the packs).
     */
    @ModifyExpressionValue(method = "nextContextualInfoState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/waypoints/ClientWaypointManager;hasWaypoints()Z"))
    private boolean convenienceTweaks$alwaysLocator(boolean original) {
        return original || Tweaks.locatorOnXpBar();
    }

    @ModifyExpressionValue(method = "nextContextualInfoState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;willPrioritizeJumpInfo()Z"))
    private boolean convenienceTweaks$jumpWithLocator(boolean original) {
        if (Tweaks.locatorOnXpBar()) convenienceTweaks$locatorWanted = true;
        return original;
    }

    @ModifyExpressionValue(method = "nextContextualInfoState",
            at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/Gui;willPrioritizeExperienceInfo()Z"))
    private boolean convenienceTweaks$preferXp(boolean original) {
        if (!Tweaks.locatorOnXpBar()) return original;
        convenienceTweaks$locatorWanted = true;
        return true;
    }

    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void convenienceTweaks$drawLocator(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!convenienceTweaks$locatorWanted || !Tweaks.locatorOnXpBar() || contextualInfoBar == null
                || contextualInfoBar.getRight() instanceof LocatorBarRenderer) {
            return;
        }
        if (convenienceTweaks$locator == null) convenienceTweaks$locator = new LocatorBarRenderer(minecraft);
        convenienceTweaks$locator.extractRenderState(graphics, delta);
    }
}
