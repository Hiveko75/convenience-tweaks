package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hide name tags / own name tag: MobRenderer's own {@code shouldShowName} (see {@code NameTagShowLateMixin}). May find nothing. */
@Mixin(MobRenderer.class)
public abstract class NameTagShowMobMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/Mob;D)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void convenienceTweaks$nameTag(Mob entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NameTags.show(entity, cir.getReturnValueZ()));
    }
}
