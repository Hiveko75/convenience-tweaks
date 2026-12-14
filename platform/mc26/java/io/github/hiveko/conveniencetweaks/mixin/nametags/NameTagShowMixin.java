package io.github.hiveko.conveniencetweaks.mixin.nametags;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hide name tags and show your own name tag (keys): changes the game's answer to "show this entity's name?" where
 * the name tag is taken into the render state ({@link NameTags#show}). This one is for 1.21.11 and 26.1.2, where
 * that happens in {@code extractRenderState}; 26.2 and newer ask in {@code extractNameTags} and have their own copy.
 * Every renderer goes through this one call, whichever {@code shouldShowName} it overrides. Not applied when Toggle
 * Nametags is installed ({@code MixinPlugin}).
 */
@Mixin(EntityRenderer.class)
public abstract class NameTagShowMixin {
    @WrapOperation(method = "extractRenderState", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z"))
    private boolean convenienceTweaks$nameTag(EntityRenderer<?, ?> renderer, Entity entity, double distanceSq,
                                              Operation<Boolean> original) {
        return NameTags.show(entity, original.call(renderer, entity, distanceSq));
    }
}
