package io.github.hiveko.conveniencetweaks.mixin.highlights;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Item highlights: the frame's draw list, to start the highlights' own layer ({@code ItemHighlights.ownLayer}). */
@Mixin(GuiGraphicsExtractor.class)
public interface GuiGraphicsStateAccessor {
    @Accessor("guiRenderState")
    GuiRenderState convenienceTweaks$guiRenderState();
}
