package io.github.hiveko.conveniencetweaks.mixin.walkspeed;

import io.github.hiveko.conveniencetweaks.WalkSpeed;
import net.minecraft.client.Minecraft;
import net.minecraft.client.MouseHandler;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Walking speed on the wheel: with the "Walking speed" key held while not flying, a scroll changes the chosen
 * walking speed ({@link WalkSpeed}) and nothing else, so the hotbar stays where it is. {@code onScroll(long, double,
 * double)} has the same arguments in 1.21.1 to 26.4.1. Left out while Scroll Walk is installed.
 */
@Mixin(MouseHandler.class)
public abstract class WalkSpeedScrollMixin {
    @Shadow @Final private Minecraft minecraft;

    @Inject(method = "onScroll", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$walkSpeed(long window, double horizontal, double vertical, CallbackInfo ci) {
        if (vertical != 0 && WalkSpeed.scroll(minecraft, vertical)) ci.cancel();
    }
}
