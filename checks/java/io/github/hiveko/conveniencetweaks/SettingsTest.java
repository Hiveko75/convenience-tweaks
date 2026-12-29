package io.github.hiveko.conveniencetweaks;

import java.util.List;
import net.minecraft.world.inventory.RecipeBookType;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class SettingsTest extends ClientFixture {
    @Test
    void switchesRoundTripIndependentlyAndPreserveStoredState() {
        for (String key : Tweaks.KEYS) {
            if (Tweaks.isChoice(key)) continue;
            boolean original = Tweaks.isOn(key);
            assertEquals(Tweaks.defaultValue(key), Tweaks.value(key),key);
            Tweaks.cycle(key);
            assertEquals(!original,Tweaks.isOn(key),key);
            Tweaks.reload();
            assertEquals(!original,Tweaks.isOn(key),key);
            Tweaks.set(key, original);
        }
        assertFalse(Tweaks.isOn("unknown"));
        assertTrue(Tweaks.keepUnusedOptions());
        for (String key : Tweaks.STATES) {
            Tweaks.set(key,true);
            assertTrue(Tweaks.isOn(key),key);
            Tweaks.set(key,false);
            assertFalse(Tweaks.isOn(key),key);
        }
    }

    @Test
    void choicesCycleThroughDocumentedValues() {
        cycle(Tweaks.KEY_OVERLAY, "top_right", "off", "top_left");
        cycle(Tweaks.GHAST_BOOST, "4.0", "5.0", "1.0", "2.0", "3.0");
        cycle(Tweaks.LOCATOR_MARKERS, "off", "compasses", "compasses_and_raids");
        cycle(Tweaks.HOTBAR_SCROLL, "off", "hotbar");
        when(loader.isModLoaded("axiom")).thenReturn(true);
        cycle(Tweaks.HOTBAR_SCROLL, "axiom", "off", "hotbar");
        TweaksSettings.set(Tweaks.KEY_OVERLAY, "false");
        TweaksSettings.set(Tweaks.LOCATOR_MARKERS, "false");
        for (String invalid : List.of("nan!", "Infinity", "NaN")) {
            TweaksSettings.set(Tweaks.GHAST_BOOST, invalid);
            Tweaks.reload();
            assertEquals(3.0,Tweaks.happyGhastBoost());
        }
        assertEquals("off",Tweaks.keyOverlay());
        assertEquals("off",Tweaks.locatorMarkers());
    }

    private static void cycle(String key,String... values) {
        assertTrue(Tweaks.isChoice(key));
        for (String expected : values) {
            Tweaks.cycle(key);
            assertEquals(expected,Tweaks.value(key));
        }
    }

    @Test
    void forgettingSearchesClearsBothCaches() {
        Tweaks.setCreativeSearch(null);
        assertEquals("",Tweaks.creativeSearch());
        Tweaks.setCreativeSearch("stone");
        Tweaks.RECIPE_SEARCHES.put(RecipeBookType.values()[0],"oak");
        Tweaks.reload();
        assertEquals("stone",Tweaks.creativeSearch());
        Tweaks.set(Tweaks.KEEP_SEARCHES,false);
        assertEquals("",Tweaks.creativeSearch());
        assertTrue(Tweaks.RECIPE_SEARCHES.isEmpty());
    }

    @Test
    void buttonsReflectAvailabilityAndCycleTheirOwnValue() throws Exception {
        Class<?> screen = io.github.hiveko.conveniencetweaks.screen.TweaksScreen.class;
        for (String key : Tweaks.KEYS) {
            var button = (net.minecraft.client.gui.components.Button) call(screen,"button",key);
            assertEquals(Tweaks.unavailable(key) == null,button.active,key);
            assertEquals(155,button.getWidth());
        }
        var boost = (net.minecraft.client.gui.components.Button) call(screen,"button",Tweaks.GHAST_BOOST);
        boost.onPress(null);
        assertEquals(4,Tweaks.happyGhastBoost());
        assertTrue(boost.getMessage().toString().contains("4"));
        TweaksSettings.set(Tweaks.GHAST_BOOST,"2.5");
        Tweaks.reload();
        assertTrue(call(screen,"label",Tweaks.GHAST_BOOST).toString().contains("2.5"));
    }


    @Test
    void settingsScreenBuildsEveryGroupAndButtonChangesPersist() throws Exception {
        var list = mock(net.minecraft.client.gui.components.OptionsList.class);
        var screen = new io.github.hiveko.conveniencetweaks.screen.TweaksScreen(null);
        field(net.minecraft.client.gui.screens.options.OptionsSubScreen.class, "list").set(screen, list);
        invoke(screen.getClass(), screen, "addOptions");
        verify(list, times(5)).addHeader(any());
        verify(list, times(5)).addSmall(anyList());
        var button = (net.minecraft.client.gui.components.Button) call(screen.getClass(), "button", Tweaks.DOUBLE_DOORS);
        assertTrue(Tweaks.doubleDoors());
        button.onPress(null);
        Tweaks.reload();
        assertFalse(Tweaks.doubleDoors());
        button.onPress(null);
        assertTrue(Tweaks.doubleDoors());
    }


    @Test
    void choicesExposeTheirOffValuesAndConflictsExplainDisabledButtons() throws Exception {
        set(Tweaks.class, "loaded", false);
        assertTrue(Tweaks.keepSearches());
        assertFalse(Tweaks.isLoginCommand(null));
        assertFalse(Tweaks.isLoginCommand("login"));
        TweaksSettings.set(Tweaks.KEY_OVERLAY, "off");
        TweaksSettings.set(Tweaks.LOCATOR_MARKERS, "off");
        TweaksSettings.set(Tweaks.GHAST_BOOST, "1.0");
        Tweaks.reload();
        for (String key : List.of(Tweaks.KEY_OVERLAY, Tweaks.LOCATOR_MARKERS, Tweaks.GHAST_BOOST)) {
            assertFalse(Tweaks.isOn(key));
            assertNotNull(call(io.github.hiveko.conveniencetweaks.screen.TweaksScreen.class, "label", key));
        }
        try (var conflicts = mockStatic(Overlaps.class)) {
            conflicts.when(() -> Overlaps.installedName(Tweaks.DOUBLE_DOORS)).thenReturn("Other Doors");
            var button = (net.minecraft.client.gui.components.Button) call(
                    io.github.hiveko.conveniencetweaks.screen.TweaksScreen.class, "button", Tweaks.DOUBLE_DOORS);
            assertFalse(button.active);
            assertTrue(Tweaks.unavailable(Tweaks.DOUBLE_DOORS).toString().contains("Other Doors"));
            assertTrue(Tweaks.doubleDoors());
        }
    }

}
