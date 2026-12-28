package io.github.hiveko.conveniencetweaks.mixin.hardcore;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.MultiplayerOptionsScreen;
import net.minecraft.client.gui.screens.options.WorldOptionsScreen;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.world.level.GameType;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Commands in hardcore, Open to LAN screen of 26.2: one hardcore check greys out both the game mode for other
 * players and "Allow Commands". With this on, the check sees a normal world, and the game mode button is greyed out
 * again afterwards with the game's own hardcore tooltip, so only commands become possible.
 */
@Mixin(MultiplayerOptionsScreen.class)
public abstract class HardcoreCommandsLanMixin {
    @ModifyExpressionValue(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/server/IntegratedServer;isHardcore()Z"))
    // Called by Mixin. skipcq: JAVA-W0324
    private boolean convenienceTweaks$allowInHardcore(boolean hardcore) {
        return hardcore && !Tweaks.commandsInHardcore();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void convenienceTweaks$keepGameModeLocked(CallbackInfo ci) {
        IntegratedServer server = Minecraft.getInstance().getSingleplayerServer();
        if (server == null || !server.isHardcore() || !Tweaks.commandsInHardcore()) return;
        for (GuiEventListener child : ((MultiplayerOptionsScreen) (Object) this).children()) {
            if (child instanceof CycleButton<?> button && button.getValue() instanceof GameType) {
                button.active = false;
                button.setTooltip(WorldOptionsScreen.GAME_MODE_DISABLED_HARDCORE_TOOLTIP);
            }
        }
    }
}
