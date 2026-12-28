package io.github.hiveko.conveniencetweaks.mixin.screenshot;

import java.util.function.Consumer;

import io.github.hiveko.conveniencetweaks.SilentScreenshots;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/**
 * Silent screenshots: the F2 key calls {@code Screenshot.grab(File, RenderTarget, Consumer)} in every supported
 * version (from 26.2 through {@code grab(Minecraft, boolean)}); its last argument receives the chat messages about
 * the screenshot. This wraps it at the start of the method ({@link SilentScreenshots#wrap}). The method has the same
 * signature in all versions, unlike the lambdas inside it that build the message. Not applied when Essential is
 * installed ({@code Overlaps}).
 */
@Mixin(Screenshot.class)
public abstract class SilentScreenshotsMixin {
    @ModifyVariable(method = "grab(Ljava/io/File;Lcom/mojang/blaze3d/pipeline/RenderTarget;Ljava/util/function/Consumer;)V",
            at = @At("HEAD"), argsOnly = true)
    // Called by Mixin. skipcq: JAVA-W0324
    private static Consumer<Component> convenienceTweaks$silentScreenshot(Consumer<Component> messages) {
        return Tweaks.silentScreenshots() ? SilentScreenshots.wrap(messages) : messages;
    }
}
