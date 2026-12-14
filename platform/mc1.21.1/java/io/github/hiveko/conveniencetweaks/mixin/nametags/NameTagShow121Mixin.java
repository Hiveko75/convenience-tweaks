package io.github.hiveko.conveniencetweaks.mixin.nametags;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Hide name tags and show your own name tag (keys), 1.21.1: changes the game's answer to "show this entity's name?"
 * in {@code EntityRenderer.render}, where every renderer asks it ({@link NameTags#show}). Not applied when Toggle
 * Nametags is installed.
 */
@Mixin(EntityRenderer.class)
public abstract class NameTagShow121Mixin {
    @WrapOperation(method = "render", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/renderer/entity/EntityRenderer;shouldShowName(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean convenienceTweaks$nameTag(EntityRenderer<?> renderer, Entity entity, Operation<Boolean> original) {
        return NameTags.show(entity, original.call(renderer, entity));
    }
}
