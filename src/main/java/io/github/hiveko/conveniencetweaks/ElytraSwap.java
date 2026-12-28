package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ServerboundPlayerCommandPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;

/**
 * Elytra swap: a jump in the air while wearing something other than an elytra puts on the best elytra from the
 * inventory, just before the game checks whether gliding can start, so the same jump starts the glide. After a swap,
 * the first tick the player stands on the ground or is in water or lava without gliding puts the best chestplate back.
 * An elytra the player put on by hand is never taken off for a chestplate.
 * <p>
 * An elytra that fails in flight is replaced with the best other one from the inventory, also when the player put it
 * on by hand, and the glide goes on ({@link #replaceInFlight}). The server takes a point off a worn elytra every 20
 * ticks and ends the glide on the tick after only one point is left ({@code LivingEntity.updateFallFlying}, read in
 * 1.21.1, 1.21.11 and 26.1.2 to 26.4). So the change is made at two points left, before anything stops. When it comes too late (a slow
 * connection, or an item on the cursor), the elytra is replaced as soon as it can be, while the player is still in
 * the air, and the glide is started again the way a jump does it. A worn-out elytra that never started a glide is
 * replaced at the jump in the air. Whether the chestplate comes back at the landing stays as it was in all three
 * cases.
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
 * Unbreaking (elytras that would break on the next use are skipped, one with fewer than five points left is only
 * taken when there is no other, four before three, and on a tie the one with more durability left wins), a chestplate by armour + armour
 * toughness + 2 x Protection + 0.5 x Mending + 0.08 x Unbreaking + 0.25 for a custom name. Per tick this costs a few checks, more only while gliding or while a swap is pending; the inventory is
 * searched at the jump, at the landing, and at most four times a second while the worn elytra is about to fail.
 */
public final class ElytraSwap {
    /** The chest armour slot in the player's inventory menu (armour slots: head, chest, legs, feet). */
    private static final int CHEST_SLOT = InventoryMenu.ARMOR_SLOT_START + 1;
    /** Hotbar (0-8) and main inventory (9-35). */
    private static final int INVENTORY_SLOTS = 36;

    /** Points left at which a gliding elytra is replaced: the next use would leave one, which ends the glide. */
    private static final int LAST_USE = 2;
    /**
     * Points left with which an elytra is taken before any with fewer, whatever the enchantments. It has to outlast the
     * wait after a change ({@link #AFTER_CHANGE}) while it loses up to a point every 20 ticks: with three it can be
     * worn out during the wait, and the glide ends with a better one in the inventory; with four it lasts just to the
     * end of the wait; with five it is not at its last use before that.
     */
    private static final int ENOUGH = 5;
    /**
     * Ticks until the next try in flight: after a change (a server may refuse it; shorter than a slow connection's round
     * trip, an old answer would look like a refusal and swap the worn one back in), and when there was no other elytra.
     */
    private static final int AFTER_CHANGE = 40, NONE_FOUND = 5;
    /** Ticks after a replacement in which a glide the server ended is started again, and how often at most. */
    private static final int RESUME_TICKS = 60, RESUMES = 2;

    private static LocalPlayer swappedFor = null;
    private static boolean automaticClick = false;
    /** The player while gliding and, after a glide ended, until the next landing. */
    private static LocalPlayer glidedFor = null;
    private static int nextTry, resumeUntil, resumesLeft;

    /** With another elytra swap mod the jump hook is left out ({@code MixinPlugin}); the tick then has to rest too. */
    private static final class OtherMod {
        static final boolean INSTALLED = Overlaps.installed(Overlaps.ELYTRA) != null;
    }

    private ElytraSwap() {}

    /** Called from the jump in the air, right before the game tries to start gliding. */
    public static void onJumpInAir(LocalPlayer player) {
        if (!Tweaks.elytraSwap()) return;
        Minecraft mc = Minecraft.getInstance();
        if (player.isFallFlying()) {
            if (Tweaks.pvpMode()) chestplateBackInFlight(mc, player);
            return;
        }
        // The game can check for a glider on the initial ground jump, before applying the jump motion.
        if (player.onGround() || jumpSwapBlocked(mc, player)) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        boolean wornOut = GameCompat.isGlider(chest, false) && !GameCompat.isGlider(chest, true);
        if (GameCompat.isGlider(chest, false) && !wornOut) return; // a usable elytra is already on
        int best = bestElytra(player, true);
        if (best < 0) return;
        swap(mc, player, best);
        // replacing a worn-out elytra keeps the landing as it was: the chestplate comes back only after our own swap
        if (!wornOut) swappedFor = player;
    }

    private static boolean jumpSwapBlocked(Minecraft mc, LocalPlayer player) {
        return mc.gameMode == null || player.isSpectator() || player.isInWater()
                || player.isPassenger() || player.getAbilities().flying || player.hasEffect(MobEffects.LEVITATION)
                || !canClick(player);
    }

    /**
     * Called at the end of every client tick: replaces an elytra that fails in flight, and puts the chestplate back
     * after a swap once the player has landed.
     */
    public static void tick(Minecraft mc) {
        replaceInFlight(mc);
        // The client tick checks for a pending swap. skipcq: JAVA-E1053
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

    /** See the class comment: keeps a glide going when the worn elytra is at its last use or worn out. */
    private static void replaceInFlight(Minecraft mc) {
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !Tweaks.elytraSwap() || OtherMod.INSTALLED) {
            glidedFor = null;
            return;
        }
        boolean gliding = player.isFallFlying();
        if (!trackFlight(player, gliding)) return;
        ItemStack chest = player.getItemBySlot(EquipmentSlot.CHEST);
        if (!GameCompat.isGlider(chest, false)) return;
        replaceWornGlider(mc, player, chest);
        if (!gliding) tryResumeGlide(player);
    }

    /** Keep tracking a recently interrupted glide while the same player is still in the air. */
    private static boolean trackFlight(LocalPlayer player, boolean gliding) {
        if (gliding) {
            // Only the client tick tracks the gliding player. skipcq: JAVA-E1053
            if (glidedFor != player) {
                glidedFor = player;
                nextTry = resumesLeft = 0;
            }
        } else if (glidedFor == null) {
            return false;
        } else if (glidedFor != player || flightEnded(player)) {
            glidedFor = null; // landed, or the flight ended some other way
            return false;
        }
        return true;
    }

    private static boolean flightEnded(LocalPlayer player) {
        return !player.isAlive() || player.isSpectator() || player.onGround()
                || player.isInLiquid() || player.isPassenger() || player.getAbilities().flying;
    }

    private static void replaceWornGlider(Minecraft mc, LocalPlayer player, ItemStack chest) {
        if (pointsLeft(chest) <= LAST_USE && player.tickCount >= nextTry && canClick(player)
                && player.inventoryMenu.getSlot(CHEST_SLOT).mayPickup(player)) { // not with Curse of Binding
            // one that is at its last use itself only helps when the worn one is already finished
            int best = bestElytra(player, !GameCompat.isGlider(chest, true));
            nextTry = player.tickCount + (best >= 0 ? AFTER_CHANGE : NONE_FOUND);
            if (best >= 0) {
                swap(mc, player, best);
                resumeUntil = player.tickCount + RESUME_TICKS;
                resumesLeft = RESUMES;
            }
        }
    }

    /** Read the chest slot again because the replacement may have just changed it. */
    private static void tryResumeGlide(LocalPlayer player) {
        if (resumesLeft > 0 && player.tickCount <= resumeUntil
                && GameCompat.isGlider(player.getItemBySlot(EquipmentSlot.CHEST), true) && player.tryToStartFallFlying()) {
            resumesLeft--;
            // as LocalPlayer does it after a jump in the air
            player.connection.send(new ServerboundPlayerCommandPacket(player, ServerboundPlayerCommandPacket.Action.START_FALL_FLYING));
        }
    }

    /**
     * The inventory slot (0-35) of the best elytra, or -1: one with {@link #ENOUGH} points if there is one, then one
     * with a point less and so on down to the last use, and with {@code lastUseToo} any that is usable.
     */
    private static int bestElytra(LocalPlayer player, boolean lastUseToo) {
        int best = -1;
        for (int left = ENOUGH; best < 0 && left > LAST_USE; left--) best = bestElytra(player, left);
        return best < 0 && lastUseToo ? bestElytra(player, 0) : best;
    }

    /**
     * The inventory slot (0-35) of the best usable elytra with at least {@code minLeft} points left, or -1. Only
     * gliders worn on the chest: the game refuses any other in that slot.
     */
    private static int bestElytra(LocalPlayer player, int minLeft) {
        Inventory inv = player.getInventory();
        int best = -1, bestScore = -1, bestLeft = -1;
        for (int i = 0; i < INVENTORY_SLOTS; i++) {
            ItemStack s = inv.getItem(i);
            if (!GameCompat.isGlider(s, true) || player.getEquipmentSlotForItem(s) != EquipmentSlot.CHEST) continue;
            int left = pointsLeft(s);
            if (left < minLeft) continue;
            int score = 3 * level(player, Enchantments.MENDING, s) + 1 + level(player, Enchantments.UNBREAKING, s);
            if (score > bestScore || (score == bestScore && left > bestLeft)) {
                best = i;
                bestScore = score;
                bestLeft = left;
            }
        }
        return best;
    }

    /** Durability left; an item that does not wear out never runs low. */
    private static int pointsLeft(ItemStack stack) {
        return stack.isDamageableItem() ? stack.getMaxDamage() - stack.getDamageValue() : Integer.MAX_VALUE;
    }

    /**
     * A jump while gliding: if this swap put the elytra on and a chestplate is in the inventory, the chestplate
     * goes back on now. Nothing is pending afterwards, so the landing changes nothing more.
     */
    private static void chestplateBackInFlight(Minecraft mc, LocalPlayer player) {
        // The jump handler and swap tick share the client thread. skipcq: JAVA-E1053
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

    /** Compare only across a local input. A server update for wear or Mending may replace the stack too. */
    public static void afterInput(Player player, ItemStack previousChest) {
        // Local inventory clicks, item use and restoration run on the client thread. skipcq: JAVA-E1053
        if (player instanceof LocalPlayer && player == swappedFor && !automaticClick
                && player.getItemBySlot(EquipmentSlot.CHEST) != previousChest) {
            swappedFor = null;
        }
    }

    /** Swaps the chest slot with inventory slot {@code index} (0-35). */
    private static void swap(Minecraft mc, LocalPlayer player, int index) {
        automaticClick = true;
        try {
            clickSwap(mc, player, index);
        } finally {
            automaticClick = false;
        }
    }

    private static void clickSwap(Minecraft mc, LocalPlayer player, int index) {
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
