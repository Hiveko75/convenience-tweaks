package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin(ClientPacketListener.class)
public abstract class GhastHintMixin {
    @ModifyConstant(method = "handleSetEntityPassengersPacket", constant = @Constant(stringValue = "mount.onboard"),
            require = 0)
    // Called by Mixin. skipcq: JAVA-W0324
    private String convenienceTweaks$pilotHint(String original) {
        LocalPlayer player = Minecraft.getInstance().player;
        return player != null && player.getVehicle() instanceof HappyGhast mount
                && mount.getFirstPassenger() == player && mount.isWearingBodyArmor() && Tweaks.happyGhastControls()
                ? "convenience-tweaks.ghast.pilot_hint" : original;
    }
}
