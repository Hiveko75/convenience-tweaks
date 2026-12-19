package io.github.hiveko.conveniencetweaks.mixin.keys;

import io.github.hiveko.conveniencetweaks.ElytraSwap;
import io.github.hiveko.conveniencetweaks.FlySpeed;
import io.github.hiveko.conveniencetweaks.GameCompat;
import io.github.hiveko.conveniencetweaks.ItemHighlights;
import io.github.hiveko.conveniencetweaks.KeyBinds;
import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The end of every client tick: the mod's keys ({@link KeyBinds}), the elytra swap's landing ({@link ElytraSwap}), the
 * new item marks ({@link NewItemMarks}), the item highlights' rule file ({@link ItemHighlights}) and the chosen flying
 * speed ({@link FlySpeed}) and the locator markers ({@link GameCompat#locatorTick}).
 */
@Mixin(Minecraft.class)
public abstract class ClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void convenienceTweaks$tick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        KeyBinds.tick(mc);
        ElytraSwap.tick(mc);
        NewItemMarks.tick(mc);
        ItemHighlights.tick();
        FlySpeed.tick(mc);
        GameCompat.locatorTick(mc);
    }
}
