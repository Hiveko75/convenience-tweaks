package io.github.hiveko.conveniencetweaks;

import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import io.github.hiveko.conveniencetweaks.mixin.ghast.GhastHintMixin;
import io.github.hiveko.conveniencetweaks.mixin.ghast.GhastRoamingMixin;
import net.minecraft.client.gui.components.AbstractSelectionList;
import net.minecraft.client.resources.language.LanguageManager;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.animal.happyghast.HappyGhast;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.level.Level;
import org.junit.jupiter.api.Test;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class DisplayTest extends ClientFixture {
    @Test
    void fallbackNamesIncludeFormattedArgumentsAndIgnoreMissingKeys() {
        var named = Component.translatable("entry", Component.literal("Stone"), 2);
        try (var languages = mockStatic(SearchLanguages.class)) {
            languages.when(SearchLanguages::others).thenReturn(List.of(Map.of(),Map.of("entry","%s x %s"),
                    Map.of("entry","%d"),Map.of("bare","alternate")));
            assertTrue(StatsSearch.searchText(named).endsWith("\nStone x 2\n%d"));
            assertTrue(StatsSearch.searchText(Component.translatable("bare")).endsWith("\nalternate"));
            named.append("!");
            assertEquals(named.getString(),StatsSearch.searchText(named));
        }
    }

    @Test
    @SuppressWarnings({"rawtypes","unchecked"})
    void filteringDoesNotLoseOriginalRows() {
        AbstractSelectionList list = mock(AbstractSelectionList.class,
                withSettings().extraInterfaces(StatsSearch.SearchableList.class));
        var owner = (StatsSearch.SearchableList) list;
        var rows = new java.util.ArrayList<>(List.of("a","b"));
        when(list.children()).thenReturn(rows);
        List<Object> snapshot = StatsRows.snapshot(owner);
        rows.add("apple");
        var search = new StatsRows(owner);
        rows.clear();
        try {
            assertEquals(List.of("a","apple"),search.filter("A",String.class,false,Component::literal));
            assertEquals(List.of("a","b","apple"),search.filter("",String.class,false,Component::literal));
            assertTrue(search.filter("x",Integer.class,false,i -> Component.literal(i.toString())).isEmpty());
            assertEquals(3,search.filter("x",Integer.class,true,i -> Component.literal(i.toString())).size());
        } finally {
            StatsSearch.reset();
        }
        assertEquals(List.of("a","b"),snapshot);
        StatsRows.show(owner,snapshot);
        verify(list).replaceEntries(snapshot);
        verify(list).setScrollAmount(0);
    }

    @SuppressWarnings("unchecked")
    private static Holder.Reference<Enchantment> enchant(String name,int level) {
        Holder.Reference<Enchantment> ref = mock(Holder.Reference.class);
        Enchantment enchant = mock(Enchantment.class);
        when(ref.value()).thenReturn(enchant);
        when(enchant.getMaxLevel()).thenReturn(level);
        when(enchant.description()).thenReturn(Component.literal(name));
        return ref;
    }

    @Test
    @SuppressWarnings("unchecked")
    void tooltipOrdersByMaxLevelThenNameWithoutFormatting() {
        LanguageManager languages = mock(LanguageManager.class);
        when(mc.getLanguageManager()).thenReturn(languages);
        when(languages.getSelected()).thenReturn("en_us","de");
        HolderLookup.Provider access = mock(HolderLookup.Provider.class);
        HolderLookup.RegistryLookup<Enchantment> lookup = mock(HolderLookup.RegistryLookup.class);
        when(access.lookupOrThrow(Registries.ENCHANTMENT)).thenReturn(lookup);
        var a = enchant("Zebra",5);
        var b = enchant("B",1);
        var c = enchant("  +\u00a7eA",1);
        when(lookup.listElements()).thenAnswer(i -> Stream.of(b,a,c));
        var ordered = EnchantmentOrder.forTooltip(access);
        assertEquals(List.of(a,c,b),ordered.stream().toList());
        assertSame(ordered,EnchantmentOrder.forTooltip(access));
        HolderLookup.Provider missing = mock(HolderLookup.Provider.class);
        when(missing.lookupOrThrow(Registries.ENCHANTMENT)).thenThrow(new IllegalStateException());
        assertNull(EnchantmentOrder.forTooltip(missing));
    }

    @Test
    void onlyPilotGetsHintAndUnsafeMountsMayRoam() throws Exception {
        HappyGhast mount = mock(HappyGhast.class);
        when(player.getVehicle()).thenReturn(mount);
        when(mount.getFirstPassenger()).thenReturn(player);
        when(mount.isWearingBodyArmor()).thenReturn(false,true);
        var hint = mock(GhastHintMixin.class,CALLS_REAL_METHODS);
        String method = "convenienceTweaks$pilotHint";
        assertEquals("vanilla",invoke(GhastHintMixin.class,hint,method,"vanilla"));
        assertEquals("convenience-tweaks.ghast.pilot_hint",invoke(GhastHintMixin.class,hint,method,"vanilla"));
        var goal = mock(GhastRoamingMixin.class,CALLS_REAL_METHODS);
        field(GhastRoamingMixin.class,"ghast").set(goal,mount);
        Level world = mock(Level.class);
        when(mount.level()).thenReturn(world);
        when(mount.isVehicle()).thenReturn(true,false);
        when(mount.isLeashed()).thenReturn(true,false);
        when(mount.isInWater()).thenReturn(true,false);
        when(mount.isInLava()).thenReturn(true,false);
        when(mount.isInWall()).thenReturn(true,false);
        when(mount.isFreezing()).thenReturn(true,false);
        for (int i = 0; i <= 6; i++) {
            var result = new CallbackInfoReturnable<Boolean>("canUse",true,true);
            invoke(GhastRoamingMixin.class,goal,"convenienceTweaks$park",result);
            assertEquals(i < 6,result.getReturnValue());
        }
    }

    @Test
    void allThreeStatTabsRestoreTheirRowsOnClearingTheQuery() throws Exception {
        for (String tab : List.of("General","Mob","Item")) {
            Class<?> type = Class.forName("io.github.hiveko.conveniencetweaks.mixin.stats."+tab+"ListSearchMixin");
            Object screen = mock(type,CALLS_REAL_METHODS);
            String name = tab.equals("General") ? "GeneralEntry" : tab+"Row";
            var row = mock(Class.forName("io.github.hiveko.conveniencetweaks.mixin.stats."+name+"Accessor"));
            try (var rows = mockStatic(StatsRows.class)) {
                rows.when(() -> StatsRows.snapshot((StatsSearch.SearchableList)screen)).thenReturn(List.of(row));
                List<List<Object>> updates = new java.util.ArrayList<>();
                rows.when(() -> StatsRows.show(eq((StatsSearch.SearchableList)screen),anyList()))
                        .thenAnswer(i -> { updates.add(i.getArgument(1)); return null; });
                invoke(type,screen,"convenienceTweaks$keepRows",(Object)null);
                ((StatsSearch.SearchableList)screen).convenienceTweaks$applySearch("");
                assertEquals(List.of(List.of(row)),updates,tab);
            } finally {
                StatsSearch.reset();
            }
        }
    }


    @Test
    void statsFooterMaintainsDoneAndResetsBetweenScreens() throws Exception {
        var type = io.github.hiveko.conveniencetweaks.mixin.stats.StatsScreenSearchMixin.class;
        var screen = mock(type, CALLS_REAL_METHODS);
        var font = mock(net.minecraft.client.gui.Font.class);
        when(font.plainSubstrByWidth(anyString(), anyInt())).thenAnswer(i -> i.getArgument(0));
        when(font.plainSubstrByWidth(anyString(), anyInt(), anyBoolean())).thenAnswer(i -> i.getArgument(0));
        field(net.minecraft.client.gui.screens.Screen.class, "font").set(screen, font);
        var layout = mock(net.minecraft.client.gui.layouts.HeaderAndFooterLayout.class);
        var done = mock(net.minecraft.client.gui.components.Button.class);
        var added = new java.util.ArrayList<net.minecraft.client.gui.layouts.LayoutElement>();
        com.llamalad7.mixinextras.injector.wrapoperation.Operation<net.minecraft.client.gui.layouts.LayoutElement>
                original = args -> {
                    var child = (net.minecraft.client.gui.layouts.LayoutElement) args[1];
                    added.add(child);
                    return child;
                };
        String hook = "convenienceTweaks$addSearchBox";
        StatsSearch.setQuery("previous");
        invoke(type, screen, "convenienceTweaks$newSearch", (Object) null);
        assertEquals("", StatsSearch.query());
        Tweaks.set(Tweaks.STATS_SEARCH, false);
        assertSame(done, invoke(type, screen, hook, layout, done, original));
        assertSame(done, added.getFirst());
        Tweaks.set(Tweaks.STATS_SEARCH, true);
        assertSame(done, invoke(type, screen, hook, layout, done, original));
        verify(done).setWidth(150);
        assertInstanceOf(net.minecraft.client.gui.layouts.LinearLayout.class, added.getLast());
        var changes = new java.util.ArrayList<String>();
        StatsSearch.SearchableList listener = changes::add;
        StatsSearch.register(listener);
        try {
            StatsSearch.setQuery("ore");
            invoke(type, screen, "convenienceTweaks$filterLists", (Object) null);
            assertEquals(List.of("ore", "ore"), changes);
        } finally {
            java.lang.ref.Reference.reachabilityFence(listener);
            StatsSearch.reset();
        }
    }

}
