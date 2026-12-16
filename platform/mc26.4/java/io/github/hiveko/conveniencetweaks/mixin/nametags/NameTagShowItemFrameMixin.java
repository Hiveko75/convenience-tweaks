package io.github.hiveko.conveniencetweaks.mixin.nametags;

import io.github.hiveko.conveniencetweaks.NameTags;
import net.minecraft.client.renderer.entity.ItemFrameRenderer;
import net.minecraft.world.entity.decoration.ItemFrame;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Hide name tags / own name tag: ItemFrameRenderer's own {@code shouldShowName} (see {@code NameTagShowLateMixin}). May find nothing. */
@Mixin(ItemFrameRenderer.class)
public abstract class NameTagShowItemFrameMixin {
    @Inject(method = "shouldShowName(Lnet/minecraft/world/entity/decoration/ItemFrame;D)Z", at = @At("RETURN"), cancellable = true, require = 0)
    private void convenienceTweaks$nameTag(ItemFrame entity, double distanceSq, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(NameTags.show(entity, cir.getReturnValueZ()));
    }
}
