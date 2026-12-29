package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/** Version-specific calls for inventory actions and player messages. */
final class InventoryCompat {
    private InventoryCompat() {}

    static void click(Minecraft mc, Player player, int containerId, int slot, int button, boolean swap) {
        mc.gameMode.handleContainerInput(containerId, slot, button, swap ? ContainerInput.SWAP : ContainerInput.PICKUP, player);
    }

    static void message(Player player, Component text) {
        player.sendOverlayMessage(text);
    }

    static net.minecraft.core.Holder<net.minecraft.world.item.Item> itemHolder(
            net.minecraft.world.item.ItemStack stack) {
        return stack.typeHolder();
    }
}
