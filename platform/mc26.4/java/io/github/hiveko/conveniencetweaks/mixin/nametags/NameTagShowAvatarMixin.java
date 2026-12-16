package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.world.entity.Avatar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hide name tags / own name tag: AvatarRenderer's own {@code shouldShowName} (see {@code NameTagShowLateMixin}). May find nothing. */
@Mixin(AvatarRenderer.class)
public abstract class NameTagShowAvatarMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Avatar;D)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void convenienceTweaks$nameTag(Avatar entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NameTags.show(entity, cir.getReturnValueZ()));
    }
}
