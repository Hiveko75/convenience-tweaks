package io.github.hiveko.conveniencetweaks;

import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;

import com.mojang.blaze3d.platform.InputConstants;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.AbstractRecipeBookScreenAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostIngredientsMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostRecipeAccess264Mixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostRecipeAccessMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.HoveredSlot264Invoker;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.HoveredSlotAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeBookComponentAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipePlace264Invoker;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipePlaceInvoker;
import io.github.hiveko.conveniencetweaks.mixin.newitems.NewItemClickMixin;
import io.github.hiveko.conveniencetweaks.mixin.newitems.NewItemScreenMixin;

import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.inventory.SlotWidget;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.Bootstrap;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class InputTest {
    @BeforeAll
    static void start() {
        SharedConstants.tryDetectVersion();
        Bootstrap.bootStrap();
    }

    @Test
    void slotLookupKeepsTheResolvedSlotAndIgnoresOtherButtons() throws Exception {
        NewItemClickMixin click = new NewItemClickMixin() {};
        Method handle = NewItemClickMixin.class.getDeclaredMethod("convenienceTweaks$clearNewItemMark",
                Slot.class, MouseButtonEvent.class);
        handle.setAccessible(true);
        Slot slot = mock(Slot.class);
        try (var marks = mockStatic(NewItemMarks.class)) {
            List<Slot> cleared = new ArrayList<>();
            marks.when(() -> NewItemMarks.clicked(slot)).thenAnswer(call -> {
                cleared.add(call.getArgument(0));
                return null;
            });
            SlotWidget widget = mock(SlotWidget.class);
            when(widget.slot()).thenReturn(slot);
            NewItemScreenMixin screen = new NewItemScreenMixin() {
                @Override
                protected SlotWidget getHoveredSlot() {
                    return widget;
                }
            };
            Method widgetClick = NewItemScreenMixin.class.getDeclaredMethod("convenienceTweaks$clearNewItemMark",
                    MouseButtonEvent.class, boolean.class, CallbackInfoReturnable.class);
            widgetClick.setAccessible(true);
            for (int button : List.of(InputConstants.MOUSE_BUTTON_LEFT, InputConstants.MOUSE_BUTTON_RIGHT,
                    InputConstants.MOUSE_BUTTON_MIDDLE)) {
                MouseButtonEvent event = new MouseButtonEvent(8, 12, new MouseButtonInfo(button, 0));
                assertSame(slot, handle.invoke(click, slot, event));
                widgetClick.invoke(screen, event, false, new CallbackInfoReturnable<Boolean>("mouseClicked", true));
                assertEquals(button == InputConstants.MOUSE_BUTTON_MIDDLE ? List.of() : List.of(slot, slot), cleared);
                cleared.clear();
            }
        }
    }

    private static class Screen extends GhostIngredientsMixin implements GhostRecipeAccess, AbstractRecipeBookScreenAccessor {
        private final Slot slot = mock(Slot.class);
        private final RecipeBookComponent<?> book = mock(RecipeBookComponent.class,
                withSettings().extraInterfaces(RecipeBookComponentAccessor.class));
        private GhostIngredients.Found placed;
        private boolean placeAll;

        @Override
        public RecipeBookComponent<?> convenienceTweaks$recipeBook() {
            return book;
        }

        @Override
        public Slot convenienceTweaks$ingredientSlot(MouseButtonEvent event) {
            return slot;
        }

        @Override
        public void convenienceTweaks$placeIngredient(RecipeBookComponent<?> source, GhostIngredients.Found found, boolean all) {
            assertSame(book, source);
            placed = found;
            placeAll = all;
        }
    }

    @Test
    void ingredientHistoryRespectsSearchFocusAndShift() throws Exception {
        Screen screen = new Screen();
        RecipeBookComponentAccessor access = (RecipeBookComponentAccessor) screen.book;
        Minecraft mc = mock(Minecraft.class);
        mc.level = mock(ClientLevel.class);
        mc.player = mock(LocalPlayer.class);
        EditBox search = mock(EditBox.class);
        var previous = new GhostIngredients.Found(null, new RecipeDisplayId(1));
        var next = new GhostIngredients.Found(null, new RecipeDisplayId(2));
        List<ItemStack> items = List.of(mock(ItemStack.class));
        when(screen.book.isVisible()).thenReturn(true);
        when(access.convenienceTweaks$lastPlacedRecipe()).thenReturn(previous.id());
        when(access.convenienceTweaks$searchBox()).thenReturn(search);
        Method open = GhostIngredientsMixin.class.getDeclaredMethod("convenienceTweaks$openIngredient",
                Minecraft.class, MouseButtonEvent.class);
        Method back = GhostIngredientsMixin.class.getDeclaredMethod("convenienceTweaks$goBack", boolean.class);
        open.setAccessible(true);
        back.setAccessible(true);
        try (var client = mockStatic(Minecraft.class); var ghosts = mockStatic(GhostIngredients.class)) {
            client.when(Minecraft::getInstance).thenReturn(mc);
            ghosts.when(() -> GhostIngredients.ghostItemsIn(screen.book, screen.slot)).thenReturn(items);
            ghosts.when(() -> GhostIngredients.recipeFor(screen.book, items, mc.level)).thenReturn(next);
            ghosts.when(() -> GhostIngredients.find(screen.book, previous.id())).thenReturn(previous);
            MouseButtonEvent event = new MouseButtonEvent(2, 4, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 1));
            assertEquals(true, open.invoke(screen, mc, event));
            assertSame(next, screen.placed);
            assertTrue(screen.placeAll);
            when(search.isFocused()).thenReturn(true);
            assertEquals(false, back.invoke(screen, true));
            assertSame(next, screen.placed);
            assertEquals(true, back.invoke(screen, false));
            assertSame(previous, screen.placed);
            assertFalse(screen.placeAll);
            assertEquals(false, back.invoke(screen, false));
        }
    }

    @Test
    void versionAdaptersPreserveHoveredSlotAndPlacementArguments() {
        Slot slot = mock(Slot.class);
        SlotWidget widget = mock(SlotWidget.class);
        when(widget.slot()).thenReturn(slot);
        var event = new MouseButtonEvent(20, 45, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        GhostRecipeAccessMixin legacy = mock(GhostRecipeAccessMixin.class,
                withSettings().extraInterfaces(HoveredSlotAccessor.class).defaultAnswer(CALLS_REAL_METHODS));
        when(((HoveredSlotAccessor) legacy).convenienceTweaks$hoveredSlot(20, 45)).thenReturn(slot);
        assertSame(slot, legacy.convenienceTweaks$ingredientSlot(event));
        GhostRecipeAccess264Mixin current = mock(GhostRecipeAccess264Mixin.class,
                withSettings().extraInterfaces(HoveredSlot264Invoker.class).defaultAnswer(CALLS_REAL_METHODS));
        assertNull(current.convenienceTweaks$ingredientSlot(event));
        when(((HoveredSlot264Invoker) current).convenienceTweaks$getHoveredSlot()).thenReturn(widget);
        assertSame(slot, current.convenienceTweaks$ingredientSlot(event));
        var found = new GhostIngredients.Found(null, new RecipeDisplayId(12));
        var oldBook = mock(RecipeBookComponent.class, withSettings().extraInterfaces(RecipePlaceInvoker.class));
        var newBook = mock(RecipeBookComponent.class, withSettings().extraInterfaces(RecipePlace264Invoker.class));
        legacy.convenienceTweaks$placeIngredient(oldBook, found, true);
        current.convenienceTweaks$placeIngredient(newBook, found, false);
        verify((RecipePlaceInvoker) oldBook).convenienceTweaks$tryPlaceRecipe(null, found.id(), true);
        verify((RecipePlace264Invoker) newBook).convenienceTweaks$tryPlaceRecipe(null, found.id(), false);
    }

    private static boolean click(Screen screen, MouseButtonEvent event) throws Exception {
        Method click = GhostIngredientsMixin.class.getDeclaredMethod("convenienceTweaks$clickGhost",
                MouseButtonEvent.class, boolean.class, CallbackInfoReturnable.class);
        click.setAccessible(true);
        var result = new CallbackInfoReturnable<Boolean>("mouseClicked", true);
        click.invoke(screen, event, false, result);
        return result.isCancelled();
    }

    private static boolean press(Screen screen, KeyEvent event) throws Exception {
        Method key = GhostIngredientsMixin.class.getDeclaredMethod("convenienceTweaks$back",
                KeyEvent.class, CallbackInfoReturnable.class);
        key.setAccessible(true);
        var result = new CallbackInfoReturnable<Boolean>("keyPressed", true);
        key.invoke(screen, event, result);
        return result.isCancelled();
    }

    @Test
    void handlesOnlyValidGhostClicksAndBackBindings() throws Exception {
        Screen screen = new Screen();
        Minecraft mc = mock(Minecraft.class);
        mc.level = mock(ClientLevel.class);
        mc.player = mock(LocalPlayer.class);
        mc.player.containerMenu = mock(AbstractContainerMenu.class);
        var left = new MouseButtonEvent(1, 1, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
        var right = new MouseButtonEvent(1, 1, new MouseButtonInfo(InputConstants.MOUSE_BUTTON_RIGHT, 0));
        var backspace = new KeyEvent(259, 0, 0, false);
        var binding = mock(KeyMapping.class);
        when(binding.matchesMouse(right)).thenReturn(true);
        when(binding.matches(backspace)).thenReturn(true);
        ItemStack carried = mock(ItemStack.class);
        when(mc.player.containerMenu.getCarried()).thenReturn(carried, ItemStack.EMPTY);
        List<ItemStack> items = List.of(carried);
        var previous = new GhostIngredients.Found(null, new RecipeDisplayId(7));
        var next = new GhostIngredients.Found(null, new RecipeDisplayId(8));
        when(((RecipeBookComponentAccessor) screen.book).convenienceTweaks$lastPlacedRecipe()).thenReturn(previous.id());
        FabricLoader loader = mock(FabricLoader.class);
        try (var client = mockStatic(Minecraft.class); var ghosts = mockStatic(GhostIngredients.class);
                var keys = mockStatic(KeyBinds.class); var fabric = mockStatic(FabricLoader.class)) {
            fabric.when(FabricLoader::getInstance).thenReturn(loader);
            try (var tweaks = mockStatic(Tweaks.class)) {
                client.when(Minecraft::getInstance).thenReturn(mc);
                assertFalse(click(screen, left));
                assertFalse(press(screen, backspace));
                tweaks.when(Tweaks::ghostIngredientRecipes).thenReturn(true);
                assertFalse(click(screen, left)); // carrying an item
                assertFalse(press(screen, backspace));
                assertFalse(click(screen, right));
                keys.when(KeyBinds::ghostBack).thenReturn(binding);
                assertFalse(click(screen, right)); // no history
                assertFalse(press(screen, backspace));
                assertFalse(press(screen, new KeyEvent(65, 0, 0, false)));
                LocalPlayer local = mc.player;
                mc.player = null;
                assertFalse(click(screen, left));
                mc.player = local;
                when(local.isSpectator()).thenReturn(true, false);
                assertFalse(click(screen, left));
                assertFalse(click(screen, left)); // hidden book
                when(screen.book.isVisible()).thenReturn(true);
                assertFalse(click(screen, left)); // empty slot
                ghosts.when(() -> GhostIngredients.ghostItemsIn(screen.book, screen.slot)).thenReturn(items);
                assertTrue(click(screen, left)); // ingredient with no matching recipe
                assertNull(screen.placed);
                ghosts.when(() -> GhostIngredients.recipeFor(screen.book, items, mc.level)).thenReturn(next);
                ghosts.when(() -> GhostIngredients.find(screen.book, previous.id())).thenReturn(previous);
                assertTrue(click(screen, left));
                when(screen.book.isVisible()).thenReturn(false, true);
                assertFalse(press(screen, backspace)); // keep history until the book is visible
                assertTrue(press(screen, backspace));
                assertSame(previous, screen.placed);
                assertTrue(click(screen, left));
                assertTrue(click(screen, right));
                assertSame(previous, screen.placed);
                when(((RecipeBookComponentAccessor) screen.book).convenienceTweaks$lastPlacedRecipe())
                        .thenReturn(next.id()).thenReturn(null);
                assertTrue(click(screen, left));
                assertFalse(press(screen, backspace)); // already showing this recipe
                assertTrue(click(screen, left));
                assertFalse(press(screen, backspace)); // no previous recipe
            }
        }
    }
}
