package io.github.hiveko.conveniencetweaks;

import java.nio.file.Files;
import java.util.ArrayList;
import java.util.List;

import io.github.hiveko.conveniencetweaks.mixin.backup.UpgradeBackupMixin;
import io.github.hiveko.conveniencetweaks.mixin.chat.CommandHistoryMixin;
import io.github.hiveko.conveniencetweaks.mixin.options.KeepUnusedOptionsMixin;
import io.github.hiveko.conveniencetweaks.mixin.tooltip.EnchantmentOrderMixin;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.tags.EnchantmentTags;
import net.minecraft.util.ArrayListDeque;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.storage.LevelSummary;
import net.minecraft.world.level.storage.LevelSummary.BackupStatus;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ProtectionTest extends ClientFixture {
    @Test
    void loginFilterProtectsBothLoadedAndNewHistory() throws Exception {
        var type = CommandHistoryMixin.class;
        var history = mock(type,CALLS_REAL_METHODS);
        ArrayListDeque<String> commands = new ArrayListDeque<>();
        commands.add("/login example");
        commands.add("/list");
        commands.add("/register example");
        field(type,"lastCommands").set(history,commands);
        invoke(type,history,"convenienceTweaks$dropLoginCommands",config,null);
        assertEquals(List.of("/list"),new ArrayList<>(commands));
        var callback = new CallbackInfo("append",true);
        invoke(type,history,"convenienceTweaks$skipLoginCommand","/list",callback);
        assertFalse(callback.isCancelled());
        invoke(type,history,"convenienceTweaks$skipLoginCommand","/login example",callback);
        assertTrue(callback.isCancelled());
        Tweaks.set(Tweaks.LONGER_COMMAND_HISTORY,false);
        var vanilla = new CallbackInfo("append",true);
        invoke(type,history,"convenienceTweaks$skipLoginCommand","/login example",vanilla);
        assertFalse(vanilla.isCancelled());
    }

    @Test
    void onlyOlderVersionedSavesNeedAnExtraBackupPrompt() throws Exception {
        var type = UpgradeBackupMixin.class;
        var menu = mock(type,CALLS_REAL_METHODS);
        LevelSummary summary = mock(LevelSummary.class,RETURNS_DEEP_STUBS);
        int current = GameCompat.currentDataVersion();
        when(summary.levelVersion().minecraftVersion().version()).thenReturn(0,current,current-1);
        String check = "convenienceTweaks$askBeforeUpgrade";
        assertSame(BackupStatus.UPGRADE_TO_SNAPSHOT,invoke(type,menu,check,BackupStatus.UPGRADE_TO_SNAPSHOT,summary));
        assertSame(BackupStatus.NONE,invoke(type,menu,check,BackupStatus.NONE,summary));
        assertSame(BackupStatus.NONE,invoke(type,menu,check,BackupStatus.NONE,summary));
        assertSame(BackupStatus.UPGRADE_TO_SNAPSHOT,invoke(type,menu,check,BackupStatus.NONE,summary));
        Tweaks.set(Tweaks.BACKUP_BEFORE_UPGRADE,false);
        assertSame(BackupStatus.NONE,invoke(type,menu,check,BackupStatus.NONE,summary));
    }

    @Test
    void optionsHookReturnsOriginalTagAndRetainsUnknownKey() throws Exception {
        var type = KeepUnusedOptionsMixin.class;
        var options = mock(type,CALLS_REAL_METHODS);
        var file = config.resolve("options.txt");
        Files.write(file,List.of("current:new"));
        field(type,"optionsFile").set(options,file.toFile());
        CompoundTag tag = new CompoundTag();
        tag.putString("current","old");
        tag.putString("missing","value");
        assertSame(tag,invoke(type,options,"convenienceTweaks$noteLoadedOptions",tag));
        invoke(type,options,"convenienceTweaks$keepUnusedOptions",(Object)null);
        assertEquals(List.of("current:new","missing:value"),Files.readAllLines(file));
    }

    @Test
    void sortingOnlyOverridesTheTooltipTagWhenRegistryIsReady() throws Exception {
        var access = mock(HolderLookup.Provider.class);
        HolderSet<Enchantment> sorted = HolderSet.direct(List.of());
        var result = new CallbackInfoReturnable<HolderSet<?>>("order",true);
        String hook = "convenienceTweaks$sortedOrder";
        try (var order = mockStatic(EnchantmentOrder.class)) {
            order.when(() -> EnchantmentOrder.forTooltip(access)).thenReturn(null,sorted);
            call(EnchantmentOrderMixin.class,hook,null,null,EnchantmentTags.TOOLTIP_ORDER,result);
            call(EnchantmentOrderMixin.class,hook,access,null,null,result);
            call(EnchantmentOrderMixin.class,hook,access,null,EnchantmentTags.TOOLTIP_ORDER,result);
            assertFalse(result.isCancelled());
            call(EnchantmentOrderMixin.class,hook,access,null,EnchantmentTags.TOOLTIP_ORDER,result);
            assertSame(sorted,result.getReturnValue());
        }
    }
}
