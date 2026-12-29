package io.github.hiveko.conveniencetweaks;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.MultiPlayerGameMode;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundTakeItemEntityPacket;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class PlatformTest {
    @BeforeAll
    static void bootstrap() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void packetAndOptionsRoundTrip() {
        var pickup = new ClientboundTakeItemEntityPacket(17, 26, 3);
        assertEquals(17, GameCompat.takenItem(pickup));
        assertEquals(26, GameCompat.takenBy(pickup));
        CompoundTag tag = new CompoundTag();
        tag.putString("a", "option:with:colons");
        tag.putString("b", "");
        assertEquals(Map.of("a", "option:with:colons", "b", ""), GameCompat.optionLines(tag));
        assertTrue(GameCompat.currentDataVersion() > 0);
        assertEquals(0, GameCompat.selectedSlot(mock(Inventory.class)));
        assertFalse(GameCompat.isGlider(ItemStack.EMPTY, false));
        assertFalse(GameCompat.isGlider(ItemStack.EMPTY, true));
    }

    @Test
    void pickupAndSwapUseDistinctGameActions() {
        Minecraft client = mock(Minecraft.class);
        client.gameMode = mock(MultiPlayerGameMode.class);
        LocalPlayer player = mock(LocalPlayer.class);
        GameCompat.click(client, player, 7, 19, 0, false);
        GameCompat.click(client, player, 7, 19, 1, true);
        var calls = List.copyOf(mockingDetails(client.gameMode).getInvocations());
        assertEquals(2, calls.size());
        for (int i = 0; i < calls.size(); i++) {
            Object[] args = calls.get(i).getArguments();
            assertEquals(7, args[0]);
            assertEquals(19, args[1]);
            assertEquals(i, args[2]);
            assertEquals(i == 0 ? "PICKUP" : "SWAP", ((Enum<?>) args[3]).name());
            assertSame(player, args[4]);
        }
        assertFalse(GameCompat.canReach(player, BlockPos.ZERO));
        GameCompat.message(player, Component.literal("sample"));
        assertTrue(mockingDetails(player).getInvocations().stream()
                .flatMap(call -> Arrays.stream(call.getArguments())).anyMatch(Component.class::isInstance));
    }

    private static Method callback(Class<?> type, String suffix) {
        Method method = Arrays.stream(type.getDeclaredMethods())
                .filter(m -> m.getName().equals("convenienceTweaks$" + suffix))
                .findFirst().orElseThrow();
        method.setAccessible(true);
        return method;
    }

    private static Class<?> mixin(String name) throws ClassNotFoundException {
        return Class.forName("io.github.hiveko.conveniencetweaks.mixin." + name);
    }

    @Test
    void contextualBarResetsBetweenFrames() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("xpbar.LocatorVisibilityMixin");
        Object bar = mock(type, withSettings().useConstructor().defaultAnswer(CALLS_REAL_METHODS));
        Method reset = callback(type, "resetLocator");
        Method wanted = callback(type, "drawWaypoints");
        Method always = callback(type, "alwaysLocator");
        Method jump = callback(type, "jumpWithLocator");
        Method xp = callback(type, "preferXp");
        FabricLoader loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            try (var tweaks = mockStatic(Tweaks.class)) {
                Field active = type.getDeclaredField("contextualInfoBar");
                active.setAccessible(true);
                Method pair = active.getType().getMethod("of", Object.class, Object.class);
                assertEquals(false, xp.invoke(bar, false));
                assertEquals(true, xp.invoke(bar, true));
                assertEquals(false, always.invoke(bar, false));
                assertEquals(true, jump.invoke(bar, true));
                assertEquals(false, wanted.invoke(bar));
                tweaks.when(Tweaks::locatorOnXpBar).thenReturn(true);
                assertEquals(true, always.invoke(bar, false));
                assertEquals(true, always.invoke(bar, true));
                assertEquals(false, jump.invoke(bar, false));
                assertEquals(false, wanted.invoke(bar));
                var overlay = mixin("xpbar.LocatorOnXpBarMixin").getDeclaredField("convenienceTweaks$locator");
                active.set(bar, pair.invoke(null, "locator", mock(overlay.getType())));
                assertEquals(false, wanted.invoke(bar));
                active.set(bar, pair.invoke(null, "xp", new Object()));
                assertEquals(true, wanted.invoke(bar));
                reset.invoke(bar, new Object[]{null});
                assertEquals(false, wanted.invoke(bar));
                assertEquals(true, xp.invoke(bar, false));
                assertEquals(true, wanted.invoke(bar));
                tweaks.when(Tweaks::locatorOnXpBar).thenReturn(false);
                assertEquals(false, wanted.invoke(bar));
            }
        }
    }

    private static Object graphics(Method hook) {
        return mock(hook.getParameterTypes()[0], RETURNS_DEEP_STUBS);
    }

    private static void draw(Class<?> type, Method hook, Object graphics) throws Exception {
        Object[] args = new Object[hook.getParameterCount()];
        args[0] = graphics;
        hook.invoke(mock(type, CALLS_REAL_METHODS), args);
    }

    private static void setClientField(Minecraft client, String key, Object value) throws Exception {
        Field field = Minecraft.class.getDeclaredField(key);
        field.setAccessible(true);
        field.set(client, value);
    }

    @Test
    void hotbarSkipsEmptyLabelsAndUnmarkedSlots() throws Exception {
        Minecraft client = mock(Minecraft.class);
        Font font = mock(Font.class);
        setClientField(client, "font", font);
        FabricLoader loader = mock(FabricLoader.class);
        Class<?> keys = mixin("keyoverlay.HotbarKeysMixin");
        Class<?> marks = mixin("newitems.NewItemHotbarMixin");
        Method labels = callback(keys, "drawHotbarKeys");
        Method frames = callback(marks, "drawNewItemMarks");
        Object graphics = graphics(labels);
        List<Integer> queried = new ArrayList<>();
        try (var fabric = mockStatic(FabricLoader.class); var game = mockStatic(Minecraft.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            game.when(Minecraft::getInstance).thenReturn(client);
            try (var settings = mockStatic(Tweaks.class); var names = mockStatic(HotbarKeyLabels.class);
                    var items = mockStatic(NewItemMarks.class)) {
                settings.when(Tweaks::keyOverlay).thenReturn("off");
                draw(keys, labels, graphics);
                settings.when(Tweaks::keyOverlay).thenReturn("top_left");
                draw(keys, labels, graphics);
                verifyNoInteractions(font);
                client.player = mock(LocalPlayer.class);
                names.when(() -> HotbarKeyLabels.label(eq(client), anyInt())).thenAnswer(call -> {
                    int slot = call.getArgument(1);
                    queried.add(slot);
                    return slot == 2 ? "R" : "";
                });
                draw(keys, labels, graphics);
                assertEquals(List.of(0, 1, 2, 3, 4, 5, 6, 7, 8), queried);
                verify(font).width("R");
                items.when(() -> NewItemMarks.isMarked(3)).thenReturn(true);
                items.when(() -> NewItemMarks.markedItem(3)).thenReturn(ItemStack.EMPTY);
                draw(marks, frames, graphics);
                assertTrue(mockingDetails(graphics).getInvocations().stream()
                        .anyMatch(call -> call.getMethod().getName().equals("pose")));
            }
        }
    }

    @Test
    void armourBarsKeepVanillaSpacingAndDurabilityColour() throws Exception {
        Minecraft client = mock(Minecraft.class);
        Class<?> type = mixin("armorbars.ArmorBarsMixin");
        Method hook = callback(type,"drawArmorBars");
        Object graphics = graphics(hook);
        try (var game = mockStatic(Minecraft.class); var settings = mockStatic(Tweaks.class)) {
            game.when(Minecraft::getInstance).thenReturn(client);
            settings.when(Tweaks::armorBars).thenReturn(true);
            draw(type,hook,graphics);
            client.player = mock(LocalPlayer.class);
            client.gameMode = mock(MultiPlayerGameMode.class);
            when(client.gameMode.canHurtPlayer()).thenReturn(true);
            ItemStack boots = mock(ItemStack.class);
            when(boots.isDamageableItem()).thenReturn(true);
            when(boots.getBarWidth()).thenReturn(6);
            when(boots.getBarColor()).thenReturn(0x123456);
            when(client.player.getItemBySlot(any())).thenReturn(ItemStack.EMPTY);
            when(client.player.getItemBySlot(net.minecraft.world.entity.EquipmentSlot.FEET)).thenReturn(boots);
            client.player.experienceLevel = 1;
            List<List<Integer>> bars = new ArrayList<>();
            ArmorBars.draw(320,200,(a,b,c,d,e) -> bars.add(List.of(a,b,c,d,e)));
            assertEquals(List.of(List.of(153,161,166,163,0xff000000),List.of(153,161,159,162,0xff123456)),bars);
            draw(type,hook,graphics);
            verify(boots,times(2)).getBarWidth();
        }
    }

    @Test
    void griefAndLightSwitchesPreserveVanillaWhenOff() throws Exception {
        Class<?> grief = mixin("enderman.EndermanGriefMixin");
        Object enderman = mock(grief,CALLS_REAL_METHODS);
        var decision = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean>("canUse",true,true);
        Class<?> light = mixin("seeinthedark." + (hasLightState() ? "LightmapStateMixin" : "LightTextureMixin"));
        Object renderer = mock(light,CALLS_REAL_METHODS);
        Method gamma = callback(light,"brightness");
        Method vision = callback(light,"nightVision");
        try (var settings = mockStatic(Tweaks.class)) {
            callback(grief,"noGrief").invoke(enderman,decision);
            assertFalse(decision.isCancelled());
            assertEquals(0.2F,gamma.invoke(renderer,0.2F));
            settings.when(Tweaks::noEndermanGrief).thenReturn(true);
            settings.when(Tweaks::seeInTheDark).thenReturn(true);
            settings.when(Tweaks::seeingInTheDark).thenReturn(true);
            callback(grief,"noGrief").invoke(enderman,decision);
            assertEquals(false,decision.getReturnValue());
            assertEquals(1F,gamma.invoke(renderer,0.2F));
            assertEquals(1.2F,gamma.invoke(renderer,1.2F));
            if (vision.getParameterCount() == 1) {
                assertEquals(true,vision.invoke(renderer,false));
            } else {
                Class<?> stateType = vision.getParameterTypes()[0];
                Object state = mock(stateType);
                vision.invoke(renderer,state,0F,null);
                assertEquals(1F,stateType.getField("nightVisionEffectIntensity").getFloat(state));
            }
        }
    }

    private static boolean hasLightState() {
        try {
            mixin("seeinthedark.LightmapStateMixin");
            return true;
        } catch (ClassNotFoundException legacy) {
            return false;
        }
    }

    @Test
    void frameClickRedirectsOnlyForLocalPlayersWithATarget() throws Exception {
        Class<?> type = mixin("openbehind.OpenBehindFrameMixin");
        Method frame = callback(type,"frameBehind");
        Object handler = mock(type,CALLS_REAL_METHODS);
        MultiPlayerGameMode mode = mock(MultiPlayerGameMode.class);
        LocalPlayer local = mock(LocalPlayer.class);
        var hand = net.minecraft.world.InteractionHand.MAIN_HAND;
        var hit = mock(net.minecraft.world.phys.BlockHitResult.class);
        var pass = net.minecraft.world.InteractionResult.PASS;
        var success = net.minecraft.world.InteractionResult.SUCCESS;
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.world.InteractionResult> original =
                args -> pass;
        try (var behind = mockStatic(OpenBehind.class)) {
            assertSame(pass,frame.invoke(handler,mode,null,null,null,hand,original));
            assertSame(pass,frame.invoke(handler,mode,local,null,null,hand,original));
            behind.when(() -> OpenBehind.entity(local,hand,null)).thenReturn(hit);
            when(mode.useItemOn(local,hand,hit)).thenReturn(success);
            assertSame(success,frame.invoke(handler,mode,local,null,null,hand,original));
            verify(mode).useItemOn(local,hand,hit);
        }
    }


    @Test
    void highlightsForwardEachItemExactlyOnce() throws Exception {
        Class<?> hotbar = mixin("highlights.HighlightHotbarMixin");
        Class<?> slots = mixin("highlights.HighlightSlotMixin");
        Object window = mock(slots,CALLS_REAL_METHODS);
        Method drawItem = callback(hotbar,"highlightHotbarItem");
        Object graphics = graphics(drawItem);
        List<List<Object>> calls = new ArrayList<>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original = args -> {
            calls.add(Arrays.asList(args));
            return null;
        };
        ItemStack stack = ItemStack.EMPTY;
        FabricLoader loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class); var settings = mockStatic(Tweaks.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            settings.when(Tweaks::itemHighlights).thenReturn(false);
            drawItem.invoke(mock(hotbar,CALLS_REAL_METHODS),graphics,null,stack,4,5,6,original);
            assertEquals(List.of(Arrays.asList(graphics,null,stack,4,5,6)),calls);
            for (String name : List.of("highlightItem","highlightFakeItem")) {
                Method hook = callback(slots,name);
                Object[] args = Arrays.copyOf(new Object[]{graphics,stack,7,8,9,original},hook.getParameterCount());
                hook.invoke(window,args);
            }
            assertEquals(3,calls.size());
            assertEquals(List.of(graphics,stack,7,8,9),calls.get(1));
            assertEquals(calls.get(1),calls.get(2));
        }
    }


    @Test
    void locatorOverlayNeverDrawsTwice() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("xpbar.LocatorOnXpBarMixin");
        Class<?> visibility = Class.forName("io.github.hiveko.conveniencetweaks.LocatorVisibility");
        Object bar = mock(type,withSettings().extraInterfaces(visibility));
        Method wanted = visibility.getMethod("convenienceTweaks$drawWaypoints");
        when(wanted.invoke(bar)).thenReturn(false,true);
        Method draw = callback(type,"drawLocator");
        Object[] args = new Object[draw.getParameterCount()];
        args[0] = graphics(draw);
        Field overlay = type.getDeclaredField("convenienceTweaks$locator");
        overlay.setAccessible(true);
        Object locator = mock(overlay.getType());
        overlay.set(bar,locator);
        draw.invoke(bar,args);
        verifyNoInteractions(locator);
        draw.invoke(bar,args);
        var calls = mockingDetails(locator).getInvocations();
        assertEquals(1,calls.size());
        assertSame(args[0],calls.iterator().next().getArgument(0));
    }

    @Test
    void nonMarkerSpritesRetainVanillaDrawing() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("locatorheads.LocatorHeadsMixin");
        Object layer = mock(type,CALLS_REAL_METHODS);
        Method head = callback(type,"head");
        Object graphics = graphics(head);
        List<List<Object>> calls = new ArrayList<>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original = args -> {
            calls.add(Arrays.asList(args));
            return null;
        };
        head.invoke(layer,graphics,null,null,1,2,8,9,3,original,null);
        head.invoke(layer,graphics,null,null,1,2,9,8,3,original,null);
        assertEquals(List.of(Arrays.asList(graphics,null,null,1,2,8,9,3),
                Arrays.asList(graphics,null,null,1,2,9,8,3)),calls);
    }


    @Test
    void recipeBookCallbacksRestoreAndSavePerMenu() throws Exception {
        Class<?> type;
        try {
            type = mixin("clienttweaks.RecipeSearch264Mixin");
        } catch (ClassNotFoundException legacy) {
            type = mixin(GameCompat.LOCATOR_BAR ? "clienttweaks.RecipeSearchMixin"
                    : "clienttweaks.RecipeSearch121Mixin");
        }
        Object book = mock(type,CALLS_REAL_METHODS);
        Class<?> memory = mixin("clienttweaks.RecipeSearchMemoryMixin");
        var state = (RecipeSearch.Book) mock(memory, withSettings().extraInterfaces(RecipeSearch.Book.class));
        Method restore = callback(memory,"restore");
        Method save = callback(memory,"save");
        Field menu = type.getDeclaredField("menu");
        menu.setAccessible(true);
        var inventory = mock(net.minecraft.world.inventory.RecipeBookMenu.class);
        var kind = net.minecraft.world.inventory.RecipeBookType.values()[0];
        when(inventory.getRecipeBookType()).thenReturn(kind);
        Field box = memory.getDeclaredField("searchBox");
        box.setAccessible(true);
        var search = mock(net.minecraft.client.gui.components.EditBox.class);
        when(search.getValue()).thenReturn("oak");
        try (var settings = mockStatic(Tweaks.class)) {
            settings.when(Tweaks::keepRecipeSearches).thenReturn(true);
            restore.invoke(state,new Object[]{null});
            menu.set(book,inventory);
            assertEquals(kind, ((RecipeSearch.Book) book).convenienceTweaks$type());
            when(state.convenienceTweaks$type()).thenReturn(kind);
            box.set(state,search);
            save.invoke(state,new Object[save.getParameterCount()]);
            assertEquals("oak",Tweaks.RECIPE_SEARCHES.get(kind));
            restore.invoke(state,new Object[]{null});
            verify(search,never()).setValue(anyString());
            when(search.getValue()).thenReturn("");
            restore.invoke(state, new Object[]{null});
            verify(search).setValue("oak");
            verify(state).convenienceTweaks$refresh();
            Method clear = callback(type,"rightClickClears");
            var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean>("mouseClicked",true);
            if (clear.getParameterCount() == 4) clear.invoke(book,0D,0D,1,result);
            else clear.invoke(book,null,false,result);
            assertFalse(result.isCancelled());
        } finally {
            Tweaks.RECIPE_SEARCHES.clear();
        }
    }

    @Test
    void screenshotsOnlySuppressSuccessAndScheduleTheClick() {
        Minecraft client = mock(Minecraft.class);
        List<Component> messages = new ArrayList<>();
        try (var game = mockStatic(Minecraft.class)) {
            game.when(Minecraft::getInstance).thenReturn(client);
            var sink = SilentScreenshots.wrap(messages::add);
            Component failed = Component.translatable("screenshot.failure");
            Component literal = Component.literal("screenshot.success");
            sink.accept(literal);
            sink.accept(failed);
            sink.accept(Component.translatable("screenshot.success","file"));
            assertEquals(List.of(literal,failed),messages);
            verify(client).execute(any(Runnable.class));
        }
    }

    @Test
    void emptyStacksCannotStripBlocksOrContainCompasses() {
        var world = mock(net.minecraft.world.level.Level.class);
        assertFalse(AxeStrip.wouldStrip(ItemStack.EMPTY,null,BlockPos.ZERO));
        assertFalse(AxeStrip.wouldStrip(ItemStack.EMPTY,world,null));
        assertFalse(AxeStrip.wouldStrip(ItemStack.EMPTY,world,BlockPos.ZERO));
        if (GameCompat.LOCATOR_BAR) {
            try {
                Iterable<?> contents = (Iterable<?>) GameCompat.class.getMethod("bundleItems",ItemStack.class)
                        .invoke(null,ItemStack.EMPTY);
                assertFalse(contents.iterator().hasNext());
            } catch (ReflectiveOperationException error) {
                fail(error);
            }
        }
    }


    @Test
    void hardcoreAndVisionSettingsOnlyOverrideTheirOwnDecisions() throws Exception {
        if (!ScreenCompat.HARDCORE_COMMANDS_LOCKED) return;
        Class<?> type = mixin("hardcore.HardcoreCommandsMixin");
        Object menu = mock(type,CALLS_REAL_METHODS);
        Method allow = callback(type,"allowInHardcore");
        try (var settings = mockStatic(Tweaks.class)) {
            assertEquals(true,allow.invoke(menu,true));
            assertEquals(false,allow.invoke(menu,false));
            settings.when(Tweaks::commandsInHardcore).thenReturn(true);
            assertEquals(false,allow.invoke(menu,true));
        }
        Method night = callback(mixin("seeinthedark.NightVisionScaleLateMixin"),"fullNightVision");
        LocalPlayer local = mock(LocalPlayer.class);
        var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float>("scale",true,0.2F);
        try (var vision = mockStatic(SeeInTheDark.class)) {
            vision.when(() -> SeeInTheDark.activeFor(local)).thenReturn(true);
            night.invoke(null,null,0F,result);
            assertFalse(result.isCancelled());
            night.invoke(null,local,0F,result);
            assertEquals(1F,result.getReturnValue().floatValue());
        }
    }

    @Test
    void directionsUseCameraYawAndOnlyRenderWhenEnabled() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("locatorheads.LocatorHeadsMixin");
        Object layer = mock(type,CALLS_REAL_METHODS);
        Method letters = callback(type,"letters");
        Object[] args = new Object[letters.getParameterCount()];
        args[0] = graphics(letters);
        Minecraft client = mock(Minecraft.class);
        Font font = mock(Font.class);
        setClientField(client,"font",font);
        setClientField(client,"gameRenderer",mock(Minecraft.class.getDeclaredField("gameRenderer").getType(),RETURNS_DEEP_STUBS));
        FabricLoader loader = mock(FabricLoader.class);
        try (var game = mockStatic(Minecraft.class); var fabric = mockStatic(FabricLoader.class);
                var settings = mockStatic(Tweaks.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            game.when(Minecraft::getInstance).thenReturn(client);
            letters.invoke(layer,args);
            settings.when(Tweaks::locatorOnXpBar).thenReturn(true);
            letters.invoke(layer,args);
            verifyNoInteractions(font);
            LocalPlayer camera = mock(LocalPlayer.class);
            when(client.getCameraEntity()).thenReturn(camera);
            letters.invoke(layer,args);
            verify(font).width(anyString());
        }
    }

    @Test
    void decorationRunsBeforeOverlayAndOnlyMarkedSlotsDraw() throws Exception {
        Class<?> type = mixin("newitems.NewItemScreenMixin");
        if (Arrays.stream(type.getDeclaredMethods()).noneMatch(m -> m.getName().endsWith("$drawNewItemMark"))) return;
        Method draw = callback(type,"drawNewItemMark");
        Object screen = mock(type,CALLS_REAL_METHODS);
        Object graphics = graphics(draw);
        var slot = mock(net.minecraft.world.inventory.Slot.class);
        List<String> order = new ArrayList<>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original = args -> {
            order.add("item");
            return null;
        };
        try (var marks = mockStatic(NewItemMarks.class)) {
            marks.when(() -> NewItemMarks.isMarked(slot)).thenReturn(false,true);
            marks.when(() -> NewItemMarks.drawMark(any(),eq(ItemStack.EMPTY))).thenAnswer(i -> {
                order.add("mark");
                return null;
            });
            for (int i = 0; i < 2; i++) draw.invoke(screen,graphics,null,ItemStack.EMPTY,3,7,"",original,slot);
            assertEquals(List.of("item","item","mark"),order);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void pickingStoresOnlyDisplacedBlocksAndPreservesBlockReach() throws Exception {
        Class<?> type = mixin("hitthrough.HitThroughPlantsMixin");
        Object picker = mock(type,CALLS_REAL_METHODS);
        Method pick = callback(type,"setBlockAside");
        Method finish = callback(type,"blockAfterAll");
        var camera = mock(LocalPlayer.class);
        var plant = mock(net.minecraft.world.phys.BlockHitResult.class);
        var wall = mock(net.minecraft.world.phys.BlockHitResult.class);
        var saved = mock(com.llamalad7.mixinextras.sugar.ref.LocalRef.class);
        double reach = GameCompat.LOCATOR_BAR ? 3 : 5;
        try (var plants = mockStatic(HitThroughPlants.class)) {
            plants.when(() -> HitThroughPlants.solidBehind(plant,camera,reach,1F)).thenReturn(null,wall);
            plants.when(() -> HitThroughPlants.blockAfterAll(wall,plant,camera,5,1F)).thenReturn(plant);
            assertSame(plant,pick.invoke(picker,plant,camera,5D,3D,1F,saved));
            verifyNoInteractions(saved);
            assertSame(wall,pick.invoke(picker,plant,camera,5D,3D,1F,saved));
            verify(saved).set(plant);
            when(saved.get()).thenReturn(plant);
            assertSame(plant,finish.invoke(picker,wall,camera,5D,3D,1F,saved));
        }
    }


    @Test
    void legacyScreenShowsTheRequestedMenu() {
        var client = mock(Minecraft.class);
        try (var game = mockStatic(Minecraft.class)) {
            game.when(Minecraft::getInstance).thenReturn(client);
            if (!ScreenCompat.HARDCORE_COMMANDS_LOCKED) {
                var screen = mock(net.minecraft.client.gui.screens.Screen.class);
                assertNull(ScreenCompat.open());
                ScreenCompat.show(screen);
                assertTrue(mockingDetails(client).getInvocations().stream()
                        .anyMatch(i -> Arrays.asList(i.getArguments()).contains(screen)));
                var options = mock(net.minecraft.client.gui.components.OptionsList.class);
                ScreenCompat.addHeader(options,Component.literal("test"),mock(Font.class));
                assertFalse(mockingDetails(options).getInvocations().isEmpty());
            }
        }
    }


    @Test
    void markerHeadsReplaceOnlyRecognizedWaypoints() throws Exception {
        if (!GameCompat.LOCATOR_BAR) return;
        Class<?> type = mixin("locatorheads.LocatorHeadsMixin");
        Object layer = mock(type,CALLS_REAL_METHODS);
        Method head = callback(type,"head");
        Object graphics = graphics(head);
        Object marker = head.getParameterTypes()[9].getMethod("empty",java.util.UUID.class)
                .invoke(null,java.util.UUID.randomUUID());
        Class<?> heads = Class.forName("io.github.hiveko.conveniencetweaks.LocatorHeads");
        Object player = mock(net.minecraft.client.multiplayer.PlayerInfo.class);
        Class<?> face;
        try {
            face = Class.forName("net.minecraft.client.gui.components.PlayerFaceExtractor");
        } catch (ClassNotFoundException legacy) {
            face = Class.forName("net.minecraft.client.gui.components.PlayerFaceRenderer");
        }
        List<Object> vanilla = new ArrayList<>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> original = args -> {
            vanilla.add(args[0]);
            return null;
        };
        var mode = new java.util.concurrent.atomic.AtomicInteger();
        try (var faces = mockStatic(face); var lookup = mockStatic(heads, invocation ->
                switch (invocation.getMethod().getName()) {
                    case "player" -> mode.get() == 1 ? player : null;
                    case "raider" -> mode.get() == 2;
                    case "box" -> 9;
                    case "scale" -> 2;
                    case "skin" -> heads.getField("PILLAGER").get(null);
                    default -> invocation.callRealMethod();
                })) {
            for (int i = 0; i < 3; i++) {
                mode.set(i);
                head.invoke(layer,graphics,null,null,1,2,9,9,3,original,marker);
            }
            assertEquals(List.of(graphics),vanilla);
            var calls = mockingDetails(graphics).getInvocations();
            assertEquals(2,calls.stream().filter(i -> i.getMethod().getName().equals("blit")).count());
            assertEquals(2,calls.stream().filter(i -> i.getMethod().getName().equals("fill")).count());
        }
    }


    @Test
    void hiddenLabelsApplyAcrossRendererOverrides() throws Exception {
        if (!ScreenCompat.HARDCORE_COMMANDS_LOCKED) return;
        var loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class); var settings = mockStatic(Tweaks.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            settings.when(Tweaks::nameTagsHidden).thenReturn(true);
            for (String kind : List.of("ArmorStand","Avatar","ItemFrame","Late","Living","Mob")) {
                Class<?> type = mixin("nametags.NameTagShow"+kind+"Mixin");
                Method show = callback(type,"nameTag");
                Object renderer = mock(type,CALLS_REAL_METHODS);
                var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean>("show",true,true);
                show.invoke(renderer,null,2D,result);
                assertFalse(result.getReturnValueZ(),kind);
            }
        }
    }


    @Test
    void creativeSearchLeavesHiddenAndUnrelatedClicksAlone() throws Exception {
        Class<?> type = mixin("clienttweaks.CreativeSearchClick" + (GameCompat.LOCATOR_BAR ? "" : "121") + "Mixin");
        Object menu = mock(type, CALLS_REAL_METHODS);
        Method clear = callback(type, "rightClickClears");
        Field search = type.getDeclaredField("searchBox");
        search.setAccessible(true);
        var box = mock(net.minecraft.client.gui.components.EditBox.class);
        var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Boolean>("mouseClicked", true);
        int right = com.mojang.blaze3d.platform.InputConstants.MOUSE_BUTTON_RIGHT;
        try (var settings = mockStatic(Tweaks.class)) {
            for (int step = 0; step < 5; step++) {
                int button = step == 1 ? right + 1 : right;
                if (step == 1) settings.when(Tweaks::keepSearches).thenReturn(true);
                if (step == 3) search.set(menu, box);
                if (step == 4) when(box.isVisible()).thenReturn(true);
                if (clear.getParameterCount() == 4) {
                    clear.invoke(menu, 1D, 2D, button, result);
                } else {
                    Object event = mock(clear.getParameterTypes()[0]);
                    when(event.getClass().getMethod("button").invoke(event)).thenReturn(button);
                    clear.invoke(menu, event, false, result);
                }
            }
            assertFalse(result.isCancelled());
            verify(box, never()).setValue(anyString());
        }
    }

    @Test
    void vanillaScrollingIsPreservedWhenWrappingIsAllowed() throws Exception {
        boolean modern = GameCompat.LOCATOR_BAR;
        Class<?> type = mixin("hotbar.HotbarNoWrap" + (modern ? "" : "121") + "Mixin");
        Object hook = mock(type, CALLS_REAL_METHODS);
        Method stop = callback(type, "stopAtEnds");
        try (var settings = mockStatic(Tweaks.class)) {
            if (modern) {
                com.llamalad7.mixinextras.injector.wrapoperation.Operation<Integer> wrap = args -> 8;
                assertEquals(8, stop.invoke(hook, 1D, 0, 9, wrap));
                settings.when(Tweaks::noHotbarWrap).thenReturn(true);
                assertEquals(8, stop.invoke(hook, 1D, 0, 0, wrap));
                assertEquals(0, stop.invoke(hook, 1D, 0, 9, wrap));
            } else {
                Inventory inventory = mock(Inventory.class);
                Field selected = Inventory.class.getField("selected");
                List<Double> wheel = new ArrayList<>();
                com.llamalad7.mixinextras.injector.wrapoperation.Operation<Void> wrap = args -> {
                    wheel.add((Double) args[1]);
                    return null;
                };
                stop.invoke(hook, inventory, 1D, wrap);
                settings.when(Tweaks::noHotbarWrap).thenReturn(true);
                stop.invoke(hook, inventory, 1D, wrap);
                assertEquals(0, selected.getInt(inventory));
                assertEquals(List.of(1D), wheel);
            }
        }
    }


    @Test
    void unsupportedFeaturesExplainVersionDifferences() {
        var loader = mock(FabricLoader.class);
        try (var fabric = mockStatic(FabricLoader.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            if (!GameCompat.LOCATOR_BAR) {
                assertTrue(Tweaks.unavailable(Tweaks.LOCATOR_ON_XP_BAR).toString().contains("version"));
                assertTrue(Tweaks.unavailable(Tweaks.GHOST_INGREDIENT_RECIPES).toString().contains("version"));
            } else {
                assertNull(Tweaks.unavailable(Tweaks.LOCATOR_ON_XP_BAR));
            }
            if (!ScreenCompat.HARDCORE_COMMANDS_LOCKED) {
                assertTrue(Tweaks.unavailable(Tweaks.COMMANDS_IN_HARDCORE).toString().contains("not_needed"));
            } else {
                assertNull(Tweaks.unavailable(Tweaks.COMMANDS_IN_HARDCORE));
            }
            var client = mock(Minecraft.class);
            GameCompat.locatorTick(client);
            assertNotNull(GameCompat.itemHolder(ItemStack.EMPTY));
        }
    }

    @Test
    void lanCommandsDoNotOverrideVanillaWithoutAHardcoreServer() throws Exception {
        Class<?> type;
        try {
            type = mixin("hardcore.HardcoreCommandsLanMixin");
        } catch (ClassNotFoundException otherTarget) {
            return;
        }
        var menu = mock(type, CALLS_REAL_METHODS);
        var allow = callback(type, "allowInHardcore");
        var lock = callback(type, "keepGameModeLocked");
        var client = mock(Minecraft.class);
        var server = mock(net.minecraft.client.server.IntegratedServer.class);
        try (var game = mockStatic(Minecraft.class); var settings = mockStatic(Tweaks.class)) {
            game.when(Minecraft::getInstance).thenReturn(client);
            lock.invoke(menu, new Object[]{null});
            when(client.getSingleplayerServer()).thenReturn(server);
            when(server.isHardcore()).thenReturn(false, true);
            lock.invoke(menu, new Object[]{null});
            lock.invoke(menu, new Object[]{null});
            verify(server, times(2)).isHardcore();
            assertEquals(true, allow.invoke(menu, true));
            assertEquals(false, allow.invoke(menu, false));
            settings.when(Tweaks::commandsInHardcore).thenReturn(true);
            assertEquals(false, allow.invoke(menu, true));
        }
    }


    @Test
    void classicAxeRegistryDistinguishesStrippableBlocks() throws Exception {
        Class<?> accessor;
        try {
            accessor = mixin("clienttweaks.AxeItemAccessor");
        } catch (ClassNotFoundException transformerVersion) {
            return;
        }
        var world = mock(net.minecraft.world.level.Level.class);
        var item = mock(ItemStack.class);
        var axe = mock(Class.forName("net.minecraft.world.item.AxeItem"));
        doReturn(axe).when(item).getItem();
        var log = net.minecraft.world.level.block.Blocks.OAK_LOG;
        var stripped = net.minecraft.world.level.block.Blocks.STRIPPED_OAK_LOG;
        when(world.getBlockState(BlockPos.ZERO)).thenReturn(log.defaultBlockState(), stripped.defaultBlockState());
        try (var registry = mockStatic(accessor, invocation -> Map.of(log, stripped))) {
            assertTrue(AxeStrip.wouldStrip(item, world, BlockPos.ZERO));
            assertFalse(AxeStrip.wouldStrip(item, world, BlockPos.ZERO));
        }
    }

    @Test
    void legacyNameTagAndVisionRespectVanillaWhenNoSwitchIsActive() throws Exception {
        if (ScreenCompat.HARDCORE_COMMANDS_LOCKED) return;
        var loader = mock(FabricLoader.class);
        var player = mock(LocalPlayer.class);
        var client = mock(Minecraft.class);
        client.player = player;
        try (var settings = mockStatic(Tweaks.class); var fabric = mockStatic(FabricLoader.class);
                var game = mockStatic(Minecraft.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            game.when(Minecraft::getInstance).thenReturn(client);
            Class<?> type = mixin("nametags.NameTagShow" + (GameCompat.LOCATOR_BAR ? "" : "121") + "Mixin");
            Method show = callback(type, "nameTag");
            var renderer = mock(type, CALLS_REAL_METHODS);
            com.llamalad7.mixinextras.injector.wrapoperation.Operation<Boolean> visible = args -> true;
            Object[] args = GameCompat.LOCATOR_BAR ? new Object[]{null, player, 5D, visible}
                    : new Object[]{null, player, visible};
            assertEquals(true, show.invoke(renderer, args));
            settings.when(Tweaks::nameTagsHidden).thenReturn(true);
            assertEquals(false, show.invoke(renderer, args));
            Method night = callback(mixin("seeinthedark.NightVisionScaleMixin"), "fullNightVision");
            var result = new org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable<Float>("scale", true, 0.1F);
            night.invoke(null, player, 0F, result);
            assertFalse(result.isCancelled());
            settings.when(Tweaks::seeInTheDark).thenReturn(true);
            settings.when(Tweaks::seeingInTheDark).thenReturn(true);
            night.invoke(null, player, 0F, result);
            assertEquals(1F, result.getReturnValue().floatValue());
        }
    }


    @Test
    void legacyHudAndGliderChecksUseThisVersionsData() throws Exception {
        if (ScreenCompat.HARDCORE_COMMANDS_LOCKED) return;
        var client = mock(Minecraft.class);
        var options = mock(net.minecraft.client.Options.class);
        setClientField(client, "options", options);
        var hidden = net.minecraft.client.Options.class.getField("hideGui");
        assertFalse(GameCompat.hudHidden(client));
        hidden.setBoolean(options, true);
        assertTrue(GameCompat.hudHidden(client));
        if (!GameCompat.LOCATOR_BAR) {
            var wings = mock(ItemStack.class);
            when(wings.is(net.minecraft.world.item.Items.ELYTRA)).thenReturn(true);
            when(wings.getMaxDamage()).thenReturn(100);
            when(wings.getDamageValue()).thenReturn(0, 99);
            assertTrue(GameCompat.isGlider(wings, false));
            assertTrue(GameCompat.isGlider(wings, true));
            assertFalse(GameCompat.isGlider(wings, true));
        }
    }

}
