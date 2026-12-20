package io.github.hiveko.conveniencetweaks.mixin.armorbars;

import io.github.hiveko.conveniencetweaks.ArmorBars;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Armor bars: after the hotbar's items are drawn ({@code extractItemHotbar}), the durability bars of the worn armor are
 * drawn above the hotbar ({@link ArmorBars}). The spectator hotbar does not come through here. Not applied when a
 * microDurability mod is installed ({@code Overlaps}).
 */
@Mixin(Hud.class)
public abstract class ArmorBarsMixin {
    @Inject(method = "extractItemHotbar", at = @At("TAIL"))
    private void convenienceTweaks$drawArmorBars(GuiGraphicsExtractor graphics, DeltaTracker delta, CallbackInfo ci) {
        ArmorBars.draw(graphics.guiWidth(), graphics.guiHeight(), graphics::fill);
    }
}
