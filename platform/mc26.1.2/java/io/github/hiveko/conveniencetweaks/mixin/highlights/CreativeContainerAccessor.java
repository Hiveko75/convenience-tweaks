package io.github.hiveko.conveniencetweaks.mixin.highlights;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import net.minecraft.world.SimpleContainer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Item highlights: the creative item list's container, to tell its slots apart ({@code ItemHighlights.SMOOTH_SCROLLING}). */
@Mixin(CreativeModeInventoryScreen.class)
public interface CreativeContainerAccessor {
    @Accessor("CONTAINER")
    static SimpleContainer convenienceTweaks$container() {
        throw new AssertionError();
    }
}
