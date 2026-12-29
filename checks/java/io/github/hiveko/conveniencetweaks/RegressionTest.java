package io.github.hiveko.conveniencetweaks;

import java.io.IOException;
import java.lang.invoke.MethodHandles;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.Properties;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.sugar.ref.LocalRef;

import io.github.hiveko.conveniencetweaks.mixin.chat.CommandLimitMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeSearch264Mixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeSearchMemoryMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeSearchMixin;
import io.github.hiveko.conveniencetweaks.mixin.elytra.ElytraInventoryMixin;
import io.github.hiveko.conveniencetweaks.mixin.elytra.ElytraUseMixin;
import io.github.hiveko.conveniencetweaks.mixin.walkspeed.WalkSpeedRespawnMixin;
import io.github.hiveko.conveniencetweaks.screen.TweaksScreen;

import net.fabricmc.loader.api.FabricLoader;
import net.fabricmc.loader.api.ModContainer;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.locale.Language;
import net.minecraft.network.chat.Component;
import net.minecraft.server.Bootstrap;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.InventoryMenu;
import net.minecraft.world.inventory.RecipeBookMenu;
import net.minecraft.world.inventory.RecipeBookType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.mockito.MockedStatic;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RegressionTest {
    @TempDir
    static Path directory;
    private static MockedStatic<FabricLoader> fabric;
    private static final FabricLoader LOADER = mock(FabricLoader.class);

    @BeforeAll
    static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
        fabric = mockStatic(FabricLoader.class);
        fabric.when(FabricLoader::getInstance).thenReturn(LOADER);
    }

    @BeforeEach
    void resetSettings() throws Exception {
        reset(LOADER);
        when(LOADER.getConfigDir()).thenReturn(directory);
        Files.deleteIfExists(TweaksSettings.file());
        Tweaks.reload();
    }

    @AfterAll
    static void finish() {
        if (fabric != null) fabric.close();
    }

    // Invoke the untransformed Mixin callbacks with explicit game inputs.
    private static Object invoke(Class<?> type, Object receiver, String name, Object... args) throws Exception {
        for (Method method : type.getDeclaredMethods()) {
            if (method.getName().equals(name)) {
                method.setAccessible(true);
                return method.invoke(receiver, args);
            }
        }
        throw new NoSuchMethodException(name);
    }

    private static Field field(Class<?> type, String name) throws Exception {
        Field result = type.getDeclaredField(name);
        result.setAccessible(true);
        return result;
    }

    @Test
    void independentConflictsAndQualifiedIds() {
        MixinPlugin plugin = new MixinPlugin();
        when(LOADER.isModLoaded("happy_ghast_parking")).thenReturn(true);
        assertFalse(plugin.shouldApplyMixin("", "a.mixin.ghast.GhastRoamingMixin"));
        assertTrue(plugin.shouldApplyMixin("", "a.mixin.ghast.Steering"));
        when(LOADER.isModLoaded("facebar")).thenReturn(true);
        assertEquals("facebar", Overlaps.installed(Overlaps.XP_BAR));
        when(LOADER.isModLoaded("headtracker")).thenReturn(true);
        assertEquals("headtracker", Overlaps.installed(Overlaps.XP_BAR));
        assertNull(Overlaps.installed("unknown"));
        when(LOADER.isModLoaded("selfnametag")).thenReturn(true);
        assertTrue(plugin.shouldApplyMixin("", "a.mixin.nametags.Render"));
        when(LOADER.isModLoaded("togglenametags")).thenReturn(true);
        ModContainer tags = mock(ModContainer.class);
        when(LOADER.getModContainer("togglenametags")).thenReturn(Optional.of(tags));
        assertNull(Overlaps.installed(Overlaps.HIDE_NAMES));
        when(tags.findPath("sh/ndy/mixin/client/MixinRenderNameTag.class")).thenReturn(Optional.of(directory));
        assertFalse(plugin.shouldApplyMixin("", "a.mixin.nametags.Render"));
    }

    @Test
    void loginFilterSurvivesACommandHistoryOwner() throws Exception {
        MixinPlugin plugin = new MixinPlugin();
        when(LOADER.isModLoaded("extended-command-history")).thenReturn(true);
        assertFalse(plugin.shouldApplyMixin("", "a.mixin.chat.CommandLimitMixin"));
        assertTrue(plugin.shouldApplyMixin("", "a.mixin.chat.CommandHistoryMixin"));
        assertTrue(Tweaks.isLoginCommand("/auth:login example"));
        assertFalse(Tweaks.isLoginCommand("/logininfo"));
        String key = Tweaks.LONGER_COMMAND_HISTORY;
        assertTrue(invoke(TweaksScreen.class, null, "label", key).toString().contains("filter_login_commands"));
        assertTrue(invoke(TweaksScreen.class, null, "tooltip", key, null).toString().contains("extended-command-history"));
        when(LOADER.isModLoaded("extended-command-history")).thenReturn(false);
        assertFalse(invoke(TweaksScreen.class, null, "label", key).toString().contains("filter_login_commands"));
        CommandLimitMixin hook = new CommandLimitMixin() {};
        assertEquals(Tweaks.SAVED_COMMANDS, invoke(CommandLimitMixin.class, hook, "convenienceTweaks$savedCommandsLimit", 50));
        TweaksSettings.set(key, "false");
        Tweaks.reload();
        assertEquals(50, invoke(CommandLimitMixin.class, hook, "convenienceTweaks$savedCommandsLimit", 50));
    }

    @Test
    void searchOwnersAreNamedSeparately() throws Exception {
        when(LOADER.isModLoaded("persistentinventorysearch")).thenReturn(true);
        when(LOADER.isModLoaded("keep-recipe-search")).thenReturn(true);
        String tooltip = invoke(TweaksScreen.class, null, "tooltip", Tweaks.KEEP_SEARCHES, null).toString();
        assertTrue(tooltip.contains("persistentinventorysearch"));
        assertTrue(tooltip.contains("keep-recipe-search"));
        Component reason = Component.literal("other mod");
        assertTrue(invoke(TweaksScreen.class, null, "tooltip", Tweaks.KEEP_SEARCHES, reason).toString().contains("other mod"));
        assertNull(Tweaks.unavailable(Tweaks.KEEP_SEARCHES));
        assertTrue(Tweaks.keepRecipeSearches());
    }

    @Test
    void settingsRecoverWithoutOverwritingExternalEdits() throws Exception {
        Path path = TweaksSettings.file();
        String value = " leading\\path";
        TweaksSettings.set("sample", value);
        Properties disk = new Properties();
        try (var reader = Files.newBufferedReader(path)) {
            disk.load(reader);
        }
        assertEquals(value, disk.getProperty("sample"));
        Files.writeString(path, "broken=" + (char) 92 + "uNOTA");
        TweaksSettings.set("sample", "changed");
        assertEquals("changed", TweaksSettings.get("sample", ""));
        Files.writeString(path, "external=keep\n");
        Tweaks.reload();
        assertEquals("keep", TweaksSettings.get("external", ""));
        assertTrue(Files.readString(path).contains("sample=changed"));
    }

    @Test
    void statsWaitForListsAndInvalidateNamesOnReload() {
        StatsSearch.reset();
        StatsSearch.setQuery(" stone ");
        List<String> queries = new ArrayList<>();
        StatsSearch.SearchableList listener = queries::add;
        StatsSearch.register(listener);
        assertTrue(queries.isEmpty());
        StatsSearch.listsReady();
        assertEquals(List.of(" stone "), queries);
        assertTrue(StatsSearch.matches("Stone bricks", StatsSearch.query()));
        StatsSearch.setQuery(null);
        assertEquals("", queries.getLast());
        StatsSearch.listsReady();
        assertEquals(2, queries.size());
        java.lang.ref.Reference.reachabilityFence(listener);

        StatsSearch.RowNames names = new StatsSearch.RowNames();
        Language lang = Language.getInstance();
        try {
            Object row = new Object();
            assertEquals("Stone", names.get(row, () -> Component.literal("Stone")));
            assertEquals("Stone", names.get(row, () -> fail("cached name expected")));
            assertTrue(SearchLanguages.others().isEmpty());
            Language.inject(mock(Language.class));
            assertEquals("Stein", names.get(row, () -> Component.literal("Stein")));
            assertTrue(SearchLanguages.others().isEmpty());
        } finally {
            Language.inject(lang);
            StatsSearch.reset();
        }
    }

    @Test
    void plantReturnsOnlyWhenInReachAndInFront() {
        Player camera = mock(Player.class);
        when(camera.getEyePosition(1f)).thenReturn(Vec3.ZERO);
        BlockHitResult plant = new BlockHitResult(new Vec3(2, 0, 0), Direction.WEST, BlockPos.ZERO, false);
        BlockHitResult miss = BlockHitResult.miss(new Vec3(3.5, 0, 0), Direction.WEST, BlockPos.ZERO);
        assertSame(plant, HitThroughPlants.blockAfterAll(miss, plant, camera, 4, 1));
        assertSame(miss, HitThroughPlants.blockAfterAll(miss, plant, camera, 2, 1));
        assertSame(plant, HitThroughPlants.blockAfterAll(plant, miss, camera, 4, 1));
        EntityHitResult mob = new EntityHitResult(camera, new Vec3(3, 0, 0));
        assertSame(mob, HitThroughPlants.blockAfterAll(mob, plant, camera, 4, 1));
    }

    @Test
    void bannerRedirectRespectsTheDestinationAndProjectsTheHit() {
        Player player = mock(Player.class);
        Level level = mock(Level.class);
        BlockState banner = mock(BlockState.class);
        BlockState chest = mock(BlockState.class);
        BlockPos target = BlockPos.ZERO.west();
        when(player.level()).thenReturn(level);
        when(level.getBlockState(BlockPos.ZERO)).thenReturn(banner);
        when(banner.is(BlockTags.BANNERS)).thenReturn(true);
        when(level.getBlockState(target)).thenReturn(chest);
        when(chest.getMenuProvider(level, target)).thenReturn(mock(MenuProvider.class));
        BlockHitResult hit = new BlockHitResult(new Vec3(0.9, 0.3, 0.5), Direction.EAST, BlockPos.ZERO, false);
        assertNull(OpenBehind.block(player, InteractionHand.MAIN_HAND, hit));
        verify(level, never()).getBlockState(target);
        when(level.mayInteract(player, target)).thenReturn(true);
        assertNull(OpenBehind.block(player, InteractionHand.OFF_HAND, hit));
        BlockHitResult result = OpenBehind.block(player, InteractionHand.MAIN_HAND, hit);
        assertEquals(target, result.getBlockPos());
        assertEquals(new Vec3(0, 0.3, 0.5), result.getLocation());
        BlockHitResult near = new BlockHitResult(Vec3.ZERO, Direction.EAST, BlockPos.ZERO, false);
        assertEquals(Vec3.ZERO, OpenBehind.block(player, InteractionHand.MAIN_HAND, near).getLocation());
    }

    @Test
    void respawnRestoresOnlyOurOwnLastWrite() throws Exception {
        LocalPlayer player = mock(LocalPlayer.class);
        AttributeInstance speed = new AttributeInstance(Attributes.MOVEMENT_SPEED, ignored -> {});
        speed.setBaseValue(0.1);
        when(player.getAttribute(Attributes.MOVEMENT_SPEED)).thenReturn(speed);
        WalkSpeed.setKey(mock(KeyMapping.class));
        Field chosen = field(WalkSpeed.class, "chosen");
        Field eased = field(WalkSpeed.class, "eased");
        try {
            WalkSpeed.beforeAttributeCopy();
            chosen.setInt(null, 2);
            eased.setDouble(null, 0.4);
            WalkSpeed.playerTick(player);
            assertEquals(0.04, speed.getBaseValue(), 1e-8);
            invoke(WalkSpeedRespawnMixin.class, new WalkSpeedRespawnMixin() {},
                    "convenienceTweaks$restoreSpeed", new CallbackInfo("handleRespawn", false));
            assertEquals(0.1, speed.getBaseValue(), 1e-8);
            WalkSpeed.playerTick(player);
            speed.setBaseValue(0.12);
            WalkSpeed.beforeAttributeCopy();
            assertEquals(0.12, speed.getBaseValue(), 1e-8);
        } finally {
            chosen.setInt(null, 5);
            eased.setDouble(null, 1);
            field(WalkSpeed.class, "owner").set(null, null);
            WalkSpeed.setKey(null);
        }
    }

    @Test
    @SuppressWarnings("unchecked")
    void localEquipmentChangesCancelOnlyThePendingRestoration() throws Exception {
        LocalPlayer player = mock(LocalPlayer.class);
        Field pending = field(ElytraSwap.class, "swappedFor");
        ItemStack before = mock(ItemStack.class);
        when(player.getItemBySlot(EquipmentSlot.CHEST)).thenReturn(before);
        ElytraInventoryMixin hook = new ElytraInventoryMixin() {};
        LocalRef<ItemStack> chest = mock(LocalRef.class);
        CallbackInfo callback = new CallbackInfo("clicked", false);
        pending.set(null, player);
        try {
            invoke(ElytraInventoryMixin.class, hook, "convenienceTweaks$beforeClick", callback, player, chest);
            verify(chest).set(before);
            when(chest.get()).thenReturn(before);
            invoke(ElytraInventoryMixin.class, hook, "convenienceTweaks$afterClick", callback, player, chest);
            Player remote = mock(Player.class);
            invoke(ElytraInventoryMixin.class, hook, "convenienceTweaks$beforeClick", callback, remote, chest);
            invoke(ElytraInventoryMixin.class, hook, "convenienceTweaks$afterClick", callback, remote, chest);
            verifyNoInteractions(remote);
            assertSame(player, pending.get(null));
            Operation<InteractionResult> change = args -> {
                when(player.getItemBySlot(EquipmentSlot.CHEST)).thenReturn(ItemStack.EMPTY);
                return InteractionResult.PASS;
            };
            assertSame(InteractionResult.PASS, invoke(ElytraUseMixin.class, new ElytraUseMixin() {},
                    "convenienceTweaks$checkEquipment", player, InteractionHand.MAIN_HAND, change));
            assertNull(pending.get(null));
        } finally {
            pending.set(null, null);
        }
    }

    @Test
    void savedHideToggleOverridesVanilla() {
        assertTrue(NameTags.show(null, true));
        assertFalse(NameTags.show(null, false));
        TweaksSettings.set(Tweaks.NAME_TAGS_HIDDEN, "true");
        Tweaks.reload();
        assertFalse(NameTags.show(null, true));
    }

    @Test
    void bothRecipeScreensKeepSearchTextPerBook() throws Exception {
        RecipeSearchMixin earlier = new RecipeSearchMixin() {
            @Override
            public boolean isVisible() {
                return true;
            }
        };
        var current = new RecipeSearch264Mixin() {};
        checkBook(RecipeSearchMixin.class, earlier);
        checkBook(RecipeSearch264Mixin.class, current);
    }

    private static void checkBook(Class<?> type, RecipeSearch.Book screen) throws Exception {
        RecipeBookMenu menu = mock(RecipeBookMenu.class);
        EditBox box = mock(EditBox.class);
        class Memory extends RecipeSearchMemoryMixin implements RecipeSearch.Book {
            public RecipeBookType convenienceTweaks$type() { return screen.convenienceTweaks$type(); }
            public void convenienceTweaks$refresh() { screen.convenienceTweaks$refresh(); }
        }
        Memory memory = new Memory();
        Class<?> hooks = RecipeSearchMemoryMixin.class;
        Field input = field(hooks, "searchBox");
        Field book = field(type, "menu");
        String restore = "convenienceTweaks$restore";
        String save = "convenienceTweaks$save";
        CallbackInfo callback = new CallbackInfo("initVisuals", false);
        Tweaks.RECIPE_SEARCHES.clear();
        try {
            invoke(hooks, memory, restore, callback);
            invoke(hooks, memory, save, callback);
            input.set(memory, box);
            invoke(hooks, memory, restore, callback);
            invoke(hooks, memory, save, callback);
            assertTrue(Tweaks.RECIPE_SEARCHES.isEmpty());
            book.set(screen, menu);
            when(menu.getRecipeBookType()).thenReturn(RecipeBookType.CRAFTING);
            when(box.getValue()).thenReturn("iron");
            invoke(hooks, memory, save, callback);
            assertEquals("iron", Tweaks.RECIPE_SEARCHES.get(RecipeBookType.CRAFTING));
            invoke(hooks, memory, restore, callback);
            verify(box, never()).setValue(anyString());
            TweaksSettings.set(Tweaks.KEEP_SEARCHES, "false");
            Tweaks.reload();
            invoke(hooks, memory, restore, callback);
            invoke(hooks, memory, save, callback);
            assertTrue(Tweaks.RECIPE_SEARCHES.isEmpty());
        } finally {
            TweaksSettings.set(Tweaks.KEEP_SEARCHES, "true");
            Tweaks.reload();
            Tweaks.RECIPE_SEARCHES.clear();
        }
    }

    @Test
    void hotbarRecomputesOnKeyAndLanguageChanges() throws Exception {
        Minecraft client = mock(Minecraft.class);
        Options options = mock(Options.class);
        KeyMapping key = mock(KeyMapping.class);
        field(Minecraft.class, "options").set(client, options);
        field(Options.class, "keyHotbarSlots").set(options, new KeyMapping[]{key});
        when(key.saveString()).thenReturn("key.keyboard.f8", "key.keyboard.f8", "key.mouse.5");
        Language language = Language.getInstance();
        try {
            assertEquals("F8", HotbarKeyLabels.label(client, 0));
            assertEquals("F8", HotbarKeyLabels.label(client, 0));
            verify(key, times(1)).isUnbound();
            assertEquals("M5", HotbarKeyLabels.label(client, 0));
            Language.inject(mock(Language.class));
            when(key.isUnbound()).thenReturn(true);
            assertEquals("", HotbarKeyLabels.label(client, 0));
        } finally {
            Language.inject(language);
        }
    }

    @Test
    void scrollErrorsDoNotDisableTheNextWheelStep() throws Exception {
        Field looked = field(HotbarScroll.class, "looked");
        Field active = field(HotbarScroll.class, "toolSlotActive");
        try {
            when(LOADER.isModLoaded("axiom")).thenReturn(true);
            assertEquals(8, HotbarScroll.next(8, -1, 9, () -> 0));
            active.set(null, MethodHandles.constant(boolean.class, true));
            IllegalStateException failure = new IllegalStateException("game scroll");
            assertSame(failure, assertThrows(IllegalStateException.class,
                    () -> HotbarScroll.next(8, 1, 9, () -> { throw failure; })));
            assertEquals(7, HotbarScroll.next(8, 1, 9, () -> 7));
            active.set(null, MethodHandles.throwException(boolean.class, IOException.class)
                    .bindTo(new IOException("tool temporarily unavailable")));
            assertEquals(8, HotbarScroll.next(8, -1, 9, () -> 0));
            assertNotNull(active.get(null));
        } finally {
            looked.setBoolean(null, false);
            active.set(null, null);
        }
    }

    @Test
    void jumpChecksAndAutomaticSwapPreserveTheOriginalChest() throws Exception {
        Minecraft client = mock(Minecraft.class);
        LocalPlayer player = mock(LocalPlayer.class);
        field(Player.class, "inventoryMenu").set(player, mock(InventoryMenu.class));
        Field pending = field(ElytraSwap.class, "swappedFor");
        Field automatic = field(ElytraSwap.class, "automaticClick");
        try (var game = mockStatic(Minecraft.class); var actions = mockStatic(GameCompat.class)) {
            game.when(Minecraft::getInstance).thenReturn(client);
            when(player.onGround()).thenReturn(true, false);
            ElytraSwap.onJumpInAir(player);
            ElytraSwap.onJumpInAir(player);
            verify(player, never()).getItemBySlot(EquipmentSlot.CHEST);
            pending.set(null, player);
            actions.when(() -> GameCompat.click(eq(client), eq(player), anyInt(), anyInt(), eq(3), eq(true)))
                    .thenAnswer(call -> {
                        assertTrue(automatic.getBoolean(null));
                        ElytraSwap.afterInput(player, ItemStack.EMPTY);
                        return null;
                    });
            invoke(ElytraSwap.class, null, "swap", client, player, 3);
            assertFalse(automatic.getBoolean(null));
            assertSame(player, pending.get(null));
            ElytraSwap.afterInput(mock(Player.class), ItemStack.EMPTY);
            ElytraSwap.afterInput(mock(LocalPlayer.class), ItemStack.EMPTY);
            assertSame(player, pending.get(null));
        } finally {
            pending.set(null, null);
        }
    }
}
