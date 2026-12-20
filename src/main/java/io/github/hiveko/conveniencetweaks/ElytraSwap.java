package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Elytra swap: a jump in the air while wearing something other than an elytra puts on the best elytra from the
 * inventory, just before the game checks whether gliding can start, so the same jump starts the glide. A worn-out
 * elytra in the chest slot (one that would break on the next use, so the game stops the glide) is replaced the same
 * way at the next jump in the air; whether the chestplate comes back at the landing stays as it was. After a swap,
 * the first tick the player stands on the ground or is in water or lava without gliding puts the best chestplate back.
 * An elytra the player put on by hand is never taken off.
 * <p>
 * With {@code pvp_mode} on, a jump while gliding with an elytra that this swap put on brings the best
 * chestplate back at once, as the landing would: the glide ends because no elytra is worn any more (the server
 * ends it when it gets the clicks), and the player falls. Hiveko's name for it is PvP mode: the game allows the
 * mace's smash attack only with a counted fall above 1.5 blocks and not while gliding
 * ({@code MaceItem.canSmashAttack}, 26.4.1). The fall is still counted during a glide, but held at 1 block unless
 * the player drops faster than half a block per tick ({@code Entity.checkFallDistanceAccumulation}), so a dive's
 * height counts for a hit right after the glide ends. The next jump in the air is an ordinary jump in the air
 * again, so the elytra goes back on and the glide starts anew. Without a chestplate in the inventory the jump does
 * nothing, and the landing rule stays as it was. The game reaches the hook on every fresh press of the jump key in
 * the air, also while gliding: the checks before it are the key, the creative flight toggle, the ground jump and
 * the ladder (read in 26.1.2 to 26.4.1 and 1.21.11; on 1.21.1 the hook sits before the game looks at the chest
 * slot).
 * <p>
 * The swap uses the same clicks as the player's own inventory (one click with a hotbar item, three with an item in
 * the inventory), so servers see normal inventory clicks. Nothing happens while another container is open or an item
 * is held on the cursor. The best item is picked by the same scores as JJElytraSwap: an elytra by 3 x Mending + 1 +
 * Unbreaking (elytras that would break on the next use are skipped, and on a tie the one with more durability left
 * wins), a chestplate by armour + armour toughness + 2 x Protection + 0.5 x Mending + 0.08 x Unbreaking + 0.25 for a
 * custom name. Per tick this costs a few checks only while a swap is pending; the inventory is searched only at the
 * jump and at the landing.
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
        if (player.isFallFlying()) {
            if (Tweaks.pvpMode()) chestplateBackInFlight(mc, player);
            return;
        }
        if (mc.gameMode == null || player.isSpectator() || player.isInWater()
                || player.isPassenger() || player.getAbilities().flying || player.hasEffect(MobEffects.LEVITATION)
                || !canClick(player)) {
            return;
        }
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wornOut = GameCompat.isGlider(chest, false) && !GameCompat.isGlider(chest, true);
        if (GameCompat.isGlider(chest, false) && !wornOut) return; // a usable elytra is already on
        Inventory inv = player.getInventory();
        int best = -1, bestScore = -1, bestLeft = -1;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack s = inv.getItem(i);
            // only gliders worn on the chest: the game refuses any other in that slot
            if (!GameCompat.isGlider(s, true) || player.getEquipmentSlotForItem(s) != EquipmentSlot.CHEST) continue;
            int score = 3 * level(player, Enchantments.MENDING, s) + 1 + level(player, Enchantments.UNBREAKING, s);
            int left = s.isDamageableItem() ? s.getMaxDamage() - s.getDamageValue() : Integer.MAX_VALUE;
            if (score > bestScore || (score == bestScore && left > bestLeft)) {
                best = i;
                bestScore = score;
                bestLeft = left;
            }
        }
        if (best < 0) return;
        swap(mc, player, best);
        // replacing a worn-out elytra keeps the landing as it was: the chestplate comes back only after our own swap
        if (!wornOut) swappedFor = player;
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
        int best = bestChestplate(player);
        if (best >= 0) swap(mc, player, best);
        swappedFor = null;
    }

    /**
     * A jump while gliding: if this swap put the elytra on and a chestplate is in the inventory, the chestplate
     * goes back on now. Nothing is pending afterwards, so the landing changes nothing more.
     */
    private static void chestplateBackInFlight(Minecraft mc, LocalPlayer player) {
        if (swappedFor != player || mc.gameMode == null || player.isSpectator() || !canClick(player)) return;
        if (!GameCompat.isGlider(player.getItemBySlot(EquipmentSlot.CHEST), false)) {
            swappedFor = null; // the player changed the chest slot by hand
            return;
        }
        int best = bestChestplate(player);
        if (best < 0) return; // nothing to put on: the glide goes on, and the landing rule stays
        swap(mc, player, best);
        swappedFor = null;
    }

    /** The inventory slot (0-35) of the best chestplate, or -1 when there is none. */
    private static int bestChestplate(LocalPlayer player) {
        Inventory inv = player.getInventory();
        int best = -1;
        double bestScore = -1;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack s = inv.getItem(i);
            if (s.isEmpty() || GameCompat.isGlider(s, false) || player.getEquipmentSlotForItem(s) != EquipmentSlot.CHEST) {
                continue;
            }
            double score = chestplateScore(player, s);
            if (score > bestScore) {
                best = i;
                bestScore = score;
            }
        }
        return best;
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

    /** Armour + toughness + 2 x Protection + 0.5 x Mending + 0.08 x Unbreaking + 0.25 for a custom name. */
    private static double chestplateScore(LocalPlayer player, ItemStack stack) {
        double[] sum = {0};
        stack.forEachModifier(EquipmentSlot.CHEST, (attribute, modifier) -> {
            if (attribute.equals(Attributes.ARMOR) || attribute.equals(Attributes.ARMOR_TOUGHNESS)) {
                sum[0] += modifier.amount();
            }
        });
        return sum[0] + 2 * level(player, Enchantments.PROTECTION, stack)
                + 0.5 * level(player, Enchantments.MENDING, stack)
                + 0.08 * level(player, Enchantments.UNBREAKING, stack)
                + (stack.has(DataComponents.CUSTOM_NAME) ? 0.25 : 0);
    }

    /** The level of an enchantment on the item, 0 when the world does not know the enchantment. */
    private static int level(LocalPlayer player, ResourceKey<Enchantment> key, ItemStack stack) {
        return player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).get(key)
                .map(holder -> EnchantmentHelper.getItemEnchantmentLevel(holder, stack))
                .orElse(0);
    }
}
