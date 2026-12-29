package io.github.hiveko.conveniencetweaks.mixin.xpbar;

import io.github.hiveko.conveniencetweaks.LocatorVisibility;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Draw the locator only when the selected contextual bar does not already draw it. */
@Mixin(Gui.class)
public abstract class LocatorOnXpBarMixin {
    @Unique
    private LocatorBarRenderer convenienceTweaks$locator;

    @Inject(method = "renderHotbarAndDecorations", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/contextualbar/ContextualBarRenderer;renderBackground(Lnet/minecraft/client/gui/GuiGraphics;Lnet/minecraft/client/DeltaTracker;)V", shift = At.Shift.AFTER))
    private void convenienceTweaks$drawLocator(GuiGraphics graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!((LocatorVisibility) this).convenienceTweaks$drawWaypoints()) return;
        if (convenienceTweaks$locator == null) convenienceTweaks$locator = new LocatorBarRenderer(Minecraft.getInstance());
        convenienceTweaks$locator.render(graphics, delta);
    }
}
