package io.github.hiveko.conveniencetweaks;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.attribute.FileTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import it.unimi.dsi.fastutil.objects.Object2IntMap;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.alchemy.PotionContents;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.ItemEnchantments;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Item highlights ({@code item_highlights}): chosen items get a coloured background in their slot, in every inventory
 * screen (containers and the creative inventory included) and on the hotbar. Each version draws it right before the
 * slot's item ({@code mixin.highlights}), so the item stays on top.
 * <p>
 * The rules are in config/convenience-tweaks-highlights.json, written from the mod's default file the first time. The
 * file is checked once a second and read again when it changed, so edits show without a restart. Its fields are
 * those of the Highlights mod (name, enabled, color, opacity, priority, renderInHotbar, type, value), so its rules
 * can be copied over; added here: a list of values (comma separated or a JSON array), {@code min_level} for
 * enchantments, {@code "color": "item"} (a potion's own colour, a shulker box's dye colour) and colours written as
 * "#RRGGBB". The first matching rule decides (rules with a higher {@code priority} first, then in file order). A rule
 * that can't be read is skipped and named in the log; the others still work.
 * <p>
 * Styles: {@code FILL} (default: the background alone, at the rule's opacity), {@code FILL_AND_BORDER} (the background
 * and a one-pixel rim at twice that) and {@code BORDER} (the rim alone, at the rule's opacity). The new item frame
 * ({@link NewItemMarks}) lies just outside the slot's 16 by 16 square and pulses in the highlight colour.
 * <p>
 * Cost: nothing while the switch is off or the file has no rules; otherwise, for each drawn slot with an item, the
 * rules are checked in order until one matches (an id or level compare each, a tag rule walks the item's tags).
 */
public final class ItemHighlights {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");
    private static final String FILE_NAME = "convenience-tweaks-highlights.json";
    private static final String DEFAULT_RESOURCE = "/assets/convenience-tweaks/default-highlights.json";
    /** How often the file's modification time is checked, in client ticks: once a second. */
    private static final int CHECK_TICKS = 20;
    /** Colour value meaning "the item's own colour". */
    private static final int ITEM_COLOUR = -1;

    /**
     * Colours of the shulker boxes for {@code "color": "item"}: the game's dye colours (DyeColor's texture colours),
     * and for the plain box a purple close to its texture (picked by eye, not taken from the game).
     */
    private static final Map<String, Integer> SHULKER_COLOURS = Map.ofEntries(
            Map.entry("minecraft:shulker_box", 0x976997),
            Map.entry("minecraft:white_shulker_box", 0xF9FFFE),
            Map.entry("minecraft:orange_shulker_box", 0xF9801D),
            Map.entry("minecraft:magenta_shulker_box", 0xC74EBD),
            Map.entry("minecraft:light_blue_shulker_box", 0x3AB3DA),
            Map.entry("minecraft:yellow_shulker_box", 0xFED83D),
            Map.entry("minecraft:lime_shulker_box", 0x80C71F),
            Map.entry("minecraft:pink_shulker_box", 0xF38BAA),
            Map.entry("minecraft:gray_shulker_box", 0x474F52),
            Map.entry("minecraft:light_gray_shulker_box", 0x9D9D97),
            Map.entry("minecraft:cyan_shulker_box", 0x169C9C),
            Map.entry("minecraft:purple_shulker_box", 0x8932B8),
            Map.entry("minecraft:blue_shulker_box", 0x3C44AA),
            Map.entry("minecraft:brown_shulker_box", 0x835432),
            Map.entry("minecraft:green_shulker_box", 0x5E7C16),
            Map.entry("minecraft:red_shulker_box", 0xB02E26),
            Map.entry("minecraft:black_shulker_box", 0x1D1D21));

    private enum Type { ITEM_ID, HAS_TAG, HAS_ENCHANTMENT, HAS_SPECIFIC_ENCHANTMENT, RARITY, ALWAYS }

    private enum Style { FILL, FILL_AND_BORDER, BORDER }

    private record Rule(String name, int colour, int opacity, int priority, boolean hotbar, Type type,
            List<String> values, int minLevel) {}

    private static volatile List<Rule> rules = List.of();
    private static volatile Style style = Style.FILL;
    private static volatile boolean fileEnabled = true;
    private static boolean loaded = false;
    /** Null until the first read and after a temporary failure. Retry only on the next periodic check. */
    private static FileTime lastModified = null;
    private static int ticks = 0;
    /**
     * The id of each item type as text ("minecraft:diamond"), worked out once: every occupied slot on screen is
     * matched against every rule on every frame, and building the text anew for each rule was most of that work.
     */
    private static final Map<Item, String> IDS = new ConcurrentHashMap<>();
    /** The tags of each item type as text; emptied once a second, because a server or a reload can change tags. */
    private static final Map<Item, List<String>> TAGS = new ConcurrentHashMap<>();
    /** The rarities' names in lower case, as the rule file writes them. */
    private static final String[] RARITIES = rarityNames();

    private static String[] rarityNames() {
        Rarity[] all = Rarity.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].name().toLowerCase(Locale.ROOT);
        return names;
    }

    private ItemHighlights() {}

    /** Every client tick: reads the rule file again when it changed (checked once a second). */
    public static void tick() {
        if (!Tweaks.itemHighlights() || ++ticks % CHECK_TICKS != 0) return;
        TAGS.clear();
        try {
            FileTime now = Files.getLastModifiedTime(file());
            if (!now.equals(lastModified)) load();
        } catch (IOException | SecurityException e) {
            load();
        }
    }

    /**
     * Draws the highlight of a slot's item at (x, y), the item's top left corner, right before the item is drawn.
     * {@code hotbar} is true on the hotbar, where a rule can be left out ({@code renderInHotbar}).
     */
    public static void draw(NewItemMarks.Fill fill, ItemStack stack, int x, int y, boolean hotbar) {
        if (!Tweaks.itemHighlights()) return;
        Rule rule = match(stack, hotbar);
        if (rule == null) return;
        int rgb = colour(rule, stack);
        Style s = style;
        if (s != Style.BORDER) {
            fill.fill(x, y, x + 16, y + 16, argb(rule.opacity(), rgb));
        }
        if (s != Style.FILL) {
            int border = argb(s == Style.BORDER ? rule.opacity() : Math.min(100, rule.opacity() * 2), rgb);
            fill.fill(x, y, x + 16, y + 1, border);
            fill.fill(x, y + 15, x + 16, y + 16, border);
            fill.fill(x, y + 1, x + 1, y + 15, border);
            fill.fill(x + 15, y + 1, x + 16, y + 15, border);
        }
    }

    /**
     * Whether the installed Smooth Scrolling draws rows of the creative item list outside the game's slots.
     * <p>
     * Smooth Scrolling (its versions for 26.1.2 and later) draws some rows of the creative item list itself while the
     * list scrolls. Up to 3.1.2 (26.4), 3.0.3 (26.3) and in its versions for 26.2 and 26.1.2 it draws their items
     * directly, without the game's slot drawing, so those rows would have no highlight while the others have one.
     * With such a build the items of the creative item list get no highlight at all (the hotbar row below them and
     * every other screen keep theirs).
     * <p>
     * From 3.1.3 (26.4) and 3.0.4 (26.3), both of 22 Dec 2026, it draws those rows through the list's own slots,
     * which the highlight hook covers like any other; then this is false and the list is highlighted. The two lines
     * have their own version numbers and more may follow, so the code is asked instead: its creative screen mixin
     * is looked at as a file (nothing is loaded) for the direct item drawing.
     */
    public static final boolean SMOOTH_SCROLLING = smoothScrollingDrawsOutsideSlots();

    private static final String SMOOTH_SCROLLING_CREATIVE =
            "io/github/smajloslovakian/smoothscroll/mixin/client/CreativeScreen/CreativeModeInventoryScreenMixin.class";
    /** The arguments of {@code GuiGraphicsExtractor.item(stack, x, y)}, which that mixin uses only to draw items directly. */
    private static final String DIRECT_ITEM = "(Lnet/minecraft/world/item/ItemStack;II)V";

    private static boolean smoothScrollingDrawsOutsideSlots() {
        if (!FabricLoader.getInstance().isModLoaded("smoothscroll")) return false;
        try (InputStream in = ItemHighlights.class.getClassLoader().getResourceAsStream(SMOOTH_SCROLLING_CREATIVE)) {
            // not found (an older build keeps the class elsewhere) or not readable: as before, no highlights there
            return in == null || hasConstant(in.readAllBytes(), DIRECT_ITEM);
        } catch (IOException e) {
            return true;
        }
    }

    /** True when the class file holds this text as a whole constant (tag, two length bytes, then the text). */
    static boolean hasConstant(byte[] classFile, String name) {
        byte[] text = name.getBytes(StandardCharsets.UTF_8);
        byte[] needle = new byte[text.length + 3];
        needle[0] = 1;
        needle[1] = (byte) (text.length >> 8);
        needle[2] = (byte) text.length;
        System.arraycopy(text, 0, needle, 3, text.length);
        outer:
        for (int i = 0; i + needle.length <= classFile.length; i++) {
            for (int j = 0; j < needle.length; j++) {
                if (classFile[i + j] != needle[j]) continue outer;
            }
            return true;
        }
        return false;
    }

    /** The highlight colour (RGB, no alpha) of an item, or -1 when it has none: the new item frame takes it. */
    public static int colourOf(ItemStack stack) {
        if (!Tweaks.itemHighlights() || stack == null) return -1;
        Rule rule = match(stack, false);
        return rule == null ? -1 : colour(rule, stack);
    }

    private static Rule match(ItemStack stack, boolean hotbar) {
        if (stack == null || stack.isEmpty()) return null;
        if (!loaded) load();
        if (!fileEnabled) return null;
        for (Rule rule : rules) {
            if (hotbar && !rule.hotbar()) continue;
            if (matches(rule, stack)) return rule;
        }
        return null;
    }

    private static boolean matches(Rule rule, ItemStack stack) {
        return switch (rule.type()) {
            case ALWAYS -> true;
            case ITEM_ID -> rule.values().contains(id(stack));
            case HAS_TAG -> hasTag(rule, stack);
            case HAS_ENCHANTMENT -> !enchantments(stack, DataComponents.ENCHANTMENTS).isEmpty()
                    || !enchantments(stack, DataComponents.STORED_ENCHANTMENTS).isEmpty();
            case HAS_SPECIFIC_ENCHANTMENT -> hasEnchantment(rule, enchantments(stack, DataComponents.ENCHANTMENTS))
                    || hasEnchantment(rule, enchantments(stack, DataComponents.STORED_ENCHANTMENTS));
            case RARITY -> rule.values().contains(RARITIES[stack.getRarity().ordinal()]);
        };
    }

    private static ItemEnchantments enchantments(ItemStack stack,
            net.minecraft.core.component.DataComponentType<ItemEnchantments> type) {
        ItemEnchantments found = stack.get(type);
        return found != null ? found : ItemEnchantments.EMPTY;
    }

    private static boolean hasEnchantment(Rule rule, ItemEnchantments enchantments) {
        if (enchantments.isEmpty()) return false;
        for (Object2IntMap.Entry<Holder<Enchantment>> entry : enchantments.entrySet()) {
            if (entry.getIntValue() >= rule.minLevel()
                    && rule.values().contains(entry.getKey().getRegisteredName())) return true;
        }
        return false;
    }

    private static String id(ItemStack stack) {
        Item item = stack.getItem();
        String id = IDS.get(item);
        if (id == null) {
            Holder<Item> holder = GameCompat.itemHolder(stack);
            id = holder.getRegisteredName();
            IDS.put(item, id);
        }
        return id;
    }

    private static boolean hasTag(Rule rule, ItemStack stack) {
        Item item = stack.getItem();
        List<String> tags = TAGS.get(item);
        if (tags == null) {
            tags = GameCompat.itemHolder(stack).tags().map(tag -> tag.location().toString()).toList();
            TAGS.put(item, tags);
        }
        for (String tag : tags) {
            if (rule.values().contains(tag)) return true;
        }
        return false;
    }

    private static int colour(Rule rule, ItemStack stack) {
        if (rule.colour() != ITEM_COLOUR) return rule.colour();
        Integer shulker = SHULKER_COLOURS.get(id(stack));
        if (shulker != null) return shulker;
        PotionContents potion = stack.get(DataComponents.POTION_CONTENTS);
        if (potion != null) return potion.getColor() & 0xFFFFFF;
        return 0xFFFFFF;
    }

    private static int argb(int opacityPercent, int rgb) {
        int alpha = Math.round(Math.clamp(opacityPercent, 0, 100) * 2.55F);
        return alpha << 24 | (rgb & 0xFFFFFF);
    }

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
    }

    /** Reads the rule file, writing the default one first when there is none. */
    private static synchronized void load() {
        Path path = file();
        try {
            if (Files.notExists(path)) writeDefaults(path);
            FileTime modified = Files.getLastModifiedTime(path);
            String json = Files.readString(path, StandardCharsets.UTF_8);
            // An invalid document waits for an edit. A failed read must retry even at the same timestamp.
            lastModified = modified;
            JsonObject root = JsonParser.parseString(json).getAsJsonObject();
            boolean enabled = !root.has("enabled") || root.get("enabled").getAsBoolean();
            Style nextStyle = parseStyle(root.has("style") ? root.get("style").getAsString() : null);
            List<Rule> read = new ArrayList<>();
            JsonArray list = root.has("rules") ? root.getAsJsonArray("rules") : new JsonArray();
            for (int i = 0; i < list.size(); i++) {
                try {
                    Rule rule = parseRule(list.get(i).getAsJsonObject());
                    if (rule != null) read.add(rule);
                } catch (RuntimeException e) {
                    LOGGER.warn("Item highlights: rule {} in {} skipped: {}", i + 1, FILE_NAME, e.getMessage());
                }
            }
            // higher priority first; equal priorities keep their order in the file (the sort is stable)
            read.sort((a, b) -> Integer.compare(b.priority(), a.priority()));
            fileEnabled = enabled;
            style = nextStyle;
            rules = List.copyOf(read);
            LOGGER.info("Item highlights: {} rule(s) read from {}", rules.size(), FILE_NAME);
        } catch (IOException | SecurityException e) {
            if (!loaded || lastModified != null) {
                LOGGER.warn("Item highlights: could not read {}. Will retry on the next file check.", FILE_NAME, e);
            }
            lastModified = null;
        } catch (RuntimeException e) {
            rules = List.of();
            LOGGER.warn("Item highlights: invalid {}. Waiting for an edit. {}", FILE_NAME, e.getMessage());
        }
        loaded = true; // do not retry once per visible slot
    }

    private static void writeDefaults(Path path) throws IOException {
        try (InputStream in = ItemHighlights.class.getResourceAsStream(DEFAULT_RESOURCE)) {
            if (in == null) throw new IOException("default rules missing from the mod");
            Files.createDirectories(path.getParent());
            Path temp = Files.createTempFile(path.getParent(), "convenience-tweaks-highlights-", ".tmp");
            try {
                Files.write(temp, in.readAllBytes());
                Files.move(temp, path);
            } finally {
                Files.deleteIfExists(temp);
            }
        }
    }

    private static Style parseStyle(String text) {
        if (text == null || text.isBlank()) return Style.FILL;
        try {
            return Style.valueOf(text.strip().toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            LOGGER.warn("Item highlights: unknown style '{}', FILL used", text);
            return Style.FILL;
        }
    }

    private static Rule parseRule(JsonObject json) {
        String name = json.has("name") ? json.get("name").getAsString() : "";
        if (json.has("enabled") && !json.get("enabled").getAsBoolean()) return null;
        String typeName = json.get("type").getAsString().strip().toUpperCase(Locale.ROOT);
        Type type = "ITEM_TAG".equals(typeName) ? Type.HAS_TAG : Type.valueOf(typeName);
        List<String> values = parseValues(json, name, type);
        int colour = parseColour(json.has("color") ? json.get("color") : null);
        int opacity = json.has("opacity") ? json.get("opacity").getAsInt() : 30;
        int priority = json.has("priority") ? json.get("priority").getAsInt() : 0;
        boolean hotbar = !json.has("renderInHotbar") || json.get("renderInHotbar").getAsBoolean();
        int minLevel = json.has("min_level") ? json.get("min_level").getAsInt() : 1;
        return new Rule(name, colour, opacity, priority, hotbar, type, List.copyOf(values), minLevel);
    }

    private static List<String> parseValues(JsonObject json, String name, Type type) {
        List<String> values = new ArrayList<>();
        if (json.has("value")) {
            JsonElement value = json.get("value");
            if (value.isJsonArray()) {
                for (JsonElement e : value.getAsJsonArray()) addValues(values, e.getAsString(), type);
            } else {
                addValues(values, value.getAsString(), type);
            }
        }
        if (values.isEmpty() && type != Type.ALWAYS && type != Type.HAS_ENCHANTMENT) {
            throw new IllegalArgumentException("'" + name + "' has no value");
        }
        return values;
    }

    private static void addValues(List<String> values, String text, Type type) {
        for (String part : text.split(",")) {
            String value = part.strip().toLowerCase(Locale.ROOT);
            if (value.startsWith("#")) value = value.substring(1);
            if (value.isEmpty()) continue;
            // ids and tags without a namespace are the game's own
            if (type != Type.RARITY && value.indexOf(':') < 0) value = "minecraft:" + value;
            values.add(value);
        }
    }

    private static int parseColour(JsonElement json) {
        if (json == null) return 0xFFFFFF;
        if (json.isJsonPrimitive() && json.getAsJsonPrimitive().isNumber()) return json.getAsInt() & 0xFFFFFF;
        String text = json.getAsString().strip();
        if (text.equalsIgnoreCase("item")) return ITEM_COLOUR;
        if (text.startsWith("#")) text = text.substring(1);
        if (text.startsWith("0x") || text.startsWith("0X")) text = text.substring(2);
        return Integer.parseInt(text, 16) & 0xFFFFFF;
    }
}
