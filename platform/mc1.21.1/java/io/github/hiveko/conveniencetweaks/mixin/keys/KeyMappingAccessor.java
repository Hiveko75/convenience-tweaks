package io.github.hiveko.conveniencetweaks.mixin.keys;

import java.util.Map;

import net.minecraft.client.KeyMapping;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

/**
 * 1.21.1: the table that orders the sections of the Controls menu. A section missing from it breaks the sorting, so
 * the mod's own section is added to it ({@code GameCompat.key}). Newer versions register sections instead.
 */
@Mixin(KeyMapping.class)
public interface KeyMappingAccessor {
    @Accessor("CATEGORY_SORT_ORDER")
    static Map<String, Integer> convenienceTweaks$sortOrder() {
        throw new AssertionError();
    }
}
