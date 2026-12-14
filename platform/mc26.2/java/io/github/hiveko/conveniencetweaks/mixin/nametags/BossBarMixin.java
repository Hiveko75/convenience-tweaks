package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hide boss bar (key): the boss bars are not taken into the HUD's render state, so they are not drawn. 26.x
 * ({@code BossHealthOverlay.extractRenderState}); 1.21.x uses {@code BossBarRenderMixin}. Not applied when Toggle
 * Nametags is installed ({@code MixinPlugin}).
 */
@Mixin(BossHealthOverlay.class)
public abstract class BossBarMixin {
    @Inject(method = "extractRenderState", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$hide(CallbackInfo ci) {
        if (Tweaks.bossBarHidden()) ci.cancel();
    }
}
