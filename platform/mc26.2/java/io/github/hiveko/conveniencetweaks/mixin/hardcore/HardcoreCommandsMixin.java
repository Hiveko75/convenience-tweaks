package io.github.hiveko.conveniencetweaks.mixin.hardcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.screens.options.WorldOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Commands in hardcore, World Options screen (pause menu): "Allow Commands" is greyed out in a hardcore world unless
 * you already have commands. With this on, the button's hardcore check sees a normal world. The Open to LAN screen
 * has its own lock ({@link HardcoreCommandsLanMixin}). 26.2 only (26.3 and 26.4 have one World Options screen).
 */
@Mixin(WorldOptionsScreen.class)
public abstract class HardcoreCommandsMixin {
    @ModifyExpressionValue(method = "createAllowCommandsButton", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/server/IntegratedServer;isHardcore()Z"))
    private boolean convenienceTweaks$allowInHardcore(boolean hardcore) {
        return hardcore && !Tweaks.commandsInHardcore();
    }
}
