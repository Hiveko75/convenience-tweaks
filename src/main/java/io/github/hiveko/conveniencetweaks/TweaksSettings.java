package io.github.hiveko.conveniencetweaks;

import java.io.BufferedWriter;
import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.List;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * The settings file, config/convenience-tweaks.properties: one line per switch, {@code key=true} or
 * {@code key=false} ({@code key_overlay} takes {@code off}, {@code top_left} or {@code top_right}). A missing key
 * normally starts on. PvP mode and See in the dark start off. The game adds missing keys at startup.
 * If the file cannot be read, keep the last working settings and remember changes in memory. Only the
 * switches the player changed are merged into the file once it can be read again.
 */
public final class TweaksSettings {
    private static final Logger LOGGER = LoggerFactory.getLogger("Convenience Tweaks");
    /** Player edits only. Never copy a failed read or a full fallback file over recovered settings. */
    private static final Properties PENDING = new Properties();
    private static Properties props = new Properties();
    // An empty snapshot is valid even after the first read fails.
    private static boolean initialized = false;

    private TweaksSettings() {}

    public static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("convenience-tweaks.properties");
    }

    /** All getters share the same snapshot between reloads. */
    public static synchronized String get(String key, String fallback) {
        if (!initialized) refresh(List.of());
        return props.getProperty(key, fallback);
    }

    /** Keep an unsaved change active across reloads, even when the file is temporarily inaccessible. */
    public static synchronized void set(String key, String value) {
        PENDING.setProperty(key, value == null ? "" : value);
        refresh(List.of());
    }

    static synchronized void writeMissing(List<String> keys) {
        refresh(keys);
    }

    private static void refresh(List<String> keys) {
        Path path = file();
        String original = null;
        Properties current = new Properties();
        try {
            // Only a confirmed missing file is a first run. Preserve a link to a shared config.
            if (!Files.notExists(path, LinkOption.NOFOLLOW_LINKS)) {
                path = path.toRealPath();
                if (!Files.isRegularFile(path)) throw new IOException("Expected a regular settings file");
                original = Files.readString(path, StandardCharsets.UTF_8);
                current.load(new StringReader(original));
            }
        } catch (IOException | IllegalArgumentException | SecurityException e) {
            // Properties.load can fail after reading some of the keys. Discard that partial result.
            props.putAll(PENDING);
            initialized = true;
            LOGGER.warn("Could not read {}. Keeping changes in memory and leaving the file alone.", path, e);
            return;
        }

        current.putAll(PENDING);
        boolean changed = !PENDING.isEmpty();
        for (String key : keys) {
            if (!current.containsKey(key)) {
                current.setProperty(key, Tweaks.defaultValue(key));
                changed = true;
            }
        }
        props = current;
        initialized = true;
        if (!changed) return;
        try {
            write(path, current, original);
            PENDING.clear();
        } catch (IOException | SecurityException e) {
            LOGGER.warn("Could not save {}. Keeping changes in memory until a later save succeeds.", path, e);
        }
    }

    /** Finish and close the new file before replacing a readable, unchanged original. */
    private static void write(Path file, Properties p, String original) throws IOException {
        Files.createDirectories(file.getParent());
        Path temp = Files.createTempFile(file.getParent(), "convenience-tweaks-", ".tmp");
        try {
            try (BufferedWriter w = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                w.write("# Convenience Tweaks: true = on, false = off; key_overlay = off, top_left or top_right."
                        + " Read when the game starts.\n");
                for (String k : Tweaks.KEYS) {
                    if (p.containsKey(k)) w.write(line(k, p.getProperty(k)));
                }
                for (String k : Tweaks.STATES) {
                    if (p.containsKey(k)) w.write(line(k, p.getProperty(k)));
                }
                for (String k : p.stringPropertyNames()) {
                    if (!Tweaks.KEYS.contains(k) && !Tweaks.STATES.contains(k)) w.write(line(k, p.getProperty(k)));
                }
            }
            if (original == null) {
                // Refuse to replace a file another writer created during the first save.
                Files.move(temp, file);
            } else {
                if (!Files.isWritable(file) || !original.equals(Files.readString(file, StandardCharsets.UTF_8))) {
                    throw new IOException("Settings changed or became read-only during save");
                }
                Files.move(temp, file, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            }
        } finally {
            Files.deleteIfExists(temp);
        }
    }

    /**
     * One {@code key=value} line that {@link Properties#load} reads back as the same key and value: backslashes, line
     * breaks and, in the key, the characters that would end it are escaped. The mod's own keys and values need none.
     */
    static String line(String key, String value) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < key.length(); i++) {
            char c = key.charAt(i);
            if (c == '\\' || c == ' ' || c == '=' || c == ':' || c == '#' || c == '!') out.append('\\');
            appendEscaped(out, c);
        }
        out.append('=');
        String v = value.trim();
        for (int i = 0; i < v.length(); i++) {
            char c = v.charAt(i);
            if (c == '\\') out.append('\\');
            appendEscaped(out, c);
        }
        return out.append('\n').toString();
    }

    private static void appendEscaped(StringBuilder out, char c) {
        switch (c) {
            case '\n' -> out.append("\\n");
            case '\r' -> out.append("\\r");
            case '\t' -> out.append("\\t");
            case '\f' -> out.append("\\f");
            default -> out.append(c);
        }
    }
}
