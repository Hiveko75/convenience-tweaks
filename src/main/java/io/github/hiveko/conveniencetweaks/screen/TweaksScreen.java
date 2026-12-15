package io.github.hiveko.conveniencetweaks.screen;

import io.github.hiveko.conveniencetweaks.ScreenCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The settings screen: one on/off button per switch, in two columns, with what the switch does as its tooltip.
 * A change is written to the settings file and used at once. A switch whose tweak cannot work here is shown greyed
 * out with the reason ({@link Tweaks#unavailable}). Opened from Mod Menu's Configure button ({@link ModMenuEntry}).
 * Only the game's own widgets are used and nothing is drawn by hand, so the same screen works on every version.
 */
public class TweaksScreen extends Screen {
    private final Screen parent;

    public TweaksScreen(Screen parent) {
        super(Component.translatable("convenience-tweaks.title"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        int titleW = font.width(title);
        addRenderableWidget(new StringWidget((width - titleW) / 2, 15, titleW, 9, title, font));

        int colW = 155, gap = 10;
        int left = width / 2 - colW - gap / 2, right = width / 2 + gap / 2;
        int rows = (Tweaks.KEYS.size() + 1) / 2;
        // 24 between rows, less (down to 21, buttons are 20 high) when the rows would run into Done on a short
        // screen: 8 rows at the smallest scaled height (240) end at 203, Done starts at 212
        int rowH = Math.max(21, Math.min(24, (height - 68) / rows));
        // the buttons centred between the title and Done, from 36 down at most
        int top = Math.max(36, (height - rows * rowH - 30) / 2);
        for (int i = 0; i < Tweaks.KEYS.size(); i++) {
            String key = Tweaks.KEYS.get(i);
            int x = i % 2 == 0 ? left : right, y = top + (i / 2) * rowH;
            Component why = Tweaks.unavailable(key);
            boolean on = Tweaks.isOn(key);
            var button = Button.builder(label(key, on), b -> {
                Tweaks.set(key, !Tweaks.isOn(key));
                rebuildWidgets(); // other switches may depend on this one (the Axiom slot on no hotbar wrap)
            }).bounds(x, y, colW, 20).tooltip(Tooltip.create(tooltip(key, why))).build();
            button.active = why == null;
            addRenderableWidget(button);
        }
        addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, b -> onClose())
                .bounds(width / 2 - 100, Math.min(height - 28, top + rows * rowH + 8), 200, 20).build());
    }

    private static Component label(String key, boolean on) {
        return CommonComponents.optionNameValue(Component.translatable("convenience-tweaks.option." + key),
                on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF);
    }

    private static Component tooltip(String key, Component why) {
        MutableComponent text = Component.translatable("convenience-tweaks.option." + key + ".tooltip");
        if (why != null) text = text.append("\n\n").append(why);
        return text;
    }

    @Override
    public void onClose() {
        ScreenCompat.show(parent);
    }
}
