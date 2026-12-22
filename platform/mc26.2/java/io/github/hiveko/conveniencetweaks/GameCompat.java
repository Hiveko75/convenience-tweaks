package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ContainerInput;
import net.minecraft.world.item.ItemStack;

/** What differs between Minecraft versions for the elytra swap, the keys and the name tags (this one: 26.2). */
public final class GameCompat {
    public static final boolean HAPPY_GHAST = true;
    /** Whether this game version has the locator bar (1.21.6 and later); locator on XP bar needs it. */
    public static final boolean LOCATOR_BAR = true;
    /** Whether the statistics screen has tabs (1.21.11 and later); search in statistics needs them. */
    public static final boolean STATS_TABS = true;

    private GameCompat() {}

    /** The mod's own section in the Controls menu (title: key.category.convenience-tweaks.keys). */
    private static KeyMapping.Category category;

    /** A key in the Controls menu's "Convenience Tweaks" section; {@code code} is a GLFW key code, -1 for none. */
    public static synchronized KeyMapping key(String name, int code) {
        if (category == null) {
            category = KeyMapping.Category.register(
                    net.minecraft.resources.Identifier.fromNamespaceAndPath("convenience-tweaks", "keys"));
        }
        return new KeyMapping(name, code, category);
    }

    /** Whether the item lets you glide in the chest slot; with {@code usable}, only if it will not break on use. */
    public static boolean isGlider(ItemStack stack, boolean usable) {
        return stack.has(DataComponents.GLIDER) && (!usable || !stack.nextDamageWillBreak());
    }

    /** One click in a container, like the player's own: a pickup click, or a swap with hotbar slot {@code button}. */
    public static void click(Minecraft mc, Player player, int containerId, int slot, int button, boolean swap) {
        mc.gameMode.handleContainerInput(containerId, slot, button, swap ? ContainerInput.SWAP : ContainerInput.PICKUP, player);
    }

    /** A short message above the hotbar. */
    public static void message(Player player, Component text) {
        player.sendOverlayMessage(text);
    }

    /** Whether the HUD is hidden (F1). */
    public static boolean hudHidden(Minecraft mc) {
        return mc.gui.hud.isHidden();
    }

    /**
     * Whether the player may click the block from where they stand, with the same one block margin the server allows
     * (double doors: the partner door is clicked only when the server will accept it).
     */
    public static boolean canReach(Player player, net.minecraft.core.BlockPos pos) {
        return player.isWithinBlockInteractionRange(pos, 1.0);
    }

    /** The menu button click (pitch 1, volume 0.25), played on the game's thread (silent screenshots). */
    public static void playClick(Minecraft mc) {
        mc.execute(() -> mc.getSoundManager().play(
                net.minecraft.client.resources.sounds.SimpleSoundInstance.forUI(net.minecraft.sounds.SoundEvents.UI_BUTTON_CLICK, 1.0F)));
    }

    /** The options as the game loaded them from options.txt, key to text (keep unused options). */
    public static java.util.Map<String, String> optionLines(net.minecraft.nbt.CompoundTag tag) {
        java.util.Map<String, String> lines = new java.util.LinkedHashMap<>();
        for (String key : tag.keySet()) lines.put(key, tag.getStringOr(key, ""));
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
        return inventory.getSelectedSlot();
    }

    /** The item's registry entry, for its id and tags (item highlights). */
    public static net.minecraft.core.Holder<net.minecraft.world.item.Item> itemHolder(
            net.minecraft.world.item.ItemStack stack) {
        return stack.typeHolder();
    }

    /** The data version a world was last saved with (backup before upgrade). */
    public static int levelDataVersion(net.minecraft.world.level.storage.LevelSummary summary) {
        return summary.levelVersion().minecraftVersion().version();
    }

    /** This game's data version (backup before upgrade). */
    public static int currentDataVersion() {
        return net.minecraft.SharedConstants.getCurrentVersion().dataVersion().version();
    }

    /** Locator markers, once per client tick ({@link LocatorMarkers}). */
    public static void locatorTick(net.minecraft.client.Minecraft mc) {
        LocatorMarkers.tick(mc);
    }

    /** The boss bars on screen (locator markers: is the raid bar one of them?). */
    public static java.util.Collection<net.minecraft.client.gui.components.LerpingBossEvent> bossEvents(
            net.minecraft.client.Minecraft mc) {
        return ((io.github.hiveko.conveniencetweaks.mixin.locatormarkers.BossOverlayAccessor) mc.gui.hud.getBossOverlay())
                .convenienceTweaks$events().values();
    }

    /** The items in a bundle, or none for any other item (locator markers: compasses in bundles). */
    public static Iterable<ItemStack> bundleItems(ItemStack stack) {
        net.minecraft.world.item.component.BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        return contents == null ? java.util.List.of() : contents.itemCopyStream()::iterator;
    }

    /** A waypoint style as the game loaded it (player faces and the pillager head: which size step), or null. */
    public static net.minecraft.client.resources.WaypointStyle waypointStyle(
            net.minecraft.resources.ResourceKey<net.minecraft.world.waypoints.WaypointStyleAsset> key) {
        net.minecraft.client.Minecraft mc = net.minecraft.client.Minecraft.getInstance();
        return key == null ? null : mc.gui.hud.getWaypointStyles().get(key);
    }
}
