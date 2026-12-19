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

/** Faces (players, the pillager head of raider markers) and compass letters on the locator bar ({@link LocatorHeads}); 26.1.2. */
@Mixin(LocatorBarRenderer.class)
public abstract class LocatorHeadsMixin {
    @WrapOperation(method = "*", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;blitSprite(Lcom/mojang/blaze3d/pipeline/RenderPipeline;Lnet/minecraft/resources/Identifier;IIIII)V"))
    private void convenienceTweaks$head(GuiGraphicsExtractor graphics, RenderPipeline pipeline, Identifier sprite, int x, int y,
            int width, int height, int colour, Operation<Void> original, @Local TrackedWaypoint waypoint) {
        PlayerInfo player = width == 9 && height == 9 ? LocatorHeads.player(waypoint) : null;
        boolean raider = player == null && width == 9 && height == 9 && LocatorHeads.raider(waypoint);
        if (player == null && !raider) {
            original.call(graphics, pipeline, sprite, x, y, width, height, colour);
            return;
        }
        int box = LocatorHeads.box(waypoint, sprite);
        int scale = LocatorHeads.scale();
        // drawn in screen pixels, so the face and its frame sit on whole pixels at every GUI scale
        graphics.pose().pushMatrix();
        graphics.pose().scale(1.0F / scale, 1.0F / scale);
        if (player != null) {
            int[] l = LocatorHeads.playerLayout(x, y, box, scale);
            int ring = colour | 0xFF000000;
            graphics.fill(l[0] + 1, l[1], l[2] - 1, l[3], ring);
            graphics.fill(l[0], l[1] + 1, l[2], l[3] - 1, ring);
            PlayerFaceExtractor.extractRenderState(graphics, LocatorHeads.skin(player), l[4], l[5], l[6], player.showHat(), false, -1);
        } else {
            int[] l = LocatorHeads.raiderLayout(x, y, box, scale);
            float[] f = LocatorHeads.PILLAGER_FACE_UV;
            float[] n = LocatorHeads.PILLAGER_NOSE_UV;
            graphics.blit(LocatorHeads.PILLAGER, l[0], l[1], l[2], l[3], f[0], f[1], f[2], f[3]);
            graphics.blit(LocatorHeads.PILLAGER, l[4], l[5], l[6], l[7], n[0], n[1], n[2], n[3]);
        }
        graphics.pose().popMatrix();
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
