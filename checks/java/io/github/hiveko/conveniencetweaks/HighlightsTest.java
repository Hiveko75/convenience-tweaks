package io.github.hiveko.conveniencetweaks;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class HighlightsTest extends ClientFixture {
    private Path file;
    private long revision;

    @BeforeEach
    void reset() throws Exception {
        file = config.resolve("convenience-tweaks-highlights.json");
        set(ItemHighlights.class, "loaded", false);
        set(ItemHighlights.class, "lastModified", null);
        set(ItemHighlights.class, "ticks", 0);
        revision = System.currentTimeMillis();
    }

    private void update(String json) throws Exception {
        Files.writeString(file, json);
        Files.setLastModifiedTime(file, FileTime.fromMillis(revision += 2000));
        for (int i = 0; i < 20; i++) ItemHighlights.tick();
    }

    @SuppressWarnings("unchecked")
    private static ItemStack named(String name) {
        ItemStack stack = stack(1);
        Item item = mock(Item.class);
        Holder<Item> holder = mock(Holder.Reference.class);
        when(stack.getItem()).thenReturn(item);
        when(stack.typeHolder()).thenReturn(holder);
        when(holder.getRegisteredName()).thenReturn("minecraft:" + name);
        when(holder.tags()).thenAnswer(call -> Stream.of(ItemTags.PLANKS));
        when(stack.getRarity()).thenReturn(Rarity.RARE);
        return stack;
    }

    private static List<List<Integer>> draw(ItemStack stack, boolean hotbar) {
        List<List<Integer>> rectangles = new ArrayList<>();
        ItemHighlights.draw((left, top, right, bottom, colour) ->
                rectangles.add(List.of(left, top, right, bottom, colour)), stack, 4, 7, hotbar);
        return rectangles;
    }

    @Test
    void defaultsHotReloadAndMalformedFiles() throws Exception {
        assertEquals(-1, ItemHighlights.colourOf(null));
        assertEquals(-1, ItemHighlights.colourOf(ItemStack.EMPTY));
        ItemStack item = named("red_shulker_box");
        ItemHighlights.colourOf(item);
        assertTrue(Files.readString(file).contains("rules"));
        update("""
                {"rules":[{"type":"always","color":"item"}]}
                """);
        assertEquals(0xB02E26, ItemHighlights.colourOf(item));
        assertEquals(0xFFFFFF, ItemHighlights.colourOf(named("stone")));
        ItemStack potion = named("potion");
        PotionContents contents = mock(PotionContents.class);
        when(contents.getColor()).thenReturn(0xFF123456);
        when(potion.get(DataComponents.POTION_CONTENTS)).thenReturn(contents);
        assertEquals(0x123456, ItemHighlights.colourOf(potion));
        update("{");
        assertEquals(-1, ItemHighlights.colourOf(item));
        update("{}");
        assertTrue(draw(item, false).isEmpty());
        update("""
                {"enabled":false,"rules":[{"type":"ALWAYS"}]}
                """);
        assertEquals(-1, ItemHighlights.colourOf(item));
        Files.delete(file);
        for (int i = 0; i < 20; i++) ItemHighlights.tick();
        assertTrue(Files.isRegularFile(file));
    }

    @Test
    void priorityAndHotbarFallbackDetermineExactPixels() throws Exception {
        ItemStack oak = named("oak_planks");
        update("""
                {"enabled":true,"style":"fill_and_border","rules":[
                  {"type":"item_tag","value":"#planks","color":"0x010203","opacity":60},
                  {"type":"item_id","name":"Oak","value":[" oak_planks, , birch_planks","mod:wood"],
                   "color":"#0000ff","priority":8,"enabled":true,"opacity":20,"renderInHotbar":false},
                  {"type":"ALWAYS","priority":99,"enabled":false}]}
                """);
        assertEquals(255, ItemHighlights.colourOf(oak));
        var regular = draw(oak, false);
        assertEquals(5, regular.size());
        assertEquals(List.of(4, 7, 20, 23, 0x330000FF), regular.getFirst());
        assertEquals(List.of(19, 8, 20, 22, 0x660000FF), regular.getLast());
        var hotbar = draw(oak, true);
        assertEquals(0x99010203, hotbar.getFirst().getLast());
        assertEquals(0xFF010203, hotbar.getLast().getLast());
        update("""
                {"style":"border","rules":[{"type":"RARITY","value":"rare","color":42,"opacity":100}]}
                """);
        assertEquals(4, draw(oak, false).size());
        assertEquals(42, ItemHighlights.colourOf(oak));
    }

    @Test
    void invalidRulesAreIsolatedAndDisabledSwitchStopsRendering() throws Exception {
        ItemStack item = named("oak_planks");
        update("""
                {"style":"invalid","rules":[{"type":"BAD"},{"type":"ITEM_ID","value":""},
                  {"type":"HAS_TAG","value":"#logs"},{"type":"always","color":"0X445566"}]}
                """);
        assertEquals(0x445566, ItemHighlights.colourOf(item));
        assertEquals(1, draw(item, true).size());
        update("""
                {"style":" ","rules":[{"type":"ALWAYS","renderInHotbar":true}]}
                """);
        assertEquals(0xFFFFFF, ItemHighlights.colourOf(item));
        TweaksSettings.set(Tweaks.ITEM_HIGHLIGHTS, "false");
        Tweaks.reload();
        assertEquals(-1, ItemHighlights.colourOf(item));
        assertTrue(draw(item, true).isEmpty());
        ItemHighlights.tick();
    }

    @Test
    @SuppressWarnings("unchecked")
    void enchantmentThresholdIncludesStoredBooks() throws Exception {
        update("""
                {"rules":[{"type":"HAS_SPECIFIC_ENCHANTMENT","value":"mending","min_level":2,"color":5},
                  {"type":"HAS_ENCHANTMENT","color":3}]}
                """);
        ItemStack item = named("enchanted_book");
        assertEquals(-1, ItemHighlights.colourOf(item));
        ItemEnchantments enchants = mock(ItemEnchantments.class);
        Holder<Enchantment> mending = mock(Holder.Reference.class);
        when(mending.getRegisteredName()).thenReturn("minecraft:mending");
        var entries = new Object2IntOpenHashMap<Holder<Enchantment>>();
        entries.put(mending, 1);
        when(enchants.entrySet()).thenReturn(entries.object2IntEntrySet());
        when(item.get(DataComponents.STORED_ENCHANTMENTS)).thenReturn(enchants);
        assertEquals(3, ItemHighlights.colourOf(item));
        entries.put(mending, 2);
        assertEquals(5, ItemHighlights.colourOf(item));
        when(item.get(DataComponents.ENCHANTMENTS)).thenReturn(enchants);
        assertEquals(5, ItemHighlights.colourOf(item));
        when(mending.getRegisteredName()).thenReturn("minecraft:unbreaking");
        assertEquals(3, ItemHighlights.colourOf(item));
    }

    @Test
    void classConstantRequiresAnExactLengthAndUtf8Tag() {
        byte[] pool = {0, 1, 0, 2, 65, 66};
        assertTrue(ItemHighlights.hasConstant(pool, "AB"));
        assertFalse(ItemHighlights.hasConstant(pool, "A"));
        pool[1] = 2;
        assertFalse(ItemHighlights.hasConstant(pool, "AB"));
    }

    @Test
    void unreadableRulesRecoverOnNextCheckAndScrollingIsDetected() throws Exception {
        set(ItemHighlights.class, "rules", List.of());
        set(ItemHighlights.class, "fileEnabled", true);
        Files.createDirectory(file);
        ItemStack oak = named("oak_planks");
        assertEquals(-1, ItemHighlights.colourOf(oak));
        assertTrue(Files.isDirectory(file));
        Files.delete(file);
        update("{\"rules\":[{\"type\":\"ALWAYS\",\"color\":7}]}");
        assertEquals(7, ItemHighlights.colourOf(oak));
        for (int i = 0; i < 20; i++) ItemHighlights.tick();
        assertEquals(7, ItemHighlights.colourOf(oak));
        when(loader.isModLoaded("smoothscroll")).thenReturn(true);
        assertEquals(true, call(ItemHighlights.class, "smoothScrollingDrawsOutsideSlots"));
    }

}
