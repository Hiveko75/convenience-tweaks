package io.github.hiveko.conveniencetweaks.mixin.locatorheads;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.github.hiveko.conveniencetweaks.LocatorHeads;
import io.github.hiveko.conveniencetweaks.HudDrawing;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import net.minecraft.resources.Identifier;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Faces (players, the pillager head of raider markers) and compass letters on the locator bar ({@link LocatorHeads}); 26.1.2. */
@Mixin(LocatorBarRenderer.class)
public abstract class LocatorHeadsMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$head(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y,
            int width, int height, int colour, Operation<Void> original, @Local TrackedWaypoint waypoint) {
        if (!HudDrawing.drawHead(graphics, sprite, x, y, width, height, colour, waypoint)) {
            original.call(graphics, pipeline, sprite, x, y, width, height, colour);
        }
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void convenienceTweaks$letters(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!LocatorHeads.lettersShown()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.getCameraEntity() == null) return;
        float yaw = mc.gameRenderer.getMainCamera().yaw();
        HudDrawing.letters(graphics, mc, yaw);
    }
}
