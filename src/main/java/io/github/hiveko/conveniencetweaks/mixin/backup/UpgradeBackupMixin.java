package io.github.hiveko.conveniencetweaks.mixin.backup;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import io.github.hiveko.conveniencetweaks.GameCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.screens.worldselection.WorldOpenFlows;
import net.minecraft.world.level.storage.LevelSummary;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

/**
 * Backup before upgrade ({@code backup_before_upgrade}): the game offers a backup before it opens a world only when the
 * world comes from a newer version, when the game is a snapshot, or (26.1 and later) when the save files must be
 * reorganised. A world last saved by an older release is opened at once and upgraded for good. With the switch on,
 * such a world gets the game's own snapshot question ("Do you really want to load this world?", with the world's and
 * the game's version, Create Backup and Load / I Know What I'm Doing!).
 * <p>
 * Only the check in {@code openWorldCheckVersionCompatibility} is changed, the same method in every supported version,
 * so the world list keeps its own icons and tooltips (the snapshot tooltip there would name a snapshot).
 */
@Mixin(WorldOpenFlows.class)
public abstract class UpgradeBackupMixin {
    @ModifyExpressionValue(method = "openWorldCheckVersionCompatibility", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/storage/LevelSummary;backupStatus()"
            + "Lnet/minecraft/world/level/storage/LevelSummary$BackupStatus;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private LevelSummary.BackupStatus convenienceTweaks$askBeforeUpgrade(LevelSummary.BackupStatus status,
            @Local(argsOnly = true) LevelSummary summary) {
        if (status != LevelSummary.BackupStatus.NONE || !Tweaks.backupBeforeUpgrade()) return status;
        int world = GameCompat.levelDataVersion(summary);
        // 0: no version saved (very old worlds, which the game converts with its own screen)
        return world > 0 && world < GameCompat.currentDataVersion() ? LevelSummary.BackupStatus.UPGRADE_TO_SNAPSHOT
                : status;
    }
}
