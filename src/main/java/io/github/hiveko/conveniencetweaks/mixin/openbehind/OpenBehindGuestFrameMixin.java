package io.github.hiveko.conveniencetweaks.mixin.openbehind;

import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.OpenBehind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Open behind signs, in the server inside the player's own game: item frames clicked by guests without this tweak
 * ({@link OpenBehind}). The player's own side calls this method too; there the check for a server player ends it.
 */
@Mixin(Player.class)
public abstract class OpenBehindGuestFrameMixin {
    @Inject(method = "interactOn", at = @At("HEAD"), cancellable = true)
    private void convenienceTweaks$blockBehind(CallbackInfoReturnable<InteractionResult> cir,
            @Local(argsOnly = true) Entity entity, @Local(argsOnly = true) InteractionHand hand) {
        Player self = (Player) (Object) this;
        if (!OpenBehind.onServer(self, hand)) return;
        BlockHitResult behind = OpenBehind.entity(self, hand, entity);
        if (behind == null) return;
        ServerPlayer player = (ServerPlayer) self;
        cir.setReturnValue(player.gameMode.useItemOn(player, player.level(), player.getItemInHand(hand), hand, behind));
    }
}
