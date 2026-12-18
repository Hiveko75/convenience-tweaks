package io.github.hiveko.conveniencetweaks.mixin.highlights;

import java.util.List;

import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Item highlights: the frame's layers, to start the highlights' own layer only once a frame. */
@Mixin(GuiRenderState.class)
public interface GuiRenderStateAccessor {
    @SuppressWarnings("rawtypes")
    @Accessor("strata")
    List convenienceTweaks$strata();
}
