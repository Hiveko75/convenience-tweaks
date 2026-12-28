package io.github.hiveko.conveniencetweaks.mixin.chat;

import java.nio.file.Path;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.CommandHistory;
import net.minecraft.util.ArrayListDeque;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Longer command history: the game writes the commands the player sends (chat lines starting with "/") to
 * command_history.txt in the game folder, the last 50, and loads them at start, so the up arrow finds them after a
 * restart. With the switch on:
 * <ul>
 *   <li>up to {@link Tweaks#SAVED_COMMANDS} are kept ({@code addCommand} drops the oldest at a constant 50; loading
 *       reads the whole file and needs no change);</li>
 *   <li>login plugin commands with passwords ({@link Tweaks#isLoginCommand}) are not added, and those already in
 *       the file are left out when it is loaded, so the next save writes the file without them.</li>
 * </ul>
 */
@Mixin(CommandHistory.class)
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

    @ModifyExpressionValue(method = "addCommand", at = @At(value = "CONSTANT", args = "intValue=50"))
    // Called by Mixin. skipcq: JAVA-W0324
    private int convenienceTweaks$savedCommandsLimit(int limit) {
        return Tweaks.longerCommandHistory() ? Math.max(limit, Tweaks.SAVED_COMMANDS) : limit;
    }
}
