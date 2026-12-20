package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

/**
 * Armor bars: a tiny durability bar for each worn armor piece, just above the hotbar in the gap between the hearts
 * and the hunger bar (boots at the bottom, helmet at the top). Each bar has the length and colour of the bar the
 * game draws on the item itself; armor that has not been damaged yet shows a full bar. The bars move up when the
 * level number is shown, and are not drawn in creative or spectator mode, which have no hearts either.
 * <p>
 * Taken from microDurability Armor Bars (Hiveko, MIT), which is based on microDurability by pajic (MIT): the same
 * place and look. The notice is in the jar's licenses folder. Drawn from each version's hotbar hook
 * ({@code mixin.armorbars}); left out while a microDurability mod is installed ({@link Overlaps}).
 */
public final class ArmorBars {
    /** Fills a rectangle; the game's GUI drawing class has a different name in older versions. */
    @FunctionalInterface
    public interface Fill {
        void fill(int x1, int y1, int x2, int y2, int argb);
    }

    private static final EquipmentSlot[] SLOTS = {
            EquipmentSlot.FEET, EquipmentSlot.LEGS, EquipmentSlot.CHEST, EquipmentSlot.HEAD
    };
    /** The width of the game's own item bar, and of the dark strip behind it. */
    private static final int WIDTH = 13;
    private static final int HEIGHT = 2;
    private static final int SPACING = 3;
    private static final int BLACK = 0xFF000000;

    private ArmorBars() {}

    /** Draws the bars for a GUI of this size. Called after the hotbar, so the game's hidden HUD (F1) hides them. */
    public static void draw(int guiWidth, int guiHeight, Fill fill) {
        if (!Tweaks.armorBars()) return;
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null || mc.gameMode == null || !mc.gameMode.canHurtPlayer()) return;
        int x = guiWidth / 2 - 7;
        int y = guiHeight - 30;
        // the level number sits here once the player has a level
        if (player.experienceLevel > 0) y -= 6;
        for (EquipmentSlot slot : SLOTS) {
            y -= SPACING;
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            fill.fill(x, y, x + WIDTH, y + HEIGHT, BLACK);
            fill.fill(x, y, x + stack.getBarWidth(), y + 1, BLACK | stack.getBarColor());
        }
    }
}
