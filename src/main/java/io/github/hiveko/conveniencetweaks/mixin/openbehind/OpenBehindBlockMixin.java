package io.github.hiveko.conveniencetweaks.mixin.openbehind;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.OpenBehind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Open behind signs: the player's right click on a block goes to the block behind the sign or banner ({@link OpenBehind}). */
@Mixin(Minecraft.class)
public abstract class OpenBehindBlockMixin {
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;useItemOn(Lnet/minecraft/client/player/LocalPlayer;Lnet/minecraft/world/InteractionHand;Lnet/minecraft/world/phys/BlockHitResult;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult convenienceTweaks$blockBehind(MultiPlayerGameMode gameMode, LocalPlayer player,
            InteractionHand hand, BlockHitResult hit, Operation<InteractionResult> original) {
        if (OpenBehind.handCounts(hand, ((Minecraft) (Object) this).hasSingleplayerServer())) {
            BlockHitResult behind = OpenBehind.block(player, hand, hit);
            // the main hand's click opens it, also when the free off hand led here
            if (behind != null) return original.call(gameMode, player, InteractionHand.MAIN_HAND, behind);
        }
        return original.call(gameMode, player, hand, hit);
    }
}
