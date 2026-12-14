package io.github.hiveko.vanillafinest.tweaks.mixin.hotbar;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.vanillafinest.tweaks.HotbarScroll;
import io.github.hiveko.vanillafinest.tweaks.Tweaks;
import net.minecraft.client.MouseHandler;
import net.minecraft.client.ScrollWheelHandler;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * No hotbar wrap: scrolling the mouse wheel past the first or last hotbar slot stops there instead of jumping to
 * the other end. Only the hotbar's scroll in {@code MouseHandler.onScroll} is changed; the game uses the same helper
 * for picking an item in a bundle, which still wraps. Not applied when Disable Hotbar Wrap is installed
 * ({@code MixinPlugin}). 1.21.1 has its own mixin (its hotbar scroll is {@code Inventory.swapPaint}).
 * <p>
 * Axiom wraps the same call for its builder tool slot. The higher priority puts this wrapper outside Axiom's, so
 * {@link HotbarScroll} sees Axiom's slot before and after Axiom's step and can stop there.
 */
@Mixin(value = MouseHandler.class, priority = 1500)
public abstract class HotbarNoWrapMixin {
    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/ScrollWheelHandler;getNextScrollWheelSelection(DII)I"))
    private int vanillaFinest$stopAtEnds(double delta, int current, int count, Operation<Integer> original) {
        if (!Tweaks.noHotbarWrap() || count <= 0) {
            return original.call(delta, current, count);
        }
        return HotbarScroll.next(current, (int) Math.signum(delta), count, () -> original.call(delta, current, count));
    }
}
