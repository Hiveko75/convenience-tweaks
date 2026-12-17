package io.github.hiveko.conveniencetweaks.mixin.clienttweaks;

import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Invoker;

/** One ghost slot (a package-private record in GhostSlots): the item shown at an index, and whether it is the result. */
@Mixin(targets = "net.minecraft.client.gui.screens.recipebook.GhostSlots$GhostSlot")
public interface GhostSlotAccessor {
    @Invoker("getItem")
    ItemStack convenienceTweaks$getItem(int index);

    @Invoker("items")
    java.util.List<ItemStack> convenienceTweaks$items();

    @Invoker("isResultSlot")
    boolean convenienceTweaks$isResultSlot();
}
