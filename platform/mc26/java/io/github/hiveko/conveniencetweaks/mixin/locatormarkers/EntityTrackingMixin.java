package io.github.hiveko.conveniencetweaks.mixin.locatormarkers;

import io.github.hiveko.conveniencetweaks.LocatorMarkers;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Locator markers: the client starts or stops tracking an entity; raiders are kept in a list ({@link LocatorMarkers}). */
@Mixin(targets = "net.minecraft.client.multiplayer.ClientLevel$EntityCallbacks")
public abstract class EntityTrackingMixin {
    @Inject(method = "onTrackingStart(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void convenienceTweaks$start(Entity entity, CallbackInfo ci) {
        LocatorMarkers.entityTracked(entity, true);
    }

    @Inject(method = "onTrackingEnd(Lnet/minecraft/world/entity/Entity;)V", at = @At("HEAD"))
    private void convenienceTweaks$end(Entity entity, CallbackInfo ci) {
        LocatorMarkers.entityTracked(entity, false);
    }
}
