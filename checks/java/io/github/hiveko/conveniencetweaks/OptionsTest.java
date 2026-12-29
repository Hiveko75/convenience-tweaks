package io.github.hiveko.conveniencetweaks;

import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import net.minecraft.client.Options;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.Resource;
import net.minecraft.server.packs.resources.ResourceManager;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class OptionsTest extends ClientFixture {
    @Test
    void optionsPreserveForeignKeysWithoutOverwritingCurrentValues() throws Exception {
        var path = config.resolve("options.txt");
        var loaded = Map.of("old","mod:value","current","old");
        UnusedOptions.writeBack(null,loaded);
        UnusedOptions.writeBack(path.toFile(),loaded);
        assertFalse(Files.exists(path));
        Files.write(path,List.of("current:new","blank"));
        UnusedOptions.writeBack(path.toFile(),Map.of());
        UnusedOptions.writeBack(path.toFile(),loaded);
        UnusedOptions.writeBack(path.toFile(),loaded);
        assertEquals(List.of("current:new","blank","old:mod:value"),Files.readAllLines(path));
    }

    @Test
    void languageFallbacksRespectOptOutAndPackPriority() throws Exception {
        when(loader.isModLoaded("languagereload")).thenReturn(true);
        var path = config.resolve("languagereload.json");
        SearchLanguages.recheck();
        assertTrue(SearchLanguages.others().isEmpty());
        for (String invalid : List.of("{","{}","{\"fallbacks\":false}","{\"multilingualItemSearch\":false}")) {
            Files.writeString(path, invalid);
            SearchLanguages.recheck();
            assertTrue(SearchLanguages.others().isEmpty());
        }
        Files.writeString(path,"{\"language\":\"en_us\",\"fallbacks\":[\"\",\"en_us\",\"fr_fr\",\"fr_fr\"]}");
        field(net.minecraft.client.Minecraft.class,"options").set(mc,mock(Options.class));
        field(Options.class,"resourcePacks").set(mc.options,List.of());
        ResourceManager manager = mock(ResourceManager.class);
        when(mc.getResourceManager()).thenReturn(manager);
        Resource broken = mock(Resource.class);
        when(broken.open()).thenThrow(new IOException());
        Resource pack = mock(Resource.class);
        when(pack.open()).thenAnswer(i -> new ByteArrayInputStream("{\"test\":\"rouge\"}".getBytes(StandardCharsets.UTF_8)));
        var id = Identifier.withDefaultNamespace("lang/fr_fr.json");
        when(manager.listResourceStacks(eq("lang"),any())).thenAnswer(i -> {
            Predicate<Identifier> filter = i.getArgument(1);
            assertTrue(filter.test(id));
            assertFalse(filter.test(Identifier.withDefaultNamespace("lang/en_us.json")));
            return Map.of(id,List.of(broken,pack));
        });
        SearchLanguages.recheck();
        try {
            var maps = SearchLanguages.others();
            assertEquals(List.of(Map.of("test","rouge")),maps);
            assertSame(maps,SearchLanguages.others());
            field(Options.class,"resourcePacks").set(mc.options,List.of("extra"));
            assertNotSame(maps,SearchLanguages.others());
            verify(pack,times(2)).open();
        } finally {
            SearchLanguages.recheck();
        }
    }
}
