package io.github.hiveko.conveniencetweaks.screen;

import java.util.ArrayList;
import java.util.List;

import io.github.hiveko.conveniencetweaks.Overlaps;
import io.github.hiveko.conveniencetweaks.ScreenCompat;
import io.github.hiveko.conveniencetweaks.GameCompat;
import io.github.hiveko.conveniencetweaks.Tweaks;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsSubScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

/**
 * The settings screen, built on the game's own options screen (the one Video Settings uses): a title, the switches in
 * four groups with a heading each, two columns, a list that scrolls when the window is short, and Done. Each button's
 * tooltip says what the switch does. A change is written to the settings file and used at once. A switch whose tweak
 * cannot work here is greyed out with the reason ({@link Tweaks#unavailable}). Opened from Mod Menu's Configure
 * button ({@link ModMenuEntry}). Only the game's own widgets are used, so the screen follows resource packs.
 */
public class TweaksScreen extends OptionsSubScreen {
    /** The buttons are as wide as on the old screen (the game's own are 150), so the longer labels still fit. */
    private static final int BUTTON_WIDTH = 155;

    /** The groups, each a heading key and its switches in screen order. */
    private static final List<Group> GROUPS = List.of(
            new Group("hotbar", List.of(Tweaks.KEY_OVERLAY, Tweaks.NEW_ITEM_MARKS, Tweaks.ITEM_HIGHLIGHTS,
                    Tweaks.KEEP_SEARCHES,
                    Tweaks.HOTBAR_SCROLL, Tweaks.GHOST_INGREDIENT_RECIPES, Tweaks.ELYTRA_SWAP, Tweaks.PVP_MODE,
                    Tweaks.ENCHANTMENT_ORDER)),
            new Group("world", List.of(Tweaks.DOUBLE_DOORS, Tweaks.OPEN_BEHIND_SIGNS,
                    Tweaks.HIT_THROUGH_PLANTS, Tweaks.STRIP_LOGS_ONLY_WITH_SHIFT,
                    Tweaks.KEEP_FLYING_ON_GROUND, Tweaks.FLY_SPEED_SCROLL, Tweaks.WALK_SPEED_SCROLL,
                    Tweaks.SEE_IN_THE_DARK, Tweaks.NO_ENDERMAN_GRIEF)),
            new Group("ghast", List.of(Tweaks.GHAST_CONTROLS, Tweaks.GHAST_BOOST, Tweaks.GHAST_PARK),
                    GameCompat.HAPPY_GHAST),
            new Group("screen", List.of(Tweaks.LOCATOR_ON_XP_BAR, Tweaks.LOCATOR_MARKERS, Tweaks.ARMOR_BARS,
                    Tweaks.SILENT_SCREENSHOTS)),
            new Group("chat", List.of(Tweaks.LONGER_CHAT_HISTORY, Tweaks.LONGER_COMMAND_HISTORY, Tweaks.STATS_SEARCH,
                    Tweaks.NO_EXPERIMENTAL_WARNINGS, Tweaks.COMMANDS_IN_HARDCORE,
                    Tweaks.BACKUP_BEFORE_UPGRADE)));

    private record Group(String name, List<String> keys, boolean visible) {
        Group(String name, List<String> keys) {
            this(name, keys, true);
        }
    }

    public TweaksScreen(Screen parent) {
        super(parent, Minecraft.getInstance().options, Component.translatable("convenience-tweaks.title"));
    }

    @Override
    protected void addOptions() {
        for (Group group : GROUPS) {
            if (!group.visible()) continue;
            ScreenCompat.addHeader(list, Component.translatable("convenience-tweaks.group." + group.name()), font);
            List<AbstractWidget> buttons = new ArrayList<>();
            for (String key : group.keys()) buttons.add(button(key));
            list.addSmall(buttons);
        }
    }

    private static Button button(String key) {
        Component why = Tweaks.unavailable(key);
        Button button = Button.builder(label(key), b -> {
            if (Tweaks.isChoice(key)) Tweaks.cycle(key);
            else Tweaks.set(key, !Tweaks.isOn(key));
            b.setMessage(label(key));
        }).width(BUTTON_WIDTH).tooltip(Tooltip.create(tooltip(key, why))).build();
        button.active = why == null;
        return button;
    }

    private static Component label(String key) {
        boolean on = Tweaks.isOn(key);
        // a button that names what the tweak removes shows OFF while the tweak is on
        if (Tweaks.SHOWN_INVERTED.contains(key)) on = !on;
        Component value = on ? CommonComponents.OPTION_ON : CommonComponents.OPTION_OFF;
        // a setting with several values shows its value's name, "off" as the game's own OFF
        if (Tweaks.GHAST_BOOST.equals(key)) {
            // 3.0 shows as 3×; a hand-written 2.5 stays 2.5×
            double boost = Tweaks.happyGhastBoost();
            value = Component.literal(
                    (boost == Math.rint(boost) ? Integer.toString((int) boost) : Double.toString(boost)) + "×");
        } else if (Tweaks.isChoice(key) && !"off".equals(Tweaks.value(key))) {
            value = Component.translatable("convenience-tweaks.value." + Tweaks.value(key));
        }
        String label = Tweaks.LONGER_COMMAND_HISTORY.equals(key) && Overlaps.installed(Overlaps.COMMAND_LIMIT) != null
                ? "filter_login_commands" : key;
        return CommonComponents.optionNameValue(Component.translatable("convenience-tweaks.option." + label), value);
    }

    private static Component tooltip(String key, Component why) {
        if (Tweaks.LONGER_COMMAND_HISTORY.equals(key)) {
            String owner = Overlaps.installedName(Overlaps.COMMAND_LIMIT);
            if (owner != null) {
                return Component.translatable("convenience-tweaks.option.filter_login_commands.tooltip", owner);
            }
        }
        MutableComponent text = Component.translatable("convenience-tweaks.option." + key + ".tooltip");
        if (why != null) return text.append("\n\n").append(why);
        if (Tweaks.KEEP_SEARCHES.equals(key)) {
            String creative = Overlaps.installedName(Overlaps.CREATIVE_SEARCH);
            String recipe = Overlaps.installedName(Overlaps.RECIPE_SEARCH);
            if (creative != null) {
                text.append("\n").append(Component.translatable("convenience-tweaks.search.creative", creative));
            }
            if (recipe != null) {
                text.append("\n").append(Component.translatable("convenience-tweaks.search.recipe", recipe));
            }
        }
        return text;
    }
}
