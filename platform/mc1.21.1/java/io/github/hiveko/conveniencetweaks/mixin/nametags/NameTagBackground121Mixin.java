package io.github.hiveko.conveniencetweaks.mixin.nametags;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Options;
import net.minecraft.client.renderer.entity.EntityRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Clean name tags (1.21.1): the name tag's dark background gets no opacity, so only the text is drawn. Only the name
 * tag's call is changed; chat and text displays keep the player's text background setting. Not applied when Toggle
 * Nametags is installed ({@code MixinPlugin}).
 */
@Mixin(EntityRenderer.class)
public abstract class NameTagBackground121Mixin {
    @WrapOperation(method = "renderNameTag", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/Options;getBackgroundOpacity(F)F"))
    private float convenienceTweaks$noBackground(Options options, float fallback, Operation<Float> original) {
        return Tweaks.cleanNameTags() ? 0F : original.call(options, fallback);
    }
}
