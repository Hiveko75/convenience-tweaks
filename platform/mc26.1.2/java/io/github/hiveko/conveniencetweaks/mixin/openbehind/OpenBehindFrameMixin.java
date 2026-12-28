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

/** Open behind signs, 26.x: the player's right click on an item frame goes to the block behind it ({@link OpenBehind}). */
@Mixin(Minecraft.class)
public abstract class OpenBehindFrameMixin {
    @WrapOperation(method = "startUseItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/multiplayer/MultiPlayerGameMode;interact(Lnet/minecraft/world/entity/player/Player;Lnet/minecraft/world/entity/Entity;Lnet/minecraft/world/phys/EntityHitResult;Lnet/minecraft/world/InteractionHand;)Lnet/minecraft/world/InteractionResult;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private InteractionResult convenienceTweaks$frameBehind(MultiPlayerGameMode gameMode, Player player,
            Entity entity, EntityHitResult hit, InteractionHand hand, Operation<InteractionResult> original) {
        if (player instanceof LocalPlayer local) {
            BlockHitResult behind = OpenBehind.entity(player, hand, entity);
            if (behind != null) return gameMode.useItemOn(local, hand, behind);
        }
        return original.call(gameMode, player, entity, hit, hand);
    }
}
