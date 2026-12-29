package io.github.hiveko.conveniencetweaks;

import java.util.List;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.sounds.MusicManager;
import net.minecraft.sounds.Music;
import net.minecraft.world.inventory.RecipeBookType;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class BindingTest extends ClientFixture {
    @AfterEach
    void clearMappings() throws Exception {
        for (String name : List.of("all", "hideNameTags", "ownNameTag", "elytraSwap",
                "seeInTheDark", "openBehind", "ghostBack", "nextTrack")) set(KeyBinds.class, name, null);
        FlySpeed.setKey(null);
        WalkSpeed.setKey(null);
        Tweaks.RECIPE_SEARCHES.clear();
    }

    @Test
    void onePressTogglesOnceEvenWithRepeats() throws Exception {
        clearMappings();
        KeyBinds.tick(mc);
        Tweaks.set(Tweaks.SEE_IN_THE_DARK, true);
        boolean before = Tweaks.isOn(Tweaks.ELYTRA_SWAP);
        MusicManager manager = mock(MusicManager.class);
        Music music = mock(Music.class);
        when(mc.getMusicManager()).thenReturn(manager);
        when(mc.getSituationalMusic()).thenReturn(music, (Music) null);
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.key(anyString(), anyInt())).thenAnswer(i -> mock(KeyMapping.class));
            List<KeyMapping> keys = KeyBinds.mappings();
            assertSame(keys, KeyBinds.mappings());
            assertTrue(keys.contains(KeyBinds.ghostBack()));
            KeyMapping swap = (KeyMapping) get(KeyBinds.class, "elytraSwap");
            KeyMapping next = (KeyMapping) get(KeyBinds.class, "nextTrack");
            when(swap.consumeClick()).thenReturn(true, true, false);
            when(next.consumeClick()).thenReturn(true, false, true, false);
            KeyBinds.tick(mc);
            KeyBinds.tick(mc);
            assertNotEquals(before, Tweaks.isOn(Tweaks.ELYTRA_SWAP));
            verify(manager, times(2)).stopPlaying();
            verify(manager).startPlaying(music);
        }
    }

    @Test
    void sharedKeyRespectsUnboundState() throws Exception {
        KeyMapping a = mock(KeyMapping.class);
        KeyMapping b = mock(KeyMapping.class);
        set(KeyBinds.class, "all", List.of(a,b));
        when(b.same(a)).thenReturn(true);
        assertFalse(KeyBinds.down(a));
        when(b.isDown()).thenReturn(true);
        assertTrue(KeyBinds.down(a));
        when(a.isUnbound()).thenReturn(true);
        assertFalse(KeyBinds.down(a));
    }

    @Test
    void recipeBookRestoresOnlyChangedTextForTheSameMenu() {
        EditBox box = mock(EditBox.class);
        RecipeBookType type = RecipeBookType.values()[0];
        when(box.getValue()).thenReturn("oak", "oak", "");
        RecipeSearch.save(type, box);
        assertFalse(RecipeSearch.restore(type, box));
        assertTrue(RecipeSearch.restore(type, box));
        verify(box).setValue("oak");
        assertFalse(RecipeSearch.restore(null, box));
        assertFalse(RecipeSearch.restore(type, null));
        assertFalse(RecipeSearch.restore(RecipeBookType.values()[1], box));
    }
    @Test
    void keyRegistrationIsIdempotent() throws Exception {
        Class<?> type = io.github.hiveko.conveniencetweaks.mixin.keys.OptionsKeysMixin.class;
        Object options = mock(type,CALLS_REAL_METHODS);
        java.lang.reflect.Method append = type.getDeclaredMethod("convenienceTweaks$addKeys", org.spongepowered.asm.mixin.injection.callback.CallbackInfo.class);
        append.setAccessible(true);
        java.lang.reflect.Field bindings = type.getField("keyMappings");
        var old = mock(net.minecraft.client.KeyMapping.class);
        var extra = mock(net.minecraft.client.KeyMapping.class);
        bindings.set(options,new net.minecraft.client.KeyMapping[]{old});
        try (var keys = mockStatic(KeyBinds.class)) {
            keys.when(KeyBinds::mappings).thenReturn(List.of(old,extra));
            append.invoke(options,new Object[]{null});
            Object first = bindings.get(options);
            assertArrayEquals(new Object[]{old,extra},(Object[]) first);
            append.invoke(options,new Object[]{null});
            assertSame(first,bindings.get(options));
        }
    }


    @Test
    void keyCategoryIsReusable() {
        int none = com.mojang.blaze3d.platform.InputConstants.UNKNOWN.getValue();
        var key = GameCompat.key("key.convenience-tweaks.test_one",none);
        assertTrue(key.isUnbound());
        assertNotSame(key,GameCompat.key("key.convenience-tweaks.test_two",none));
    }

    @Test
    void clearRecipeSearchOnlyForVisibleHoveredBoxAndNonSpectator() {
        var box = mock(EditBox.class);
        int right = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;
        assertFalse(RecipeSearch.clear(box, right + 1, 1, 2, () -> true));
        assertFalse(RecipeSearch.clear(box, right, 1, 2, () -> false));
        assertFalse(RecipeSearch.clear(null, right, 1, 2, () -> true));
        assertFalse(RecipeSearch.clear(box, right, 1, 2, () -> true));
        when(box.isVisible()).thenReturn(true);
        assertFalse(RecipeSearch.clear(box, right, 1, 2, () -> true));
        when(box.isMouseOver(1, 2)).thenReturn(true);
        when(player.isSpectator()).thenReturn(true, false);
        assertFalse(RecipeSearch.clear(box, right, 1, 2, () -> true));
        assertTrue(RecipeSearch.clear(box, right, 1, 2, () -> true));
        mc.player = null;
        assertFalse(RecipeSearch.clear(box, right, 1, 2, () -> true));
        verify(box).setValue("");
    }


    @Test
    void deferredFeaturesHaveNoDuplicateControlsAndKeepTheSavedSwitch() throws Exception {
        clearMappings();
        Tweaks.set(Tweaks.ELYTRA_SWAP, true);
        try (var conflicts = mockStatic(Overlaps.class); var compat = mockStatic(GameCompat.class)) {
            conflicts.when(() -> Overlaps.installed(anyString())).thenReturn("owner");
            compat.when(() -> GameCompat.key(anyString(), anyInt())).thenAnswer(i -> mock(KeyMapping.class));
            var keys = KeyBinds.mappings();
            for (String name : List.of("nextTrack", "elytraSwap", "openBehind", "seeInTheDark")) {
                assertNull(get(KeyBinds.class, name), name);
            }
            assertNull(get(FlySpeed.class, "key"));
            assertNull(get(WalkSpeed.class, "key"));
            assertTrue(keys.contains(KeyBinds.ghostBack()));
            KeyBinds.tick(mc);
            mc.player = null;
            KeyBinds.tick(mc);
            assertTrue(Tweaks.elytraSwap());
        }
    }

    @Test
    void nightVisionRequiresBothASwitchAndAPress() throws Exception {
        clearMappings();
        try (var compat = mockStatic(GameCompat.class)) {
            compat.when(() -> GameCompat.key(anyString(), anyInt())).thenAnswer(i -> mock(KeyMapping.class));
            KeyBinds.mappings();
            var toggle = (KeyMapping) get(KeyBinds.class, "seeInTheDark");
            when(toggle.consumeClick()).thenReturn(true, false, true, false, true, false);
            KeyBinds.tick(mc);
            assertFalse(SeeInTheDark.activeFor(player));
            Tweaks.set(Tweaks.SEE_IN_THE_DARK, true);
            KeyBinds.tick(mc);
            assertTrue(SeeInTheDark.activeFor(player));
            assertFalse(SeeInTheDark.activeFor(null));
            KeyBinds.tick(mc);
            assertFalse(SeeInTheDark.activeFor(player));
        }
    }


    @Test
    void tabTransitionsDoNotSaveWhenTheSearchWidgetIsMissingOrDisabled() throws Exception {
        var type = io.github.hiveko.conveniencetweaks.mixin.clienttweaks.CreativeSearchKeepMixin.class;
        var screen = mock(type, CALLS_REAL_METHODS);
        var tab = mock(net.minecraft.world.item.CreativeModeTab.class);
        when(tab.getType()).thenReturn(net.minecraft.world.item.CreativeModeTab.Type.SEARCH);
        String restore = "convenienceTweaks$restore";
        String save = "convenienceTweaks$save";
        Tweaks.setCreativeSearch("stone");
        invoke(type, screen, restore, null, null);
        invoke(type, screen, restore, tab, null);
        invoke(type, screen, save, (Object) null);
        field(type, "searchBox").set(screen, mock(EditBox.class));
        invoke(type, screen, save, (Object) null);
        assertEquals("stone", Tweaks.creativeSearch());
        Tweaks.set(Tweaks.KEEP_SEARCHES, false);
        invoke(type, screen, restore, tab, null);
        invoke(type, screen, save, (Object) null);
        assertEquals("", Tweaks.creativeSearch());
    }

}
