package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.BossHealthOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Hide boss bar (key): the boss bars are not drawn. 1.21.1 and 1.21.11 ({@code BossHealthOverlay.render}); 26.x has
 * {@code BossBarMixin} in its own folder. Not applied when Toggle Nametags is installed ({@code MixinPlugin}).
 */
@Mixin(BossHealthOverlay.class)
public abstract class BossBarRenderMixin {
    @Inject(method = "render", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$hide(CallbackInfo ci) {
        if (Tweaks.bossBarHidden()) ci.cancel();
    }
}
