package io.github.hiveko.conveniencetweaks.mixin.hardcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.screens.WorldOptionsScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Commands in hardcore: the World Options screen (pause menu) greys out "Allow Commands" in a hardcore world unless
 * you already have commands. With this on, the button's hardcore check sees a normal world, so commands can be
 * switched on. Only that one check is changed: game rules, game modes and the other hardcore locks stay. The server
 * itself has no hardcore check for commands (read in 26.3, 26.4 and 26.4.1).
 */
@Mixin(WorldOptionsScreen.class)
public abstract class HardcoreCommandsMixin {
    @ModifyExpressionValue(method = "createAllowCommandsButton", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/server/IntegratedServer;isHardcore()Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$allowInHardcore(boolean hardcore) {
        return hardcore && !Tweaks.commandsInHardcore();
    }
}
