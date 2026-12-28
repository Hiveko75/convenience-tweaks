package io.github.hiveko.conveniencetweaks.mixin.elytra;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.hiveko.conveniencetweaks.ElytraSwap;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;

/** A player can also change the chest slot by using an item from either hand. */
@Mixin(MultiPlayerGameMode.class)
public abstract class ElytraUseMixin {
    @WrapMethod(method = "useItem")
    // MixinExtras calls this wrapper around MultiPlayerGameMode.useItem. skipcq: JAVA-W0324
    private InteractionResult convenienceTweaks$checkEquipment(Player player, InteractionHand hand,
            Operation<InteractionResult> original) {
        ItemStack before = player.getItemBySlot(EquipmentSlot.CHEST);
        InteractionResult result = original.call(player, hand);
        ElytraSwap.afterInput(player, before);
        return result;
    }
}
