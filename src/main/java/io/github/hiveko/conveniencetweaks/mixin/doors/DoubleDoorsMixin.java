package io.github.hiveko.conveniencetweaks.mixin.doors;

import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import io.github.hiveko.conveniencetweaks.DoubleDoors;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;

/**
 * Double doors: the player's own click on a block, on the client ({@code useItemOn} is what a right click on a block
 * calls; it applies the click to the client's world and sends it to the server). The door's state is noted before
 * the click and compared after it ({@link DoubleDoors}). Around the whole method, because Axiom sends some clicks itself
 * (Force Place, No Updates, a symmetry) and leaves the method early, where an injection at its returns is not reached.
 * Not applied when a mod that also opens the partner door is installed ({@code Overlaps}): both would toggle the
 * partner door as well, and it would end up where it started.
 */
@Mixin(MultiPlayerGameMode.class)
public abstract class DoubleDoorsMixin {
    @WrapMethod(method = "useItemOn")
    // Called by Mixin. skipcq: JAVA-W0324
    private InteractionResult convenienceTweaks$bothDoors(LocalPlayer player, InteractionHand hand, BlockHitResult hit,
            Operation<InteractionResult> original) {
        BlockState before = DoubleDoors.before(player, hit);
        InteractionResult result = original.call(player, hand, hit);
        DoubleDoors.after((MultiPlayerGameMode) (Object) this, player, hand, hit, before);
        return result;
    }
}
