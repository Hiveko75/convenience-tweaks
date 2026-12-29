package io.github.hiveko.conveniencetweaks.mixin.chat;

import java.nio.file.Path;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.CommandHistory;
import net.minecraft.util.ArrayListDeque;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Keep login commands out of vanilla history even when another mod replaces the limit calculation. */
// Run above the default-priority addCommand overwrites so the filter can inject into their replacement.
@Mixin(value = CommandHistory.class, priority = 1100)
public abstract class CommandHistoryMixin {
    @Shadow
    @Final
    private ArrayListDeque<String> lastCommands;

    @Inject(method = "<init>", at = @At("RETURN"))
    private void convenienceTweaks$dropLoginCommands(Path gameDirectory, CallbackInfo ci) {
        if (Tweaks.longerCommandHistory()) {
            lastCommands.removeIf(Tweaks::isLoginCommand);
        }
    }

    @Inject(method = "addCommand", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$skipLoginCommand(String command, CallbackInfo ci) {
        if (Tweaks.longerCommandHistory() && Tweaks.isLoginCommand(command)) {
            ci.cancel();
        }
    }
}
