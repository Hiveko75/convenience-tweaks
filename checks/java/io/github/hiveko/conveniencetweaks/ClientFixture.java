package io.github.hiveko.conveniencetweaks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Path;
import java.util.Arrays;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;

import static org.mockito.Mockito.*;

abstract class ClientFixture {
    @TempDir Path config;
    FabricLoader loader;
    Minecraft mc;
    LocalPlayer player;
    private MockedStatic<FabricLoader> fabric;
    private MockedStatic<Minecraft> game;

    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @BeforeEach
    void connect() {
        loader = mock(FabricLoader.class);
        when(loader.getConfigDir()).thenReturn(config);
        fabric = mockStatic(FabricLoader.class);
        fabric.when(FabricLoader::getInstance).thenReturn(loader);
        mc = mock(Minecraft.class);
        player = mock(LocalPlayer.class);
        mc.player = player;
        game = mockStatic(Minecraft.class);
        game.when(Minecraft::getInstance).thenReturn(mc);
        Tweaks.reload();
    }

    @AfterEach
    void close() {
        if (game != null) game.close();
        if (fabric != null) fabric.close();
    }

    static Field field(Class<?> type, String key) throws ReflectiveOperationException {
        Field f = type.getDeclaredField(key);
        f.setAccessible(true);
        return f;
    }

    static void set(Class<?> type, String key, Object value) throws ReflectiveOperationException {
        field(type, key).set(null, value);
    }

    static Object get(Class<?> type, String key) throws ReflectiveOperationException {
        return field(type, key).get(null);
    }

    static Object invoke(Class<?> type, Object receiver, String name, Object... args) throws ReflectiveOperationException {
        Method method = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().equals(name) && m.getParameterCount() == args.length)
                .findFirst().orElseThrow();
        method.setAccessible(true);
        return method.invoke(receiver, args);
    }

    static Object call(Class<?> type, String name, Object... args) throws ReflectiveOperationException {
        return invoke(type, null, name, args);
    }

    static ItemStack stack(int count) {
        ItemStack stack = mock(ItemStack.class);
        when(stack.getCount()).thenReturn(count);
        when(stack.isEmpty()).thenReturn(count == 0);
        when(stack.copy()).thenReturn(stack);
        return stack;
    }
}
