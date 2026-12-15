package io.github.hiveko.conveniencetweaks;

import java.util.function.Consumer;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.contents.TranslatableContents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Silent screenshots ({@code silent_screenshots}): the game tells the player about a saved screenshot with a chat
 * message ("Saved screenshot as ...", key {@code screenshot.success}). With the switch on that message is not shown;
 * the menu button click plays instead, and the message goes to the game log. Every other message, the failure one
 * included, reaches the chat as before. The game sends these messages through the {@code Consumer} that the F2 key
 * passes to {@code Screenshot.grab}; {@code mixin.screenshot.SilentScreenshotsMixin} wraps it. The message comes
 * from the thread that saves the file, so the sound is played on the game's thread.
 */
public final class SilentScreenshots {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");
    private static final String SUCCESS_KEY = "screenshot.success";

    private SilentScreenshots() {}

    /** The game's message receiver with the success message taken out. */
    public static Consumer<Component> wrap(Consumer<Component> messages) {
        return message -> {
            if (isSuccess(message)) {
                LOGGER.info("[Screenshot] {}", message.getString());
                GameCompat.playClick(Minecraft.getInstance());
            } else {
                messages.accept(message);
            }
        };
    }

    private static boolean isSuccess(Component message) {
        return message != null && message.getContents() instanceof TranslatableContents contents
                && SUCCESS_KEY.equals(contents.getKey());
    }
}
