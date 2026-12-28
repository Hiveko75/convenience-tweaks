package io.github.hiveko.conveniencetweaks;

import java.text.Collator;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

import net.minecraft.client.Minecraft;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.Registries;
import net.minecraft.locale.Language;
import net.minecraft.world.item.enchantment.Enchantment;

/**
 * {@code enchantment_order}: the order of the enchantment lines in item tooltips. The game lists the enchantments of
 * the {@code minecraft:tooltip_order} tag first, in the tag's order, then the rest; the tag comes from the world's or
 * server's data. With this on, the game gets a list of every enchantment the world knows instead, sorted by the
 * highest level it can have (highest first), then by its name in the game's language (alphabetical, as the Better
 * Enchantment Order data pack does in English), so the order is the same on every server. Colour codes and icons that
 * resource packs put in front of the names are left out of the comparison ({@link #sortName}).
 * <p>
 * The sorted list is kept until the world's registries or the game's language (or its texts, after a resource
 * reload) change. Called on the render thread, from {@code mixin.tooltip.EnchantmentOrderMixin}.
 */
public final class EnchantmentOrder {
    private static HolderLookup.Provider cachedRegistries = null;
    private static Language cachedLanguage = null;
    private static HolderSet<Enchantment> cached = null;

    private EnchantmentOrder() {}

    /** Every enchantment of these registries in tooltip order, or null when there is no enchantment registry. */
    public static synchronized HolderSet<Enchantment> forTooltip(HolderLookup.Provider registries) {
        Language language = Language.getInstance();
        if (registries == cachedRegistries && language == cachedLanguage && cached != null) return cached;
        HolderLookup.RegistryLookup<Enchantment> lookup;
        try {
            lookup = registries.lookupOrThrow(Registries.ENCHANTMENT);
        } catch (IllegalStateException e) {
            return null;
        }
        Collator collator = Collator.getInstance(locale());
        collator.setStrength(Collator.SECONDARY);
        Comparator<Holder.Reference<Enchantment>> order = Comparator
                .comparingInt((Holder.Reference<Enchantment> h) -> -h.value().getMaxLevel())
                .thenComparing(h -> sortName(h.value().description().getString()), collator)
                .thenComparing(h -> h.key().toString());
        List<Holder.Reference<Enchantment>> sorted = lookup.listElements().sorted(order).toList();
        cached = HolderSet.direct(sorted);
        cachedRegistries = registries;
        cachedLanguage = language;
        return cached;
    }

    /**
     * The name as it is sorted: without colour codes (\u00a7 and the next character) and without the symbols in front
     * of the first letter or digit. Resource packs such as Blob's Ench Icons put an icon character and colour codes in
     * front of every name; the icons are numbered in English alphabetical order, so sorting by them would ignore the
     * game's language.
     */
    static String sortName(String name) {
        StringBuilder out = new StringBuilder(name.length());
        for (int i = 0; i < name.length(); i++) {
            char c = name.charAt(i);
            if (c == '\u00a7') {
                i++;
                continue;
            }
            if (out.isEmpty() && !Character.isLetterOrDigit(c)) continue;
            out.append(c);
        }
        return out.toString();
    }

    /** The locale of the game's language (en_us becomes en-US), for the alphabetical order of the names. */
    private static Locale locale() {
        String code = Minecraft.getInstance().getLanguageManager().getSelected();
        String[] parts = code.split("_", 2);
        return parts.length == 2 ? Locale.of(parts[0], parts[1].toUpperCase(Locale.ROOT)) : Locale.of(parts[0]);
    }
}
