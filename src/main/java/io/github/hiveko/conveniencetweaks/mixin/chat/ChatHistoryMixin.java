package io.github.hiveko.conveniencetweaks.mixin.chat;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.ChatComponent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

/**
 * Longer chat history: the game keeps 100 chat lines (the wrapped lines that are drawn), 100 messages, and 100 sent
 * messages for the up arrow, each limit a constant 100 in the method that adds to the list. With the switch on the
 * three limits are {@link Tweaks#CHAT_HISTORY_LINES}. The lists stay in memory only and are emptied when the player
 * leaves a world or server, as without the tweak. Only the visible lines are drawn, so a longer list costs memory,
 * not drawing time. Not applied when More Chat History is installed ({@code MixinPlugin}).
 */
@Mixin(ChatComponent.class)
public abstract class ChatHistoryMixin {
    @ModifyConstant(method = {"addMessageToDisplayQueue", "addMessageToQueue", "addRecentChat"},
            constant = @Constant(intValue = 100))
    private int convenienceTweaks$chatHistoryLimit(int limit) {
        return Tweaks.longerChatHistory() ? Tweaks.CHAT_HISTORY_LINES : limit;
    }
}
