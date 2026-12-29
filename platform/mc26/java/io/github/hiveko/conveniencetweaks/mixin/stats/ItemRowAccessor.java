package io.github.hiveko.conveniencetweaks.mixin.stats;

import net.minecraft.world.item.Item;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Search in statistics: the item of an Items row (the column header is not an item row). */
@Mixin(targets = "net.minecraft.client.gui.screens.achievement.StatsScreen$ItemStatisticsList$ItemRow")
public interface ItemRowAccessor {
    @Accessor("item")
    Item convenienceTweaks$item();
}
