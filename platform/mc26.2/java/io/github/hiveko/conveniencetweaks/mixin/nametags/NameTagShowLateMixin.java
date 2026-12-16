package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hide name tags and show your own name tag (keys), 26.2 and newer: the answer of {@code shouldShowName} ("show this
 * entity's name?") is changed where each renderer returns it ({@link NameTags#show}). 1.21.11 and 26.1.2 use
 * {@code NameTagShowMixin}.
 *
 * <p>1.0.1 wrapped the call in {@code EntityRenderer.extractNameTags}. With Essential, which changes the same method
 * through its own copy of MixinExtras, that wrap found no target and the game crashed at start. Now these are plain
 * injections at the end of each renderer's own {@code shouldShowName}: this one (EntityRenderer) and
 * {@code NameTagShowLivingMixin}, {@code NameTagShowMobMixin}, {@code NameTagShowAvatarMixin},
 * {@code NameTagShowArmorStandMixin}, {@code NameTagShowItemFrameMixin} for the renderers that declare their own.
 * A renderer that calls its parent's method gets the change twice, which gives the same answer.
 */
@Mixin(EntityRenderer.class)
public abstract class NameTagShowLateMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Entity;D)Z", at = @At("RETURN"), cancellable = true)
    private void convenienceTweaks$nameTag(Entity entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NameTags.show(entity, cir.getReturnValueZ()));
    }
}
