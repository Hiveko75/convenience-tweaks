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
        // On short screens (below 260; the automatic GUI scale gives 240 to 259 on some common resolutions) the title
        // and the first row move up, and the rows close up from 24 to as little as 21 (buttons are 20 high). With an odd
        // number of switches, Done takes the free place right of the last switch when it would not fit below the rows:
        // 10 rows at the smallest height, 240, run from 22 to 231.
        boolean shortScreen = height < 260;
        int titleW = font.width(title);
        addRenderableWidget(new StringWidget((width - titleW) / 2, shortScreen ? 8 : 15, titleW, 9, title, font));

        int colW = 155, gap = 10;
        int left = width / 2 - colW - gap / 2, right = width / 2 + gap / 2;
        int rows = (Tweaks.KEYS.size() + 1) / 2;
        int minTop = shortScreen ? 22 : 36;
        int rowH = Math.max(21, Math.min(24, (height - minTop - 32) / rows));
        // the buttons centred between the title and Done, from minTop down at most
        int top = Math.max(minTop, (height - rows * rowH - 30) / 2);
        for (int i = 0; i < Tweaks.KEYS.size(); i++) {
            String key = Tweaks.KEYS.get(i);
            int x = i % 2 == 0 ? left : right, y = top + (i / 2) * rowH;
            Component why = Tweaks.unavailable(key);
            boolean on = Tweaks.isOn(key);
            var button = Button.builder(label(key, on), b -> {
                if (Tweaks.isChoice(key)) Tweaks.cycle(key);
                else Tweaks.set(key, !Tweaks.isOn(key));
                rebuildWidgets(); // other switches may depend on this one (the Axiom slot on no hotbar wrap)
            }).bounds(x, y, colW, 20).tooltip(Tooltip.create(tooltip(key, why))).build();
            button.active = why == null;
            addRenderableWidget(button);
        }
        int doneY = Math.min(height - 26, top + rows * rowH + 6);
        var done = Button.builder(CommonComponents.GUI_DONE, b -> onClose());
        if (doneY < top + rows * rowH + 2 && Tweaks.KEYS.size() % 2 == 1) {
            done.bounds(right, top + (rows - 1) * rowH, colW, 20); // beside the last switch
        } else {
            done.bounds(width / 2 - 100, doneY, 200, 20);
        }
        addRenderableWidget(done.build());
    }

    private static Component label(String key, boolean on) {
        Component value = on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        // a setting with several values shows its value's name, "off" as the game's own OFF
        if (Tweaks.isChoice(key) && on) value = Component.translatable("convenience-tweaks.value." + Tweaks.value(key));
        return CommonComponents.optionNameValue(Component.translatable("convenience-tweaks.option." + key), value);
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
