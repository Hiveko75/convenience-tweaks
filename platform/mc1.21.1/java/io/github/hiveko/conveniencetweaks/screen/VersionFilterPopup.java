package io.github.hiveko.conveniencetweaks.screen;

import io.github.hiveko.conveniencetweaks.WorldVersionFilter;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

/**
 * The world version filter's drop-down list as a widget ({@link WorldVersionFilter}): it takes clicks and the wheel
 * while the list is open and draws the list above the rest of the screen. It has no area of its own and can't be
 * reached with Tab.
 */
public class VersionFilterPopup extends AbstractWidget {
    private final Font font;
    private final Runnable onChange;

    public VersionFilterPopup(Font font, Runnable onChange) {
        super(0, 0, 0, 0, Component.empty());
        this.font = font;
        this.onChange = onChange;
        this.active = false;
    }

    @Override
    protected void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        if (!WorldVersionFilter.isOpen()) return;
        // this GUI still sorts by depth: the list goes above the world list and the buttons
        graphics.pose().pushPose();
        graphics.pose().translate(0.0F, 0.0F, 400.0F);
        WorldVersionFilter.draw(draw(graphics), font::width, mouseX, mouseY);
        graphics.pose().popPose();
    }

    private WorldVersionFilter.Draw draw(GuiGraphics graphics) {
        return new WorldVersionFilter.Draw() {
            public void fill(int x1, int y1, int x2, int y2, int argb) {
                graphics.fill(x1, y1, x2, y2, argb);
            }

            public void text(String text, int x, int y, int argb) {
                graphics.drawString(font, text, x, y, argb, false);
            }
        };
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return WorldVersionFilter.contains(mouseX, mouseY);
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        if (!WorldVersionFilter.isOpen()) return false;
        if (WorldVersionFilter.click(mouseX, mouseY)) onChange.run();
        return true;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontal, double vertical) {
        return WorldVersionFilter.scroll(mouseX, mouseY, vertical);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
    }
}
