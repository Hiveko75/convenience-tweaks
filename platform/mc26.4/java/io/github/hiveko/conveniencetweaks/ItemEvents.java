package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Version-specific calls for pickup packets, bundle contents and click sounds. */
final class ItemEvents {
    private ItemEvents() {}

    static void playClick(Minecraft mc) {
        mc.execute(() -> mc.getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK)));
    }

    static int takenItem(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.itemId();
    }

    static int takenBy(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.playerId();
    }

    static Iterable<ItemStack> bundleItems(ItemStack stack) {
        net.minecraft.world.item.component.BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        return contents == null ? java.util.List.of() : contents.itemCopies()::iterator;
    }
}
