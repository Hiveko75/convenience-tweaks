package io.github.hiveko.conveniencetweaks.mixin.chat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Longer chat history: the game keeps 100 chat lines (the wrapped lines that are drawn), 100 messages, and 100 sent
 * messages for the up arrow, each limit a constant 100 in the method that adds to the list. With the switch on the
 * three limits are {@link Tweaks#CHAT_HISTORY_LINES}. The lists stay in memory only and are emptied when the player
 * leaves a world or server, as without the tweak. Only the visible lines are drawn, so a longer list costs memory,
 * not drawing time. A ModifyExpressionValue, so it chains with other mods that change the same limits (More
 * Chat History and Longer Chat History). Chat Patches sets its own absolute limit and takes over instead.
 */
@Mixin(ChatComponent.class)
public abstract class ChatHistoryMixin {
    @ModifyExpressionValue(method = {"addMessageToDisplayQueue", "addMessageToQueue", "addRecentChat"},
            at = @At(value = "CONSTANT", args = "intValue=100"))
    // Called by Mixin. skipcq: JAVA-W0324
    private int convenienceTweaks$chatHistoryLimit(int limit) {
        return Tweaks.longerChatHistory() ? Math.max(limit, Tweaks.CHAT_HISTORY_LINES) : limit;
    }
}
