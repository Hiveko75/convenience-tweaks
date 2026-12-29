package io.github.hiveko.conveniencetweaks.mixin.locatormarkers;

import io.github.hiveko.conveniencetweaks.LocatorMarkers;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Locator markers: the client's own inventory changed, so the compasses are looked up again at the next tick
 * ({@link LocatorMarkers}). The hooks are Locator Lodestones' PlayerInventoryMixin; the single player server's copy
 * of the inventory is left out.
 */
@Mixin(Inventory.class)
public abstract class InventoryChangedMixin {
    @Shadow
    @Final
    public Player player;

    @Inject(method = {"setChanged", "setItem"}, at = @At("RETURN"))
    private void convenienceTweaks$changed(CallbackInfo ci) {
        if (player instanceof LocalPlayer) LocatorMarkers.inventoryChanged();
    }

    @Inject(method = "removeFromSelected", at = @At("RETURN"))
    private void convenienceTweaks$dropped(boolean all, CallbackInfoReturnable<ItemStack> cir) {
        if (player instanceof LocalPlayer) LocatorMarkers.inventoryChanged();
    }
}
