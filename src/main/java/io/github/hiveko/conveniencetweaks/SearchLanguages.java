package io.github.hiveko.conveniencetweaks;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.Minecraft;
import net.minecraft.locale.Language;
import net.minecraft.server.packs.resources.Resource;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The other languages the statistics search looks in ({@link StatsSearch#searchText}). Only with Language Reload,
 * which lets the player pick fallback languages after the main one, and only while its "Multilingual Search" option
 * (on by default) is on, the same option that makes the creative inventory and the recipe book search in every
 * selected language. The languages are the fallbacks in Language Reload's config, in its order (English is the last
 * one unless the player removed it). Without Language Reload, or with that option off, the search uses only the
 * names as shown.
 *
 * <p>The language files are read from the loaded resources (mods and resource packs, later ones overriding earlier
 * ones, as the game itself loads them) on the first search after the statistics screen opens, and kept until the
 * selected languages or the resource packs change.
 */
final class SearchLanguages {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");

    private static Language language = null;
    private static boolean checked = false;
    private static List<String> codes = List.of();
    private static List<String> loadedFor = null;
    private static List<Map<String, String>> loaded = List.of();

    private SearchLanguages() {}

    /** A new statistics screen: Language Reload's config is read again on the first search. */
    static synchronized void recheck() {
        checked = false;
    }

    /** The translations of each other selected language, in Language Reload's order; empty when there are none. */
    static synchronized List<Map<String, String>> others() {
        // A resource reload can change translations without changing a single pack ID.
        Language current = Language.getInstance();
        if (language != current) {
            language = current;
            loadedFor = null;
            loaded = List.of();
            checked = false;
        }
        if (!checked) {
            checked = true;
            codes = readFallbacks();
        }
        if (codes.isEmpty()) return List.of();
        Minecraft mc = Minecraft.getInstance();
        List<String> key = new ArrayList<>(codes);
        key.add("");
        key.addAll(mc.options.resourcePacks);
        if (!key.equals(loadedFor)) {
            List<Map<String, String>> maps = new ArrayList<>();
            for (String code : codes) maps.add(load(mc, code));
            loaded = maps;
            loadedFor = key;
        }
        return loaded;
    }

    private static List<String> readFallbacks() {
        if (!FabricLoader.getInstance().isModLoaded("languagereload")) return List.of();
        Path file = FabricLoader.getInstance().getConfigDir().resolve("languagereload.json");
        try {
            if (!Files.isRegularFile(file)) return List.of();
            JsonObject config = JsonParser.parseString(Files.readString(file)).getAsJsonObject();
            JsonElement multilingual = config.get("multilingualItemSearch");
            if (multilingual != null && !multilingual.getAsBoolean()) return List.of();
            JsonElement fallbacks = config.get("fallbacks");
            if (fallbacks == null || !fallbacks.isJsonArray()) return List.of();
            String main = config.has("language") ? config.get("language").getAsString() : "";
            List<String> result = new ArrayList<>();
            for (JsonElement e : (JsonArray) fallbacks) {
                String code = e.getAsString();
                if (!code.isEmpty() && !code.equals(main) && !result.contains(code)) result.add(code);
            }
            return result;
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not read Language Reload's selected languages from {}", file, e);
            return List.of();
        }
    }

    private static Map<String, String> load(Minecraft mc, String code) {
        Map<String, String> map = new HashMap<>();
        String path = "lang/" + code + ".json";
        var stacks = mc.getResourceManager().listResourceStacks("lang", id -> id.getPath().equals(path));
        for (List<Resource> stack : stacks.values()) {
            for (Resource resource : stack) {
                try (InputStream in = resource.open()) {
                    Language.loadFromJson(in, map::put);
                } catch (IOException | RuntimeException e) {
                    LOGGER.warn("Could not read {} from {}", path, resource.sourcePackId(), e);
                }
            }
        }
        return map;
    }
}
