package io.github.hiveko.conveniencetweaks.mixin.keys;

import io.github.hiveko.conveniencetweaks.ElytraSwap;
import io.github.hiveko.conveniencetweaks.KeyBinds;
import net.minecraft.client.Minecraft;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** The end of every client tick: the mod's keys ({@link KeyBinds}) and the elytra swap's landing ({@link ElytraSwap}). */
@Mixin(Minecraft.class)
public abstract class ClientTickMixin {
    @Inject(method = "tick", at = @At("TAIL"))
    private void convenienceTweaks$tick(CallbackInfo ci) {
        Minecraft mc = (Minecraft) (Object) this;
        KeyBinds.tick(mc);
        ElytraSwap.tick(mc);
    }
}
