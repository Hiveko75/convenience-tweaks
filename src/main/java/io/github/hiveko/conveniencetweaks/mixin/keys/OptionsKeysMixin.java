package io.github.hiveko.conveniencetweaks.mixin.keys;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import io.github.hiveko.conveniencetweaks.KeyBinds;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Adds the mod's keys ({@link KeyBinds}) to the game's key list before the options file is read, so the keys appear
 * in the Controls menu and the player's choices are loaded and saved with the game's own. Without Fabric API.
 */
@Mixin(Options.class)
public abstract class OptionsKeysMixin {
    @Mutable
    @Shadow
    @Final
    public KeyMapping[] keyMappings;

    @Inject(method = "load", at = @At("HEAD"))
    private void convenienceTweaks$addKeys(CallbackInfo ci) {
        List<KeyMapping> list = new ArrayList<>(Arrays.asList(keyMappings));
        boolean added = false;
        for (KeyMapping k : KeyBinds.mappings()) {
            if (!list.contains(k)) {
                list.add(k);
                added = true;
            }
        }
        if (added) keyMappings = list.toArray(new KeyMapping[0]);
    }
}
