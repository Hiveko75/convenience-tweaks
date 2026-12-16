package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.ArmorStandRenderer;
import net.minecraft.world.entity.decoration.ArmorStand;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hide name tags / own name tag: ArmorStandRenderer's own {@code shouldShowName} (see {@code NameTagShowLateMixin}). May find nothing. */
@Mixin(ArmorStandRenderer.class)
public abstract class NameTagShowArmorStandMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/decoration/ArmorStand;D)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void convenienceTweaks$nameTag(ArmorStand entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NameTags.show(entity, cir.getReturnValueZ()));
    }
}
