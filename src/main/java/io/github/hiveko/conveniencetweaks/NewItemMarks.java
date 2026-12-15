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
 * New item marks ({@code new_item_marks}): an item you pick up gets a small gold star in the inventory slot it went
 * into, in inventory screens and on the hotbar, until you click that slot or select it on the hotbar. Not in creative
 * mode.
 * <p>
 * A mark belongs to the item as well as to the slot. Each tick, a mark whose slot no longer holds its item (the same
 * item with the same data, such as name and enchantments) moves to another slot that holds it and has no mark yet.
 * While the item is on the cursor (ClientSort moves stacks through it while sorting, and so does the player) the mark
 * waits for it; otherwise it goes away when the item has been nowhere in the inventory for a second. So the star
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
 * Cost: nothing while there are no marks; otherwise 36 slot checks per tick, and one small star per marked slot that is
 * on screen. Each version draws the star after the slot's count ({@code mixin.newitems}).
 */
public final class NewItemMarks {
    /** The main inventory: hotbar 0 to 8, then the three rows above it. */
    private static final int SLOTS = 36;
    /** How long a pickup waits for the changed inventory slots: two seconds. */
    private static final int WAIT_TICKS = 40;
    /** How long a mark whose item left its slot looks for it in another slot, besides while it is on the cursor. */
    private static final int MOVE_TICKS = 20;

    /** The star: 7 by 7 pixels, outline (O) and fill (Y). Drawn one pixel right of the item's top left corner. */
    private static final String[] STAR = {
            "...O...",
            "..OYO..",
            "OOOYOOO",
            "OYYYYYO",
            ".OYYYO.",
            ".OYOYO.",
            ".OO.OO."};
    private static final int OUTLINE = 0xFF7A4A08;
    private static final int FILL = 0xFFFFC72C;
    /** The star as horizontal runs: row, first column, end column (exclusive), colour. */
    private static final int[][] RUNS = runs();

    /** The marked item of each inventory slot (count 1), or null. */
    private static final ItemStack[] MARKS = new ItemStack[SLOTS];
    private static final List<Pending> PENDING = new ArrayList<>();
    /** Marks whose item left its slot and has not been found in another one yet. */
    private static final List<Pending> MOVING = new ArrayList<>();
    private static int markCount;
    /** The world or server the marks belong to. */
    private static ClientPacketListener connection;

    /**
     * A pickup waiting for the changed slots (the item, its count in each slot at pickup, ticks left), or a mark
     * looking for its item in another slot (no counts).
     */
    private static final class Pending {
        final ItemStack item;
        final int[] before;
        int ticksLeft;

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
        if (PENDING.isEmpty() && MOVING.isEmpty() && markCount == 0) return;
        LocalPlayer self = mc.player;
        if (self == null || !Tweaks.newItemMarks() || !sameWorld(mc)) {
            clear();
            return;
        }
        Inventory inventory = self.getInventory();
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
        // a mark whose slot lost its item looks for the item in another slot without a mark; while the item is on the
        // cursor (ClientSort moves stacks through it, and so does the player) it waits, otherwise for MOVE_TICKS
        for (int i = 0; i < SLOTS; i++) {
            ItemStack item = MARKS[i];
            if (item == null || countOf(inventory.getItem(i), item) > 0) continue;
            unmark(i);
            if (MOVING.size() < 64) MOVING.add(new Pending(item, null, MOVE_TICKS));
        }
        ItemStack carried = self.containerMenu == null ? ItemStack.EMPTY : self.containerMenu.getCarried();
        for (Iterator<Pending> it = MOVING.iterator(); it.hasNext(); ) {
            Pending moving = it.next();
            int to = -1;
            for (int j = 0; j < SLOTS && to < 0; j++) {
                if (MARKS[j] == null && countOf(inventory.getItem(j), moving.item) > 0) to = j;
            }
            if (to >= 0) {
                mark(to, moving.item);
                it.remove();
            } else if (countOf(carried, moving.item) == 0 && --moving.ticksLeft <= 0) {
                it.remove();
            }
        }
        int selected = GameCompat.selectedSlot(inventory);
        if (selected >= 0 && selected < 9) unmark(selected);
    }

    /** Whether a hotbar slot (0 to 8) shows a star now. */
    public static boolean isMarked(int hotbarSlot) {
        return markCount > 0 && hotbarSlot >= 0 && hotbarSlot < 9 && MARKS[hotbarSlot] != null && shown();
    }

    /** Whether a slot of a container screen shows a star now: one of the player's own 36 inventory slots. */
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

    /** How far the star is lifted now: it rises one pixel and sinks back, smoothly, every two seconds. */
    public static float lift() {
        float t = Math.abs((System.nanoTime() / 1_000_000L % 2000L) / 1000F - 1F);
        return (float) ((1 - Math.cos(Math.PI * t)) / 2);
    }

    /**
     * Draws the star for an item drawn at (0, 0): the caller moves the drawing to the item's top left corner, raised by
     * {@link #lift()}.
     */
    public static void drawStar(Fill fill) {
        for (int[] run : RUNS) fill.fill(1 + run[1], run[0], 1 + run[2], run[0] + 1, run[3]);
    }

    /** Whether the marks still belong to this world or server; when not, they are dropped and start anew here. */
    private static boolean sameWorld(Minecraft mc) {
        ClientPacketListener now = mc.getConnection();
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
    }

    private static int[][] runs() {
        List<int[]> runs = new ArrayList<>();
        for (int row = 0; row < STAR.length; row++) {
            String line = STAR[row];
            int start = 0;
            while (start < line.length()) {
                char c = line.charAt(start);
                int end = start + 1;
                while (end < line.length() && line.charAt(end) == c) end++;
                if (c != '.') runs.add(new int[] {row, start, end, c == 'O' ? OUTLINE : FILL});
                start = end;
            }
        }
        return runs.toArray(new int[0][]);
    }
}
