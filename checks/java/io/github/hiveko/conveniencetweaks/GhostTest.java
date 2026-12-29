package io.github.hiveko.conveniencetweaks;

import java.util.List;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostSlotAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.GhostSlotsAccessor;
import io.github.hiveko.conveniencetweaks.mixin.clienttweaks.RecipeBookComponentAccessor;
import it.unimi.dsi.fastutil.objects.Reference2ObjectOpenHashMap;
import net.minecraft.client.ClientRecipeBook;
import net.minecraft.client.gui.screens.recipebook.*;
import net.minecraft.util.context.ContextMap;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.display.RecipeDisplayEntry;
import net.minecraft.world.item.crafting.display.RecipeDisplayId;
import net.minecraft.world.item.crafting.display.SlotDisplayContext;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class GhostTest extends ClientFixture {
    @Test
    void ghostItemsPutVisibleChoiceFirstAndIgnoreOutput() {
        RecipeBookComponent<?> book = mock(RecipeBookComponent.class, withSettings().extraInterfaces(RecipeBookComponentAccessor.class));
        Slot slot = mock(Slot.class);
        assertTrue(GhostIngredients.ghostItemsIn(null,slot).isEmpty());
        assertTrue(GhostIngredients.ghostItemsIn(book,null).isEmpty());
        assertTrue(GhostIngredients.ghostItemsIn(book,slot).isEmpty());
        GhostSlots slots = mock(GhostSlots.class,withSettings().extraInterfaces(GhostSlotsAccessor.class));
        when(((RecipeBookComponentAccessor) book).convenienceTweaks$ghostSlots()).thenReturn(slots);
        GhostSlotsAccessor access = (GhostSlotsAccessor) slots;
        var entries = new Reference2ObjectOpenHashMap<Slot,Object>();
        doReturn(entries).when(access).convenienceTweaks$ingredients();
        assertTrue(GhostIngredients.ghostItemsIn(book,slot).isEmpty());
        GhostSlotAccessor ghost = mock(GhostSlotAccessor.class);
        entries.put(slot,ghost);
        SlotSelectTime time = mock(SlotSelectTime.class);
        when(access.convenienceTweaks$slotSelectTime()).thenReturn(time);
        ItemStack a = stack(1);
        ItemStack b = stack(2);
        when(ghost.convenienceTweaks$getItem(0)).thenReturn(b);
        when(ghost.convenienceTweaks$items()).thenReturn(List.of(a,b,ItemStack.EMPTY));
        try (var items = mockStatic(ItemStack.class)) {
            items.when(() -> ItemStack.isSameItemSameComponents(any(),any()))
                    .thenAnswer(i -> i.getArgument(0) == i.getArgument(1));
            assertEquals(List.of(b,a), GhostIngredients.ghostItemsIn(book,slot));
        }
        when(ghost.convenienceTweaks$isResultSlot()).thenReturn(true);
        assertTrue(GhostIngredients.ghostItemsIn(book,slot).isEmpty());
        when(slot.hasItem()).thenReturn(true);
        assertTrue(GhostIngredients.ghostItemsIn(book,slot).isEmpty());
    }

    private RecipeDisplayEntry recipe(int index, ItemStack result) {
        RecipeDisplayEntry entry = mock(RecipeDisplayEntry.class);
        when(entry.id()).thenReturn(new RecipeDisplayId(index));
        when(entry.resultItems(any())).thenReturn(List.of(result));
        return entry;
    }

    @Test
    void craftableWinsThenShownThenFirstAlternative() {
        RecipeBookComponent<?> book = mock(RecipeBookComponent.class, withSettings().extraInterfaces(RecipeBookComponentAccessor.class));
        RecipeBookComponentAccessor access = (RecipeBookComponentAccessor) book;
        Level level = mock(Level.class);
        ItemStack a = stack(1);
        ItemStack b = stack(2);
        List<ItemStack> choices = List.of(b,a);
        assertNull(GhostIngredients.recipeFor(null,choices,level));
        assertNull(GhostIngredients.recipeFor(book,null,level));
        assertNull(GhostIngredients.recipeFor(book,List.of(),level));
        assertNull(GhostIngredients.recipeFor(book,choices,null));
        assertNull(GhostIngredients.recipeFor(book,choices,level));
        assertNull(GhostIngredients.find(book,new RecipeDisplayId(1)));
        ClientRecipeBook recipes = mock(ClientRecipeBook.class);
        when(access.convenienceTweaks$book()).thenReturn(recipes);
        var tab = mock(RecipeBookComponent.TabInfo.class);
        when(access.convenienceTweaks$tabInfos()).thenReturn(List.of(tab));
        RecipeCollection collection = mock(RecipeCollection.class);
        when(recipes.getCollection(any())).thenReturn(List.of(collection));
        var unrelated = recipe(0,stack(4));
        var alt = recipe(1,a);
        var shown = recipe(2,b);
        when(collection.getSelectedRecipes(any())).thenReturn(List.of(unrelated,alt,shown));
        assertNull(GhostIngredients.find(null,alt.id()));
        assertNull(GhostIngredients.find(book,null));
        assertNull(GhostIngredients.find(book,new RecipeDisplayId(3)));
        assertEquals(new GhostIngredients.Found(collection,shown.id()),GhostIngredients.find(book,shown.id()));
        ContextMap context = mock(ContextMap.class);
        try (var contexts = mockStatic(SlotDisplayContext.class); var items = mockStatic(ItemStack.class)) {
            contexts.when(() -> SlotDisplayContext.fromLevel(level)).thenReturn(context);
            items.when(() -> ItemStack.isSameItemSameComponents(any(),any()))
                    .thenAnswer(i -> i.getArgument(0) == i.getArgument(1));
            assertEquals(shown.id(), GhostIngredients.recipeFor(book,choices,level).id());
            when(collection.isCraftable(alt.id())).thenReturn(true,false);
            assertEquals(alt.id(), GhostIngredients.recipeFor(book,choices,level).id());
            when(collection.getSelectedRecipes(any())).thenReturn(List.of(alt));
            assertEquals(alt.id(), GhostIngredients.recipeFor(book,choices,level).id());
            assertNull(GhostIngredients.recipeFor(book,List.of(b),level));
        }
    }
}
