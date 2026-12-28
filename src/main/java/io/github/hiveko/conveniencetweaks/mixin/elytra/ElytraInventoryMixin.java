package io.github.hiveko.conveniencetweaks.mixin.elytra;

import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.Share;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;
import io.github.hiveko.conveniencetweaks.ElytraSwap;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Observe the result of a player's inventory click, including a hotbar swap or shift-click. */
@Mixin(AbstractContainerMenu.class)
public abstract class ElytraInventoryMixin {
    @Inject(method = "clicked", at = @At("HEAD"))
    private void convenienceTweaks$beforeClick(CallbackInfo ci, @Local(argsOnly = true) Player player,
            @Share("chest") LocalRef<ItemStack> chest) {
        if (player instanceof LocalPlayer) chest.set(player.getItemBySlot(EquipmentSlot.CHEST));
    }

    @Inject(method = "clicked", at = @At("RETURN"))
    private void convenienceTweaks$afterClick(CallbackInfo ci, @Local(argsOnly = true) Player player,
            @Share("chest") LocalRef<ItemStack> chest) {
        if (player instanceof LocalPlayer) ElytraSwap.afterInput(player, chest.get());
    }
}
