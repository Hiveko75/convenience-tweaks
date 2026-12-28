package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.world.inventory.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** The slot under the mouse (1.21.11 to 26.3; 26.4 has a slot widget instead). */
@Mixin(AbstractContainerScreen.class)
public interface HoveredSlotAccessor {
    @Invoker("getHoveredSlot")
    Slot convenienceTweaks$hoveredSlot(double mouseX, double mouseY);
}
