package io.github.hiveko.conveniencetweaks.mixin.stats;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import io.github.hiveko.conveniencetweaks.StatsSearch;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.layouts.HeaderAndFooterLayout;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.achievement.StatsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Search in statistics: the screen starts with no search text, and its footer gets a search box to the left of
 * Done (both 150 wide, 8 apart, where Done alone was 200). The game adds the footer's widgets to the screen itself
 * after this. Typing filters the lists ({@link StatsSearch}). Not applied when a mod that clashes with it is installed
 * ({@code Overlaps}).
 */
@Mixin(StatsScreen.class)
public abstract class StatsScreenSearchMixin extends Screen {
    protected StatsScreenSearchMixin(Component title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("RETURN"))
    private void convenienceTweaks$newSearch(CallbackInfo ci) {
        StatsSearch.reset();
    }

    // Vanilla has set tab availability from the full lists and is about to lay them out.
    @Inject(method = "onStatsUpdated", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/screens/achievement/StatsScreen;repositionElements()V"))
    private void convenienceTweaks$filterLists(CallbackInfo ci) {
        if (Tweaks.statsSearch()) StatsSearch.listsReady();
    }

    @WrapOperation(method = "init", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToFooter(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"))
    // Called by Mixin. skipcq: JAVA-W0324
    private LayoutElement convenienceTweaks$addSearchBox(HeaderAndFooterLayout layout, LayoutElement done,
            Operation<LayoutElement> original) {
        if (!Tweaks.statsSearch()) return original.call(layout, done);
        EditBox box = new EditBox(font, 150, 20, Component.translatable("convenience-tweaks.stats_search"));
        box.setHint(Component.translatable("convenience-tweaks.stats_search.hint").withStyle(ChatFormatting.DARK_GRAY));
        box.setMaxLength(64);
        box.setValue(StatsSearch.query());
        box.setResponder(StatsSearch::setQuery);
        if (done instanceof AbstractWidget button) button.setWidth(150);
        LinearLayout row = LinearLayout.horizontal().spacing(8);
        row.addChild(box);
        row.addChild(done);
        original.call(layout, row);
        return done;
    }
}
