package io.github.hiveko.conveniencetweaks;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.StandardOpenOption;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Keep unused options ({@code keep_unused_options}): the game writes options.txt from the options it knows, so lines
 * that no installed mod reads (the keys and settings of a mod that is removed for now, or not part of this edition)
 * are lost on the first save. With the switch on they are written back: the options as the game loaded them, after
 * its own version upgrade of the file (so a renamed option is not kept under its old name as well), are compared with
 * the file the game has just saved, and every loaded key the save did not write is appended with its loaded text
 * ({@code mixin.options.KeepUnusedOptionsMixin}). The game saves synchronously, so the file is complete when this
 * runs; it reads and appends a few kilobytes, only when options are saved.
 */
public final class UnusedOptions {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");

    private UnusedOptions() {}

    /** Appends the loaded options that the save just left out. */
    public static void writeBack(File optionsFile, Map<String, String> loaded) {
        if (loaded.isEmpty() || optionsFile == null || !optionsFile.isFile()) return;
        try {
            List<String> saved = Files.readAllLines(optionsFile.toPath(), StandardCharsets.UTF_8);
            Set<String> savedKeys = new HashSet<>();
            for (String line : saved) {
                int colon = line.indexOf(':');
                if (colon > 0) savedKeys.add(line.substring(0, colon));
            }
            StringBuilder missing = new StringBuilder();
            int count = 0;
            for (Map.Entry<String, String> entry : loaded.entrySet()) {
                if (savedKeys.contains(entry.getKey())) continue;
                missing.append(entry.getKey()).append(':').append(entry.getValue()).append(System.lineSeparator());
                count++;
            }
            if (count == 0) return;
            Files.writeString(optionsFile.toPath(), missing, StandardCharsets.UTF_8, StandardOpenOption.APPEND);
            LOGGER.debug("Kept {} unused options.txt lines", count);
        } catch (IOException | RuntimeException e) {
            LOGGER.warn("Could not keep the unused lines of options.txt", e);
        }
    }
}
