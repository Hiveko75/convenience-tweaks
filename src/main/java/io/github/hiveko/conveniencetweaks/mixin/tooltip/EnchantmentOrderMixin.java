package io.github.hiveko.conveniencetweaks.mixin.tooltip;

import io.github.hiveko.conveniencetweaks.EnchantmentOrder;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.resources.ResourceKey;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Enchantment order: when the tooltip of an item's (or enchanted book's) enchantments asks for the
 * {@code minecraft:tooltip_order} tag, it gets every enchantment in {@link EnchantmentOrder}'s order instead, so the
 * lines are sorted on the player's side, also on servers. The game's own code still writes the lines; enchantments
 * the list would miss are added after it by that code, as before. {@code getTagOrEmpty} is only called from
 * {@code addToTooltip} (checked in 1.21.1, 1.21.11, 26.1.2, 26.2, 26.3, 26.4 and 26.4.1).
 */
@Mixin(ItemEnchantments.class)
public abstract class EnchantmentOrderMixin {
    @Inject(method = "getTagOrEmpty", at = @At("HEAD"), cancellable = true)
    private static void convenienceTweaks$sortedOrder(HolderLookup.Provider registries, ResourceKey<?> registry,
                                                      TagKey<?> tag, CallbackInfoReturnable<HolderSet<?>> cir) {
        if (registries == null || !Tweaks.enchantmentOrder() || !EnchantmentTags.TOOLTIP_ORDER.equals(tag)) return;
        HolderSet<Enchantment> sorted = EnchantmentOrder.forTooltip(registries);
        if (sorted != null) cir.setReturnValue(sorted);
    }
}
