package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;

/** Version-specific calls for pickup packets and click sounds. */
final class ItemEvents {
    private ItemEvents() {}

    static void playClick(Minecraft mc) {
        mc.execute(() -> mc.getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)));
    }

    static int takenItem(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.getItemId();
    }

    static int takenBy(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.getPlayerId();
    }
}
