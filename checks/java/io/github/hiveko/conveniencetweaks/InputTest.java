package io.github.hiveko.conveniencetweaks;

import java.lang.reflect.Method;
import java.util.List;

import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.AbstractRecipeBookScreenAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostIngredientsMixin;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeBookComponentAccessor;
import io.github.hiveko.conveniencetweaks.mixin.newitems.NewItemClickMixin;
import net.minecraft.SharedConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.server.Bootstrap;
import org.junit.jupiter.api.BeforeAll;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.recipebook.RecipeBookComponent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import org.junit.jupiter.api.Test;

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
            for (int button = 0; button < 3; button++) {
                MouseButtonEvent event = new MouseButtonEvent(8, 12, new MouseButtonInfo(button, 0));
                assertSame(slot, handle.invoke(click, slot, event));
            }
            marks.verify(() -> NewItemMarks.clicked(slot), times(2));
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
            MouseButtonEvent event = new MouseButtonEvent(2, 4, new MouseButtonInfo(0, 1));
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
}
