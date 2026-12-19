package io.github.hiveko.conveniencetweaks.mixin.enderman;

import io.github.hiveko.conveniencetweaks.Tweaks;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * No enderman grief ({@code no_enderman_grief}): an enderman's "pick up a block" goal never starts, so endermen don't
 * take blocks; one already carrying a block still puts it down (that is another goal). The goal runs on the world's
 * server, so this works where that server runs in this game: singleplayer and worlds opened to LAN; on other servers
 * the server decides. The class is called EnderMan in this version (1.21.11).
 */
@Mixin(targets = "net.minecraft.world.entity.monster.EnderMan$EndermanTakeBlockGoal")
public abstract class EndermanGriefMixin {
    @Inject(method = "canUse", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$noGrief(CallbackInfoReturnable<Boolean> cir) {
        if (Tweaks.noEndermanGrief()) cir.setReturnValue(false);
    }
}
