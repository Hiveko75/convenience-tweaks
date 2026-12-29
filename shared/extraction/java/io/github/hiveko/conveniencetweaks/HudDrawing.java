package io.github.hiveko.conveniencetweaks;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.PlayerFaceExtractor;
import net.minecraft.client.multiplayer.PlayerInfo;
import net.minecraft.resources.Identifier;
import net.minecraft.util.Mth;
import net.minecraft.world.waypoints.TrackedWaypoint;

/** Drawing shared by the extraction-based HUD versions. The mixins supply their own pipeline hooks. */
public final class HudDrawing {
    private HudDrawing() {}

    public static boolean drawHead(GuiGraphicsExtractor graphics, Identifier sprite, int x, int y, int width,
            int height, int colour, TrackedWaypoint waypoint) {
        PlayerInfo player = width == 9 && height == 9 ? LocatorHeads.player(waypoint) : null;
        boolean raider = player == null && width == 9 && height == 9 && LocatorHeads.raider(waypoint);
        if (player == null && !raider) {
            return false;
        }
        int box = LocatorHeads.box(waypoint, sprite);
        int scale = LocatorHeads.scale();
        // drawn in screen pixels, so the face and its frame sit on whole pixels at every GUI scale
        graphics.pose().pushMatrix();
        graphics.pose().scale(1.0F / scale, 1.0F / scale);
        if (player != null) {
            int[] l = LocatorHeads.playerLayout(x, y, box, scale);
            int ring = colour | 0xFF000000;
            graphics.fill(l[0] + 1, l[1], l[2] - 1, l[3], ring);
            graphics.fill(l[0], l[1] + 1, l[2], l[3] - 1, ring);
            PlayerFaceExtractor.extractRenderState(graphics, LocatorHeads.skin(player), l[4], l[5], l[6], player.showHat(), false, -1);
        } else {
            int[] l = LocatorHeads.raiderLayout(x, y, box, scale);
            LocatorHeads.TextureRegion face = LocatorHeads.PILLAGER_FACE_UV;
            LocatorHeads.TextureRegion nose = LocatorHeads.PILLAGER_NOSE_UV;
            graphics.blit(LocatorHeads.PILLAGER, l[0], l[1], l[2], l[3], face.u0(), face.u1(), face.v0(), face.v1());
            graphics.blit(LocatorHeads.PILLAGER, l[4], l[5], l[6], l[7], nose.u0(), nose.u1(), nose.v0(), nose.v1());
        }
        graphics.pose().popMatrix();
        return true;
    }

    public static void letters(GuiGraphicsExtractor graphics, Minecraft mc, float yaw) {
        int top = graphics.guiHeight() - 24 - 5;
        int middle = Mth.ceil((graphics.guiWidth() - 9) / 2.0F);
        for (int i = 0; i < LocatorHeads.letterCount(); i++) {
            int offset = LocatorHeads.letterOffset(i, yaw);
            if (offset == LocatorHeads.HIDDEN) continue;
            String letter = LocatorHeads.letter(i);
            graphics.text(mc.font, letter, middle + offset + (9 - mc.font.width(letter)) / 2, top - 2, 0xFFFFFFFF);
        }
    }

    public static void keys(GuiGraphicsExtractor graphics) {
        if ("off".equals(Tweaks.keyOverlay())) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        boolean right = HotbarKeyLabels.right();
        int y = HotbarKeyLabels.y(graphics.guiHeight());
        for (int slot = 0; slot < 9; slot++) {
            String label = HotbarKeyLabels.label(mc, slot);
            if (label.isEmpty()) continue;
            int width = (int) (mc.font.width(label) * HotbarKeyLabels.SCALE);
            int x = HotbarKeyLabels.x(graphics.guiWidth(), slot, width, right);
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            graphics.pose().scale(HotbarKeyLabels.SCALE, HotbarKeyLabels.SCALE);
            graphics.text(mc.font, label, 0, 0, HotbarKeyLabels.COLOUR, false);
            graphics.pose().popMatrix();
        }
    }

    public static void marks(GuiGraphicsExtractor graphics) {
        for (int slot = 0; slot < 9; slot++) {
            if (!NewItemMarks.isMarked(slot)) continue;
            // the hotbar is 182 wide and centred, the first item 3 in from its edge, 20 apart, 19 above the bottom
            int x = (graphics.guiWidth() - 182) / 2 + 3 + slot * 20, y = graphics.guiHeight() - 19;
            graphics.pose().pushMatrix();
            graphics.pose().translate(x, y);
            NewItemMarks.drawMark(graphics::fill, NewItemMarks.markedItem(slot));
            graphics.pose().popMatrix();
        }
    }
}
