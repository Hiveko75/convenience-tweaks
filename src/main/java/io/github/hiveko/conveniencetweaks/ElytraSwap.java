package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;

/**
 * Elytra swap: a jump in the air while wearing something other than an elytra puts on the best elytra from the
 * inventory, just before the game checks whether gliding can start, so the same jump starts the glide. After a swap,
 * the first tick the player stands on the ground or is in water or lava without gliding puts the best chestplate back.
 * An elytra the player put on by hand is never taken off.
 * <p>
 * The swap uses the same clicks as the player's own inventory (one click with a hotbar item, three with an item in
 * the inventory), so servers see normal inventory clicks. Nothing happens while another container is open or an item
 * is held on the cursor. "Best" elytra: the one with the most durability left that will not break on the next use;
 * best chestplate: the most armour plus armour toughness. Per tick this costs a few checks only while a swap is
 * pending; the inventory is searched only at the jump and at the landing.
 */
public final class ElytraSwap {
    /** The chest armour slot in the player's inventory menu (armour slots: head, chest, legs, feet). */
    private static final int CHEST_SLOT = InventoryMenu.ARMOR_SLOT_START + 1;
    /** Hotbar (0-8) and main inventory (9-35). */
    private static final int INVENTORY_SLOTS = 36;

    private static LocalPlayer swappedFor;

    private ElytraSwap() {}

    /** Called from the jump in the air, right before the game tries to start gliding. */
    public static void onJumpInAir(LocalPlayer player) {
        if (!Tweaks.elytraSwap()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.gameMode == null || player.isSpectator() || player.isFallFlying() || player.isInWater()
                || player.isPassenger() || player.getAbilities().flying || player.hasEffect(MobEffects.LEVITATION)
                || !canClick(player)) {
            return;
        }
        if (GameCompat.isGlider(player.getItemBySlot(EquipmentSlot.CHEST), false)) return;
        Inventory inv = player.getInventory();
        int best = -1, bestLeft = -1;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack s = inv.getItem(i);
            if (!GameCompat.isGlider(s, true)) continue;
            int left = s.isDamageableItem() ? s.getMaxDamage() - s.getDamageValue() : Integer.MAX_VALUE;
            if (left > bestLeft) {
                best = i;
                bestLeft = left;
            }
        }
        if (best < 0) return;
        swap(mc, player, best);
        swappedFor = player;
    }

    /** Called at the end of every client tick: puts the chestplate back after a swap once the player has landed. */
    public static void tick(Minecraft mc) {
        if (swappedFor == null) return;
        LocalPlayer player = mc.player;
        if (player != swappedFor || !Tweaks.elytraSwap() || mc.gameMode == null) {
            swappedFor = null; // a new world, a respawn, or the swap was switched off
            return;
        }
        if (player.isFallFlying() || !(player.onGround() || player.isInLiquid())) return;
        if (!GameCompat.isGlider(player.getItemBySlot(EquipmentSlot.CHEST), false)) {
            swappedFor = null; // the player changed the chest slot by hand
            return;
        }
        if (!canClick(player)) return; // try again when the inventory is free
        Inventory inv = player.getInventory();
        int best = -1;
        double bestArmour = -1;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || GameCompat.isGlider(s, false) || player.getEquipmentSlotForItem(s) != EquipmentSlot.CHEST) {
                continue;
            }
            double armour = armour(s);
            if (armour > bestArmour) {
                best = i;
                bestArmour = armour;
            }
        }
        if (best >= 0) swap(mc, player, best);
        swappedFor = null;
    }

    private static boolean canClick(LocalPlayer player) {
        return player.containerMenu == player.inventoryMenu && player.inventoryMenu.getCarried().isEmpty();
    }

    /** Swaps the chest slot with inventory slot {@code index} (0-35). */
    private static void swap(Minecraft mc, LocalPlayer player, int index) {
        int id = player.inventoryMenu.containerId;
        if (index < 9) {
            GameCompat.click(mc, player, id, CHEST_SLOT, index, true); // like pressing the hotbar number over the slot
        } else {
            GameCompat.click(mc, player, id, index, 0, false);
            GameCompat.click(mc, player, id, CHEST_SLOT, 0, false);
            GameCompat.click(mc, player, id, index, 0, false);
        }
    }

    private static double armour(ItemStack stack) {
        double[] sum = {0};
        stack.forEachModifier(EquipmentSlot.CHEST, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ARMOR) || attribute.equals(Attributes.ARMOR_TOUGHNESS)) {
                sum[0] += modifier.amount();
            }
        });
        return sum[0];
    }
}
