package io.github.hiveko.conveniencetweaks.mixin.locatorheads;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import io.github.hiveko.conveniencetweaks.LocatorHeads;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.gui.contextualbar.LocatorBarRenderer;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.waypoints.TrackedWaypoint;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Player heads and compass letters on the locator bar ({@link LocatorHeads}); 26.1.2. */
@Mixin(LocatorBarRenderer.class)
public abstract class LocatorHeadsMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private void convenienceTweaks$head(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y,
            int width, int height, int colour, Operation<Void> original, @Local TrackedWaypoint waypoint) {
        PlayerInfo player = width == 9 && height == 9 ? LocatorHeads.player(waypoint) : null;
        if (player == null) {
            original.call(graphics, pipeline, sprite, x, y, width, height, colour);
            return;
        }
        int ring = colour | 0xFF000000;
        graphics.fill(x + 1, y, x + 8, y + 9, ring);
        graphics.fill(x, y + 1, x + 9, y + 8, ring);
        PlayerFaceExtractor.extractRenderState(graphics, LocatorHeads.skin(player), x + 1, y + 1, 7, player.showHat(), false, -1);
    }

    @Inject(method = "extractRenderState", at = @At("TAIL"))
    private void convenienceTweaks$letters(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        if (!LocatorHeads.lettersShown()) return;
        float yaw = LocatorHeads.cameraYaw();
        if (Float.isNaN(yaw)) return;
        Minecraft mc = Minecraft.getInstance();
        int top = graphics.guiHeight() - 24 - 5;
        int middle = Mth.ceil((graphics.guiWidth() - 9) / 2.0F);
        for (int i = 0; i < LocatorHeads.LETTERS.length; i++) {
            int offset = LocatorHeads.letterOffset(i, yaw);
            if (offset == LocatorHeads.HIDDEN) continue;
            String letter = LocatorHeads.LETTERS[i];
            graphics.text(mc.font, letter, middle + offset + (9 - mc.font.width(letter)) / 2, top - 2, 0xFFFFFFFF);
        }
    }
}
