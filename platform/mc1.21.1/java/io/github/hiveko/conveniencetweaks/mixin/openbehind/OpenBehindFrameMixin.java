package io.github.hiveko.conveniencetweaks.mixin.openbehind;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.OpenBehind;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/** Open behind signs, 1.21.x: the player's right click on an item frame goes to the block behind it ({@link OpenBehind}). */
@Mixin(Minecraft.class)
public abstract class OpenBehindFrameMixin {
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;interactAt(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    private InteractionResult convenienceTweaks$frameBehind(MultiPlayerGameMode gameMode, Player player,
            Entity entity, EntityHitResult hit, InteractionHand hand, Operation<InteractionResult> original) {
        if (player instanceof LocalPlayer local
                && OpenBehind.handCounts(hand, ((Minecraft) (Object) this).hasSingleplayerServer())) {
            BlockHitResult behind = OpenBehind.entity(player, hand, entity);
            // the main hand's click opens it, also when the free off hand led here
            if (behind != null) return gameMode.useItemOn(local, InteractionHand.MAIN_HAND, behind);
        }
        return original.call(gameMode, player, entity, hit, hand);
    }
}
