package io.github.hiveko.conveniencetweaks.mixin.nametags;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hide name tags and show your own name tag (keys), 26.2 and newer: the game asks "show this entity's name?" in
 * {@code EntityRenderer.extractNameTags}; the answer is changed there ({@link NameTags#show}). 1.21.11 and 26.1.2
 * use {@code NameTagShowMixin}. Not applied when Toggle Nametags is installed ({@code MixinPlugin}).
 */
@Mixin(EntityRenderer.class)
public abstract class NameTagShowLateMixin {
    @WrapOperation(method = "extractNameTags", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean convenienceTweaks$nameTag(EntityRenderer<?, ?> renderer, Entity entity, double distanceSq,
                                              Operation<Boolean> original) {
        return NameTags.show(entity, original.call(renderer, entity, distanceSq));
    }
}
