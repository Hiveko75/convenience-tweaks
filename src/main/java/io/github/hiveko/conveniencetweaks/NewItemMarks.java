package io.github.hiveko.conveniencetweaks;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

/**
 * New item marks ({@code new_item_marks}): an item you pick up gets a pulsing gold frame around the inventory slot it went
 * into, in inventory screens and on the hotbar, until you click that slot or select it on the hotbar. Not in creative
 * mode.
 * <p>
 * A mark belongs to the item as well as to the slot. Each tick, a mark whose slot no longer holds its item (the same
 * item with the same data, such as name and enchantments) moves to a slot without a mark that has gained that item
 * since the tick before: one that was empty, held something else, or held fewer of it. A slot that gained exactly as
 * many as the marked slot lost is taken first. A stack of the same item that was already lying there unchanged never
 * takes the mark (before 19 Dec it did, for example when the new stack was thrown away).
 * While the item is on the cursor (ClientSort moves stacks through it while sorting, and so does the player) the mark
 * waits for it; otherwise it goes away when no slot has gained the item for a second. So the frame
 * follows the item when ClientSort or the player moves or sorts the inventory. Highlighter marks only a slot number, so
 * after sorting it marks whatever item lands there.
 * <p>
 * Which slot: the server tells the client that the player picked up an item ({@code handleTakeItemEntity}) before it
 * sends the changed inventory slots. At that moment the count of that item in each of the 36 inventory slots is noted;
 * at the next ticks (for up to two seconds) every slot where that count has grown gets the mark. This works on servers
 * without the mod, as the client gets both messages from any server. Highlighter guesses the slot at pickup instead.
 * <p>
 * The marks are kept while you stay in the same world or on the same server (also through portals, as long as the
 * items are still there) and are dropped when you leave it.
 * <p>
 * Cost: nothing while there are no marks; otherwise 36 slot checks per tick, and one small frame per marked slot that is
 * on screen. Each version draws the frame after the slot's count ({@code mixin.newitems}).
 */
public final class NewItemMarks {
    /** The main inventory: hotbar 0 to 8, then the three rows above it. */
    private static final int SLOTS = 36;
    /** How long a pickup waits for the changed inventory slots: two seconds. */
    private static final int WAIT_TICKS = 40;
    /** How long a mark whose item left its slot looks for it in another slot, besides while it is on the cursor. */
    private static final int MOVE_TICKS = 20;

    /** The frame's colour without its alpha: a light gold. */
    private static final int FRAME = 0xFFE36B;

    /** The marked item of each inventory slot (count 1), or null. */
    private static final ItemStack[] MARKS = new ItemStack[SLOTS];
    private static final List<Pending> PENDING = new ArrayList<>();
    /** Marks whose item left its slot and has not been found in another one yet. */
    private static final List<Pending> MOVING = new ArrayList<>();
    private static int markCount = 0;
    /**
     * The inventory as it was at the end of the last tick with marks or pickups: each slot's item (count 1) and count.
     * A mark that leaves its slot only moves to a slot that has gained that item since then, so a stack that was
     * already lying there never takes the mark. An item is copied only when a slot's item changes.
     */
    private static final ItemStack[] PREV = new ItemStack[SLOTS];
    private static final int[] PREV_COUNT = new int[SLOTS];
    /** The world or server the marks belong to. */
    private static ClientPacketListener connection = null;

    /**
     * A pickup waiting for the changed slots (the item, its count in each slot at pickup, ticks left), or a mark
     * looking for its item in another slot (the item's count in each slot just before it left, and how many left).
     */
    private static final class Pending {
        final ItemStack item;
        final int[] before;
        int ticksLeft;
        /** For a moving mark: the count its slot had; a slot that gained exactly this many is taken first. */
        int lost;

        Pending(ItemStack item, int[] before, int ticks) {
            this.item = item;
            this.before = before;
            this.ticksLeft = ticks;
        }
    }

    /** Draws with the GUI's own fill (each version's graphics object). */
    public interface Fill {
        void fill(int x1, int y1, int x2, int y2, int argb);
    }

    private NewItemMarks() {}

    /** The server says something was picked up. Only the player's own item pickups count, not in creative mode. */
    public static void pickedUp(ClientboundTakeItemEntityPacket packet) {
        Minecraft mc = Minecraft.getInstance();
        // the game runs this on the network thread first and then again on its own thread; only the second counts
        if (!mc.isSameThread() || !Tweaks.newItemMarks()) return;
        LocalPlayer self = mc.player;
        if (self == null || mc.level == null || self.isCreative() || GameCompat.takenBy(packet) != self.getId()) return;
        sameWorld(mc);
        Entity entity = mc.level.getEntity(GameCompat.takenItem(packet));
        if (!(entity instanceof ItemEntity itemEntity) || itemEntity.getItem().isEmpty()) return;
        ItemStack item = itemEntity.getItem().copyWithCount(1);
        Inventory inventory = self.getInventory();
        int[] before = new int[SLOTS];
        for (int i = 0; i < SLOTS; i++) before[i] = countOf(inventory.getItem(i), item);
        if (PENDING.size() < 64) PENDING.add(new Pending(item, before, WAIT_TICKS));
    }

    /** Every client tick: marks the slots that took a picked up item, moves marks after their items, clears marks. */
    public static void tick(Minecraft mc) {
        // let go of a world or server that was left, also while there is nothing to mark (it would stay in memory)
        // Client tick cleanup on disconnect. skipcq: JAVA-E1053
        if (connection != null && mc.getConnection() != connection) {
            clear();
            connection = mc.getConnection();
        }
        if (PENDING.isEmpty() && MOVING.isEmpty() && markCount == 0) return;
        LocalPlayer self = mc.player;
        if (self == null || !Tweaks.newItemMarks() || !sameWorld(mc)) {
            clear();
            return;
        }
        updateMarks(self);
    }

    private static void updateMarks(LocalPlayer self) {
        Inventory inventory = self.getInventory();
        // A pickup can reuse a marked stack's old slot in the same tick that the stack moves.
        queueMovedMarks(inventory);
        markPickups(inventory);
        ItemStack carried = self.containerMenu == null ? ItemStack.EMPTY : self.containerMenu.getCarried();
        restoreMovedMarks(inventory, carried);
        int selected = GameCompat.selectedSlot(inventory);
        if (selected >= 0 && selected < 9) unmark(selected);
        remember(inventory);
    }

    private static void markPickups(Inventory inventory) {
        for (Iterator<Pending> it = PENDING.iterator(); it.hasNext(); ) {
            Pending pickup = it.next();
            boolean found = false;
            for (int i = 0; i < SLOTS; i++) {
                if (countOf(inventory.getItem(i), pickup.item) > pickup.before[i]) {
                    mark(i, pickup.item);
                    found = true;
                }
            }
            if (found || --pickup.ticksLeft <= 0) it.remove();
        }
    }

    /** Remember the previous counts when a marked item leaves its slot. */
    private static void queueMovedMarks(Inventory inventory) {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack item = MARKS[i];
            if (item == null || countOf(inventory.getItem(i), item) > 0) continue;
            unmark(i);
            if (MOVING.size() >= 64) continue;
            int[] before = new int[SLOTS];
            for (int j = 0; j < SLOTS; j++) before[j] = previousCountOf(j, item);
            Pending moving = new Pending(item, before, MOVE_TICKS);
            moving.lost = before[i];
            before[i] = 0; // its own slot is empty of it now: putting the item back there counts as gaining it
            MOVING.add(moving);
        }
    }

    /** Pause the timeout while the player or ClientSort holds the stack on the cursor. */
    private static void restoreMovedMarks(Inventory inventory, ItemStack carried) {
        for (Iterator<Pending> it = MOVING.iterator(); it.hasNext(); ) {
            Pending moving = it.next();
            int to = destinationSlot(inventory, moving);
            if (to >= 0) {
                mark(to, moving.item);
                it.remove();
            } else if (countOf(carried, moving.item) == 0 && --moving.ticksLeft <= 0) {
                it.remove();
            }
        }
    }

    /** Prefer the first exact gain, then the first positive gain in an unmarked slot. */
    private static int destinationSlot(Inventory inventory, Pending moving) {
        int to = -1;
        for (int j = 0; j < SLOTS; j++) {
            // The client tick moves marks between existing slots. skipcq: JAVA-E1053
            if (MARKS[j] != null) continue;
            int gained = countOf(inventory.getItem(j), moving.item) - moving.before[j];
            if (gained <= 0) continue;
            if (gained == moving.lost) return j;
            if (to < 0) to = j;
        }
        return to;
    }

    /** Notes the inventory for the next tick (36 slot checks, only while there are marks or pickups). */
    private static void remember(Inventory inventory) {
        for (int i = 0; i < SLOTS; i++) {
            ItemStack now = inventory.getItem(i);
            if (now.isEmpty()) {
                PREV_COUNT[i] = 0;
                continue;
            }
            if (PREV[i] == null || !ItemStack.isSameItemSameComponents(PREV[i], now)) PREV[i] = now.copyWithCount(1);
            PREV_COUNT[i] = now.getCount();
        }
    }

    /** How many of this item the slot held at the end of the last tick. */
    private static int previousCountOf(int slot, ItemStack item) {
        return PREV_COUNT[slot] > 0 && PREV[slot] != null && ItemStack.isSameItemSameComponents(PREV[slot], item)
                ? PREV_COUNT[slot] : 0;
    }

    /** Whether a hotbar slot (0 to 8) shows a frame now. */
    public static boolean isMarked(int hotbarSlot) {
        return markCount > 0 && hotbarSlot >= 0 && hotbarSlot < 9 && MARKS[hotbarSlot] != null && shown();
    }

    /** Whether a slot of a container screen shows a frame now: one of the player's own 36 inventory slots. */
    public static boolean isMarked(Slot slot) {
        if (markCount == 0 || slot == null) return false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || slot.container != mc.player.getInventory()) return false;
        int i = slot.getContainerSlot();
        return i >= 0 && i < SLOTS && MARKS[i] != null && shown();
    }

    /** The player clicked a slot of a container screen (left or right button): its mark goes away. */
    public static void clicked(Slot slot) {
        Minecraft mc = Minecraft.getInstance();
        if (markCount == 0 || slot == null || mc.player == null || slot.container != mc.player.getInventory()) return;
        int i = slot.getContainerSlot();
        if (i >= 0 && i < SLOTS) unmark(i);
    }

    /** The marked item of a hotbar slot (0 to 8), or null (the frame's colour on the hotbar). */
    public static ItemStack markedItem(int hotbarSlot) {
        return hotbarSlot >= 0 && hotbarSlot < 9 ? MARKS[hotbarSlot] : null;
    }

    /**
     * Draws the mark for an item drawn at (0, 0): a one-pixel frame just around the item's 16 by 16 square, pulsing
     * between alpha 0.2 and 0.6 and back every two seconds. The frame takes the item's highlight colour
     * ({@link ItemHighlights}), gold when it has none. The caller moves the drawing to the item's top left corner.
     */
    public static void drawMark(Fill fill, ItemStack item) {
        float t = Math.abs((System.nanoTime() / 1_000_000L % 2000L) / 1000F - 1F);
        float pulse = (float) ((1 - Math.cos(Math.PI * t)) / 2);
        int highlight = ItemHighlights.colourOf(item);
        int colour = Math.round(255 * (0.2F + 0.4F * pulse)) << 24 | (highlight >= 0 ? highlight : FRAME);
        fill.fill(-1, -1, 17, 0, colour);
        fill.fill(-1, 16, 17, 17, colour);
        fill.fill(-1, 0, 0, 16, colour);
        fill.fill(16, 0, 17, 16, colour);
    }

    /** Whether the marks still belong to this world or server; when not, they are dropped and start anew here. */
    private static boolean sameWorld(Minecraft mc) {
        ClientPacketListener now = mc.getConnection();
        // Both pickup and tick handle marks on the client thread. skipcq: JAVA-E1053
        if (now == connection) return true;
        clear();
        connection = now;
        return false;
    }

    private static boolean shown() {
        LocalPlayer self = Minecraft.getInstance().player;
        return self != null && !self.isCreative();
    }

    private static int countOf(ItemStack stack, ItemStack item) {
        return !stack.isEmpty() && ItemStack.isSameItemSameComponents(stack, item) ? stack.getCount() : 0;
    }

    private static void mark(int slot, ItemStack item) {
        if (MARKS[slot] == null) markCount++;
        MARKS[slot] = item;
    }

    private static void unmark(int slot) {
        if (MARKS[slot] == null) return;
        MARKS[slot] = null;
        markCount--;
    }

    private static void clear() {
        java.util.Arrays.fill(MARKS, null);
        markCount = 0;
        PENDING.clear();
        MOVING.clear();
        java.util.Arrays.fill(PREV, null);
        java.util.Arrays.fill(PREV_COUNT, 0);
    }
}
