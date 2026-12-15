package io.github.hiveko.conveniencetweaks.mixin.stats;

import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/** Search in statistics: the name a General row shows. */
@Mixin(targets = "net.minecraft.client.gui.screens.achievement.StatsScreen$GeneralStatisticsList$Entry")
public interface GeneralEntryAccessor {
    @Accessor("statDisplay")
    Component convenienceTweaks$statDisplay();
}
