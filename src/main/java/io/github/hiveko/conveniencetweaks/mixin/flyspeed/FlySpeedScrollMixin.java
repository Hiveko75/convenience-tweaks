package io.github.hiveko.conveniencetweaks.mixin.flyspeed;

import io.github.hiveko.conveniencetweaks.FlySpeed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Flying speed on the wheel: with the "Flying speed" key held while flying in creative or spectator mode, a scroll changes the
 * flying speed ({@link FlySpeed}) and nothing else, so the hotbar stays where it is. {@code onScroll(long, double,
 * double)} has the same arguments in 1.21.1 to 26.4.1. Left out while another flying speed mod is installed.
 */
@Mixin(MouseHandler.class)
public abstract class FlySpeedScrollMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$flySpeed(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (vertical != 0 && FlySpeed.scroll(minecraft, vertical)) ci.cancel();
    }
}
