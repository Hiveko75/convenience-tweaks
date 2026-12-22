package io.github.hiveko.conveniencetweaks.mixin.ghast;

import io.github.hiveko.conveniencetweaks.ScreenCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import io.github.hiveko.conveniencetweaks.ghast.GhastKeys;
import io.github.hiveko.conveniencetweaks.ghast.GhastPilot;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.entity.player.Input;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(LocalPlayer.class)
public abstract class GhastInputMixin implements GhastPilot {
    @Unique private GhastKeys convenienceTweaks$flight;

    @Override
    public GhastKeys convenienceTweaks$ghastKeys() {
        return convenienceTweaks$flight;
    }

    // Sample after bindings and input mods, before vanilla uses and sends the dismount bit.
    @Inject(method = "aiStep", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/player/ClientInput;tick()V", shift = At.Shift.AFTER))
    private void convenienceTweaks$readGhastControls(CallbackInfo ci) {
        LocalPlayer pilot = (LocalPlayer) (Object) this;
        if (!(pilot.getVehicle() instanceof HappyGhast ghast) || ghast.getFirstPassenger() != pilot
                || !ghast.isWearingBodyArmor() || !Tweaks.happyGhastControls()) {
            convenienceTweaks$flight = null;
            return;
        }
        Minecraft game = Minecraft.getInstance();
        if (convenienceTweaks$flight == null) convenienceTweaks$flight = new GhastKeys();
        Input input = pilot.input.keyPresses;
        boolean menu = ScreenCompat.open() != null;
        // the game's Sneak option: Toggle turns every press into a change of state (see GhastKeys)
        boolean leave = !menu && convenienceTweaks$flight.sample(ghast, input.shift(),
                game.options.toggleCrouch().get(), input.forward(), input.sprint(), game.options.sprintWindow().get());
        if (menu) convenienceTweaks$flight.reset();
        // Sneak reaches the game, and through it the server, only as the dismount request
        if (input.shift() != leave) {
            pilot.input.keyPresses = new Input(input.forward(), input.backward(), input.left(), input.right(),
                    input.jump(), leave, input.sprint());
        }
    }

    @Inject(method = "removeVehicle", at = @At("HEAD"))
    private void convenienceTweaks$leaveGhast(CallbackInfo ci) {
        convenienceTweaks$flight = null;
    }
}
