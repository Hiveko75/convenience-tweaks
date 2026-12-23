package io.github.hiveko.conveniencetweaks.mixin.openbehind;

import io.github.hiveko.conveniencetweaks.OpenBehind;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.ServerPlayerGameMode;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

/** Open behind signs, in the server inside the player's own game: guests without this tweak ({@link OpenBehind}). */
@Mixin(ServerPlayerGameMode.class)
public abstract class OpenBehindGuestBlockMixin {
    @ModifyVariable(method = "useItemOn", at = @At("HEAD"), argsOnly = true)
    private BlockHitResult convenienceTweaks$blockBehind(BlockHitResult hit, ServerPlayer player, Level level,
            ItemStack stack, InteractionHand hand) {
        BlockHitResult behind = OpenBehind.onServer(player, hand) ? OpenBehind.block(player, hand, hit) : null;
        return behind != null ? behind : hit;
    }
}
