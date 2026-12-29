package io.github.hiveko.conveniencetweaks.mixin.chat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.CommandHistory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Vanilla evicts the oldest entry at 50 commands. Loading already reads the entire file. */
@Mixin(CommandHistory.class)
public abstract class CommandLimitMixin {
    @ModifyExpressionValue(method = "addCommand", at = @At(value = "CONSTANT", args = "intValue=50"))
    // Called by Mixin. skipcq: JAVA-W0324
    private int convenienceTweaks$savedCommandsLimit(int limit) {
        return Tweaks.longerCommandHistory() ? Math.max(limit, Tweaks.SAVED_COMMANDS) : limit;
    }
}
