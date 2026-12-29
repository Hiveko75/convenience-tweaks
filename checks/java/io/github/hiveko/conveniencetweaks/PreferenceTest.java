package io.github.hiveko.conveniencetweaks;

import java.io.StringReader;
import java.nio.file.Files;
import java.util.ArrayList;
import java.util.Properties;
import java.util.function.Consumer;

import com.mojang.serialization.Lifecycle;
import io.github.hiveko.conveniencetweaks.mixin.chat.ChatHistoryMixin;
import io.github.hiveko.conveniencetweaks.mixin.experimental.ExperimentalPacksWarningMixin;
import io.github.hiveko.conveniencetweaks.mixin.experimental.ExperimentalWorldWarningMixin;
import io.github.hiveko.conveniencetweaks.mixin.screenshot.SilentScreenshotsMixin;
import net.minecraft.client.KeyMapping;
import net.minecraft.network.chat.Component;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PreferenceTest extends ClientFixture {
    @Test
    void specialCharactersRoundTripAndAnExternalEditWins() throws Exception {
        Properties data = new Properties();
        String key = "a= #!:b\\c\t";
        String value = " leading\n\r\t\f\\end";
        data.load(new StringReader(TweaksSettings.line(key, value)));
        assertEquals(value, data.getProperty(key));
        var path = TweaksSettings.file();
        String original = Files.readString(path);
        String other = original + "external=1\n";
        Files.writeString(path, other);
        var failure = assertThrows(java.lang.reflect.InvocationTargetException.class,
                () -> call(TweaksSettings.class, "write", path, data, original));
        assertInstanceOf(java.io.IOException.class, failure.getCause());
        assertEquals(other, Files.readString(path));
        set(TweaksSettings.class, "initialized", false);
        assertEquals("1", TweaksSettings.get("external", ""));
        TweaksSettings.set(key, null);
        assertEquals("", TweaksSettings.get(key, "absent"));
    }

    @Test
    void retryAfterAnInaccessibleConfigurationDirectory() throws Exception {
        var blocked = Files.writeString(config.resolve("ordinary-file"), "keep");
        when(loader.getConfigDir()).thenReturn(blocked);
        try {
            TweaksSettings.set("temporary", "first");
            assertEquals("first", TweaksSettings.get("temporary", ""));
            assertEquals("keep", Files.readString(blocked));
            when(loader.getConfigDir()).thenReturn(config.resolve("alternate"));
            Files.createDirectories(TweaksSettings.file());
            TweaksSettings.set("temporary", "second");
            assertTrue(Files.isDirectory(TweaksSettings.file()));
        } finally {
            when(loader.getConfigDir()).thenReturn(config);
            Tweaks.reload();
        }
        assertTrue(Files.readString(TweaksSettings.file()).contains("temporary=second"));
    }

    @Test
    void hotbarLabelsRespectPixelsAndUnicodeBoundaries() throws Exception {
        var key = mock(KeyMapping.class);
        Class<?> labels = HotbarKeyLabels.class;
        assertFalse(HotbarKeyLabels.right());
        TweaksSettings.set(Tweaks.KEY_OVERLAY, "top_right");
        Tweaks.reload();
        assertTrue(HotbarKeyLabels.right());
        assertEquals(1, HotbarKeyLabels.x(182, 0, 5, false));
        assertEquals(176, HotbarKeyLabels.x(182, 8, 5, true));
        assertEquals(79, HotbarKeyLabels.y(100));
        assertEquals("LSH", call(labels, "make", key, "key.keyboard.left.shift"));
        assertEquals("4", call(labels, "make", key, "key.keyboard.keypad.4"));
        assertEquals("M5", call(labels, "make", key, "key.mouse.5"));
        when(key.getTranslatedKeyMessage()).thenReturn(Component.literal("a\ud83d\udc1dbcd"), Component.literal(" x "));
        assertEquals("A\ud83d\udc1dB", call(labels, "make", key, "key.mouse.5a"));
        assertEquals("X", call(labels, "make", key, "key.mouse."));
    }

    @Test
    void chatLimitsAreNeverReducedAndScreenshotWrappingCanBeDisabled() throws Exception {
        var type = ChatHistoryMixin.class;
        var chat = mock(type, CALLS_REAL_METHODS);
        String limit = "convenienceTweaks$chatHistoryLimit";
        assertEquals(Tweaks.CHAT_HISTORY_LINES, invoke(type, chat, limit, 10));
        assertEquals(Integer.MAX_VALUE, invoke(type, chat, limit, Integer.MAX_VALUE));
        Tweaks.set(Tweaks.LONGER_CHAT_HISTORY, false);
        assertEquals(10, invoke(type, chat, limit, 10));
        Consumer<Component> sink = new ArrayList<Component>()::add;
        String screenshot = "convenienceTweaks$silentScreenshot";
        assertNotSame(sink, call(SilentScreenshotsMixin.class, screenshot, sink));
        Tweaks.set(Tweaks.SILENT_SCREENSHOTS, false);
        assertSame(sink, call(SilentScreenshotsMixin.class, screenshot, sink));
    }

    @Test
    void experimentalWarningsRespectOptOutDuringBothCreationAndOpening() throws Exception {
        var type = ExperimentalWorldWarningMixin.class;
        var world = mock(type, CALLS_REAL_METHODS);
        var packs = mock(ExperimentalPacksWarningMixin.class, CALLS_REAL_METHODS);
        Lifecycle original = Lifecycle.experimental();
        for (boolean suppress : new boolean[]{true, false}) {
            Tweaks.set(Tweaks.NO_EXPERIMENTAL_WARNINGS, suppress);
            Lifecycle expected = suppress ? Lifecycle.stable() : original;
            assertSame(expected, call(type, "convenienceTweaks$stableOnCreate", original));
            assertSame(expected, invoke(type, world, "convenienceTweaks$stableOnOpen", original));
            assertEquals(!suppress, invoke(ExperimentalPacksWarningMixin.class, packs,
                    "convenienceTweaks$noConfirmation", true));
            assertEquals(false, invoke(ExperimentalPacksWarningMixin.class, packs,
                    "convenienceTweaks$noConfirmation", false));
        }
    }

    @Test
    void conflictsApplyToBothRecipeAdaptersAndLeaveOtherMixinsAlone() {
        var plugin = new MixinPlugin();
        String root = "io.github.hiveko.conveniencetweaks.mixin";
        plugin.onLoad(root);
        assertTrue(plugin.getMixins().isEmpty());
        assertNull(plugin.getRefMapperConfig());
        java.util.Set<String> targets = new java.util.HashSet<>(java.util.Set.of("recipe"));
        plugin.acceptTargets(targets, java.util.Set.of("input"));
        assertEquals(java.util.Set.of("recipe"), targets);
        try (var conflicts = mockStatic(Overlaps.class)) {
            conflicts.when(() -> Overlaps.installed(Overlaps.SEARCHES)).thenReturn("owner");
            conflicts.when(() -> Overlaps.installed(Overlaps.HIDE_NAMES)).thenReturn("hide");
            for (String part : java.util.List.of("Memory", "264", "121", "")) {
                assertFalse(plugin.shouldApplyMixin("recipe", root + ".clienttweaks.RecipeSearch" + part + "Mixin"));
            }
            assertTrue(plugin.shouldApplyMixin("names", root + ".nametags.NameTagShowMixin"));
            assertTrue(plugin.shouldApplyMixin("armor", root + ".armorbars.ArmorBarsMixin"));
        }
    }

}
