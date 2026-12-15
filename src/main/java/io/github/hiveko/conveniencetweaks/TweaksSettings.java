package io.github.hiveko.conveniencetweaks;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The settings file, config/convenience-tweaks.properties: one line per switch, {@code key=true} or
 * {@code key=false} ({@code key_overlay} takes {@code off}, {@code top_left} or {@code top_right}). A missing key
 * counts as on (top_left). The first time the game starts the file is written with every
 * switch, so the switches can be found and changed by hand; later only keys that are missing are added, the
 * player's own values and comments stay as they are.
 */
public final class TweaksSettings {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");
    private static Properties props;

    private TweaksSettings() {}

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("convenience-tweaks.properties");
    }

    /** The value of a key, or the fallback when the key is not in the file. */
    public static synchronized String get(String key, String fallback) {
        return load().getProperty(key, fallback);
    }

    /** Sets a key and writes the file. */
    public static synchronized void set(String key, String value) {
        Properties p = load();
        p.setProperty(key, value == null ? "" : value);
        write(p);
    }

    /** Adds the keys that are not in the file yet, switched on ({@link Tweaks#defaultValue}). */
    static synchronized void writeMissing(List<String> keys) {
        Properties p = load();
        boolean missing = false;
        for (String k : keys) {
            if (!p.containsKey(k)) {
                p.setProperty(k, Tweaks.defaultValue(k));
                missing = true;
            }
        }
        if (missing) write(p);
    }

    private static Properties load() {
        Properties loaded = new Properties();
        Path file = file();
        if (Files.isRegularFile(file)) {
            try (InputStream in = Files.newInputStream(file)) {
                loaded.load(in);
            } catch (IOException e) {
                LOGGER.warn("Could not read {}", file, e);
            }
        }
        props = loaded;
        return props;
    }

    /** Writes the file in the switches' order, with a short explanation, keeping keys the mod does not know. */
    private static void write(Properties p) {
        Path file = file();
        try {
            Files.createDirectories(file.getParent());
            try (BufferedWriter w = Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {
                w.write("# Convenience Tweaks: true = on, false = off; key_overlay = off, top_left or top_right."
                        + " Read when the game starts.\n");
                for (String k : Tweaks.KEYS) {
                    if (p.containsKey(k)) w.write(k + "=" + p.getProperty(k).trim() + "\n");
                }
                for (String k : Tweaks.STATES) {
                    if (p.containsKey(k)) w.write(k + "=" + p.getProperty(k).trim() + "\n");
                }
                for (String k : p.stringPropertyNames()) {
                    if (!Tweaks.KEYS.contains(k) && !Tweaks.STATES.contains(k)) {
                        w.write(k + "=" + p.getProperty(k).trim() + "\n");
                    }
                }
            }
        } catch (IOException e) {
            LOGGER.warn("Could not write {}", file, e);
        }
    }
}
