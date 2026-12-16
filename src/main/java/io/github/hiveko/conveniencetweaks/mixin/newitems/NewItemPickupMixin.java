package io.github.hiveko.conveniencetweaks.mixin.newitems;

import io.github.hiveko.conveniencetweaks.NewItemMarks;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * New item marks: the server's "item picked up" message, before the game removes the item entity, so its item can
 * still be read ({@link NewItemMarks#pickedUp}). Not applied when a mod that clashes with it is installed ({@code
 * Overlaps}).
 */
@Mixin(ClientPacketListener.class)
public abstract class NewItemPickupMixin {
    @Inject(method = "handleTakeItemEntity", at = @At("HEAD"))
    private void convenienceTweaks$notePickup(ClientboundTakeItemEntityPacket packet, CallbackInfo ci) {
        NewItemMarks.pickedUp(packet);
    }
}
