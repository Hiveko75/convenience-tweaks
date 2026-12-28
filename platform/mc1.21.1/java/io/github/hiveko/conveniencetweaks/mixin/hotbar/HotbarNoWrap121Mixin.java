package io.github.hiveko.conveniencetweaks.mixin.hotbar;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.HotbarScroll;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.MouseHandler;
import net.minecraft.world.entity.player.Inventory;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * No hotbar wrap on 1.21.1: here the mouse wheel moves the hotbar selection through {@code Inventory.swapPaint},
 * which wraps around; with the switch on the selection stops at the first and last slot instead.
 */
@Mixin(MouseHandler.class)
public abstract class HotbarNoWrap121Mixin {
    @WrapOperation(method = "onScroll", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/entity/player/Inventory;swapPaint(D)V"))
    // Called by Mixin. skipcq: JAVA-W0324
    private void convenienceTweaks$stopAtEnds(Inventory inventory, double delta, Operation<Void> original) {
        if (!Tweaks.noHotbarWrap()) {
            original.call(inventory, delta);
            return;
        }
        // the original call runs Axiom's builder tool slot check (Axiom hooks Inventory.swapPaint on 1.21.1)
        inventory.selected = HotbarScroll.next(inventory.selected, (int) Math.signum(delta), Inventory.getSelectionSize(),
                () -> {
                    original.call(inventory, delta);
                    return inventory.selected;
                });
    }
}
