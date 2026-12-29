package io.github.hiveko.conveniencetweaks;

import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.ItemStack;

/** Iterate copies without exposing the live contents of a bundle. */
final class BundleItems {
    private BundleItems() {}

    static Iterable<ItemStack> copies(ItemStack stack) {
        net.minecraft.world.item.component.BundleContents contents = stack.get(DataComponents.BUNDLE_CONTENTS);
        return contents == null ? java.util.List.of() : contents.itemCopyStream()::iterator;
    }
}
