package io.github.hiveko.conveniencetweaks.mixin.worldfilter;

import java.util.List;

import io.github.hiveko.conveniencetweaks.Tweaks;
import io.github.hiveko.conveniencetweaks.WorldVersionFilter;
import io.github.hiveko.conveniencetweaks.screen.VersionFilterPopup;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.SelectWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldSelectionList;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * World version filter, the world list screen ({@link WorldVersionFilter}): the button sits right of the search box
 * (the two are centred together) and opens the drop-down list. Opening the screen chooses the running version; a
 * new window size keeps the choice.
 */
@Mixin(SelectWorldScreen.class)
public abstract class WorldFilterScreenMixin extends Screen {
    @Shadow
    protected EditBox searchBox;
    @Shadow
    private WorldSelectionList list;
    @Unique
    private Button convenienceTweaks$filterButton;

    protected WorldFilterScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void convenienceTweaks$chooseRunningVersion(Screen lastScreen, CallbackInfo ci) {
        WorldVersionFilter.screenOpened();
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void convenienceTweaks$addVersionFilter(CallbackInfo ci) {
        convenienceTweaks$filterButton = null;
        if (!Tweaks.worldVersionFilter() || searchBox == null) return;
        WorldVersionFilter.close();
        convenienceTweaks$filterButton = addRenderableWidget(Button.builder(WorldVersionFilter.buttonLabel(),
                b -> WorldVersionFilter.toggle(b.getX(), b.getY(), b.getWidth(), b.getHeight(), width, height,
                        font::width))
                .bounds(0, 0, 80, 20)
                .tooltip(Tooltip.create(Component.translatable("convenience-tweaks.option.world_version_filter.tooltip")))
                .build());
        VersionFilterPopup popup = addRenderableWidget(new VersionFilterPopup(font, () -> {
            if ((Object) list instanceof WorldListAccessor access && access.convenienceTweaks$levels() != null) {
                String filter = access.convenienceTweaks$filter();
                access.convenienceTweaks$fillLevels(filter == null ? "" : filter, access.convenienceTweaks$levels());
            }
            convenienceTweaks$filterButton.setMessage(WorldVersionFilter.buttonLabel());
            convenienceTweaks$place();
        }));
        // first in line for clicks and the wheel, so the open list gets them before the world list under it
        @SuppressWarnings("unchecked")
        List<GuiEventListener> listeners = (List<GuiEventListener>) children();
        listeners.remove(popup);
        listeners.add(0, popup);
        convenienceTweaks$place();
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void convenienceTweaks$placeVersionFilter(CallbackInfo ci) {
        convenienceTweaks$place();
    }

    /** The search box and the button, centred together on the search box's row. */
    @Unique
    private void convenienceTweaks$place() {
        Button button = convenienceTweaks$filterButton;
        if (button == null) return;
        int buttonWidth = Math.max(70, Math.min(130, font.width(button.getMessage()) + 16));
        int left = (width - searchBox.getWidth() - 4 - buttonWidth) / 2;
        searchBox.setX(left);
        button.setX(left + searchBox.getWidth() + 4);
        button.setY(searchBox.getY());
        button.setWidth(buttonWidth);
        button.setHeight(searchBox.getHeight());
    }
}
