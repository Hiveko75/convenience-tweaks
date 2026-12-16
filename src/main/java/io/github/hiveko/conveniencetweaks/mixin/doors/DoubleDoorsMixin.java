package io.github.hiveko.conveniencetweaks.mixin.doors;

import io.github.hiveko.conveniencetweaks.DoubleDoors;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Double doors: the player's own click on a block, on the client ({@code useItemOn} is what a right click on a block
 * calls; it applies the click to the client's world and sends it to the server). The door's state is noted before
 * the click and compared after it ({@link DoubleDoors}). The game handles clicks on one thread, and the partner's click
 * starts only after this one has returned, so one field is enough. Not applied when a mod that also opens the partner
 * door is installed ({@code Overlaps}): both would toggle the partner door as well, and it would end up where it
 * started.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class DoubleDoorsMixin {
    @Unique
    private BlockState convenienceTweaks$doorBefore;

    @Inject(method = "useItemOn", at = @At("HEAD"))
    private void convenienceTweaks$noteDoor(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir) {
        convenienceTweaks$doorBefore = DoubleDoors.before(player, hit);
    }

    @Inject(method = "useItemOn", at = @At("RETURN"))
    private void convenienceTweaks$clickPartner(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
            CallbackInfoReturnable<InteractionResult> cir) {
        BlockState before = convenienceTweaks$doorBefore;
        convenienceTweaks$doorBefore = null;
        DoubleDoors.after((MultiPlayerGameMode) (Object) this, player, hand, hit, before);
    }
}
