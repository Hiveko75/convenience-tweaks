package io.github.hiveko.conveniencetweaks.mixin.xpbar;

import io.github.hiveko.conveniencetweaks.LocatorVisibility;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import net.minecraft.client.gui.contextualbar.LocatorBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draw the locator only when the selected contextual bar does not already draw it. */
@Mixin(Hud.class)
public abstract class LocatorOnXpBarMixin {
    @Unique
    private LocatorBar convenienceTweaks$locator;

    @Inject(method = "extractHotbarAndDecorations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBar;extractBackground(Lnet/minecraft/client/gui/GuiGraphicsExtractor;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void convenienceTweaks$drawLocator(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!((LocatorVisibility) this).convenienceTweaks$drawWaypoints()) return;
        if (convenienceTweaks$locator == null) convenienceTweaks$locator = new LocatorBar(Minecraft.getInstance());
        convenienceTweaks$locator.extractRenderState(graphics, delta);
    }
}
