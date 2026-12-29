package io.github.hiveko.conveniencetweaks.mixin.walkspeed;

import io.github.hiveko.conveniencetweaks.WalkSpeed;
import net.minecraft.client.multiplayer.ClientPacketListener;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Restore the old player's base before either respawn path copies it to the new player. */
@Mixin(ClientPacketListener.class)
public abstract class WalkSpeedRespawnMixin {
    @Inject(method = "handleRespawn", at = {
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeMap;"
                    + "assignAllValues(Lnet/minecraft/world/entity/ai/attributes/AttributeMap;)V"),
            @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/attributes/AttributeMap;"
                    + "assignBaseValues(Lnet/minecraft/world/entity/ai/attributes/AttributeMap;)V")
    })
    private void convenienceTweaks$restoreSpeed(CallbackInfo ci) {
        WalkSpeed.beforeAttributeCopy();
    }
}
