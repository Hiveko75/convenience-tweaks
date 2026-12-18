package io.github.hiveko.conveniencetweaks.mixin.highlights;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Item highlights: the frame's draw list, to start the highlights' own layer ({@code ItemHighlights.ownLayer}). */
@Mixin(GuiGraphics.class)
public interface GuiGraphicsStateAccessor {
    @Accessor("guiRenderState")
    GuiRenderState convenienceTweaks$guiRenderState();
}
