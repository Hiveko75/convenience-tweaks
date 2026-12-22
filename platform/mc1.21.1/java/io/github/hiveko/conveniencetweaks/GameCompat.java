package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

/** What differs between Minecraft versions for the elytra swap, the keys and the name tags (this one: 1.21.1). */
public final class GameCompat {
    public static final boolean HAPPY_GHAST = false;
    private GameCompat() {}

    /** The mod's own section in the Controls menu. */
    private static final String CATEGORY = "key.categories.convenience-tweaks";
    /** Whether this game version has the locator bar (1.21.6 and later); locator on XP bar needs it. */
    public static final boolean LOCATOR_BAR = false;
    /** Whether the statistics screen has tabs (1.21.11 and later); search in statistics needs them. */
    public static final boolean STATS_TABS = false;

    /**
     * A key in the Controls menu's "Convenience Tweaks" section; {@code code} is a GLFW key code, -1 for none. 1.21.1
     * sorts the sections by a fixed table, so the section is added to the end of it once.
     */
    public static KeyMapping key(String name, int code) {
        java.util.Map<String, Integer> order = io.github.hiveko.conveniencetweaks.mixin.keys.KeyMappingAccessor.convenienceTweaks$sortOrder();
        if (!order.containsKey(CATEGORY)) {
            order.put(CATEGORY, order.values().stream().mapToInt(Integer::intValue).max().orElse(0) + 1);
        }
        return new KeyMapping(name, code, CATEGORY);
    }

    /** Whether the item lets you glide in the chest slot; with {@code usable}, only if it will not break on use. */
    public static boolean isGlider(ItemStack stack, boolean usable) {
        return stack.is(Items.ELYTRA) && (!usable || ElytraItem.isFlyEnabled(stack));
    }

    /** One click in a container, like the player's own: a pickup click, or a swap with hotbar slot {@code button}. */
    public static void click(Minecraft mc, Player player, int containerId, int slot, int button, boolean swap) {
        mc.gameMode.handleInventoryMouseClick(containerId, slot, button, swap ? ClickType.SWAP : ClickType.PICKUP, player);
    }

    /** A short message above the hotbar. */
    public static void message(Player player, Component text) {
        player.displayClientMessage(text, true);
    }

    /** Whether the HUD is hidden (F1). */
    public static boolean hudHidden(Minecraft mc) {
        return mc.options.hideGui;
    }

    /**
     * Whether the player may click the block from where they stand, with the same one block margin the server allows
     * (double doors: the partner door is clicked only when the server will accept it).
     */
    public static boolean canReach(Player player, net.minecraft.core.BlockPos pos) {
        return player.canInteractWithBlock(pos, 1.0);
    }

    /** The menu button click (pitch 1, volume 0.25), played on the game's thread (silent screenshots). */
    public static void playClick(Minecraft mc) {
        mc.execute(() -> mc.getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)));
    }

    /** The options as the game loaded them from options.txt, key to text (keep unused options). */
    public static java.util.Map<String, String> optionLines(net.minecraft.nbt.CompoundTag tag) {
        java.util.Map<String, String> lines = new java.util.LinkedHashMap<>();
        for (String key : tag.getAllKeys()) lines.put(key, tag.getString(key));
        return lines;
    }

    /** The picked up entity's id in the game's "item picked up" message (new item marks). */
    public static int takenItem(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.getItemId();
    }

    /** The id of the entity that picked it up (new item marks). */
    public static int takenBy(net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket packet) {
        return packet.getPlayerId();
    }

    /** The selected hotbar slot, 0 to 8 (new item marks). */
    public static int selectedSlot(net.minecraft.world.entity.player.Inventory inventory) {
        return inventory.selected;
    }

    /** The item's registry entry, for its id and tags (item highlights). */
    public static net.minecraft.core.Holder<net.minecraft.world.item.Item> itemHolder(
            net.minecraft.world.item.ItemStack stack) {
        return stack.getItemHolder();
    }

    /** The data version a world was last saved with (backup before upgrade). */
    public static int levelDataVersion(net.minecraft.world.level.storage.LevelSummary summary) {
        return summary.levelVersion().minecraftVersion().getVersion();
    }

    /** This game's data version (backup before upgrade). */
    public static int currentDataVersion() {
        return net.minecraft.SharedConstants.getCurrentVersion().getDataVersion().getVersion();
    }

    /** Locator markers need the locator bar, which 1.21.1 doesn't have: nothing to do. */
    public static void locatorTick(net.minecraft.client.Minecraft mc) {
    }
}
