package dev.ultimatelarp.client.fx;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Logger;

/** Every visual option, its choices and its saved value. The first choice is the default. */
public final class VoidSettings {
    public record Option(String key, String tab, String title, String hint, List<String> choices) {}

    private static final Map<String, Option> OPTIONS = new LinkedHashMap<>();
    private static final Properties VALUES = new Properties();
    private static Path file;

    static {
        add("wings", "Cosmetics", "Wings", "Animated wings that flap harder when you run", Models.WINGS);
        add("head", "Cosmetics", "Headpiece", "Halo, crest, crown or horns", Models.HEADS);
        add("tail", "Cosmetics", "Tail", "Swaying segmented tail", Models.TAILS);
        add("pet", "Cosmetics", "Pet", "Companion floating by your shoulder", Models.PETS);
        add("orbit", "Effects", "Orbit", "Objects circling your body", Models.ORBITS);
        add("ambient", "Effects", "Ambient Particles", "Particles drifting around you", "Off", "Cherry", "Embers", "Souls", "Portal", "End Rod");
        add("trail", "Effects", "Walk Trail", "Particles left behind your feet", "Off", "End Rod", "Flame", "Soul", "Portal", "Cherry");
        add("sky", "Effects", "Sky Effects", "Aurora and star field above the world", "Off", "Aurora", "Starfield", "Aurora + Stars");
        add("knife", "Knives", "Custom Knife", "Replaces your first-person sword (V to inspect)", Models.KNIVES);
        add("finish", "Knives", "Knife Finish", "Blade colour", "Chrome", "Accent", "Gold", "Blood", "Ice", "Rainbow");
        add("chams", "Style", "Cosmetic Chams", "How your cosmetics are shaded", "Off", "Neon", "Rainbow", "Hologram");
        add("accent", "Style", "Accent Colour", "Theme colour for cosmetics and menu", "Purple", "Cyan", "Pink", "Crimson", "Emerald", "White");
    }

    private VoidSettings() {}

    private static void add(String key, String tab, String title, String hint, String... choices) {
        OPTIONS.put(key, new Option(key, tab, title, hint, List.of(choices)));
    }

    public static List<Option> options() { return List.copyOf(OPTIONS.values()); }

    public static void load(Path path) {
        file = path;
        VALUES.clear();
        if (!Files.exists(path)) return;
        try (var in = Files.newBufferedReader(path)) {
            VALUES.load(in);
        } catch (IOException | IllegalArgumentException exception) {
            Logger.getLogger("VOID").warning("Could not read " + path + ": " + exception.getMessage());
        }
    }

    public static String get(String key) {
        Option option = OPTIONS.get(key);
        String value = VALUES.getProperty(key);
        return value != null && option.choices().contains(value) ? value : option.choices().get(0);
    }

    public static boolean on(String key) { return !"Off".equals(get(key)); }

    public static void set(String key, String value) {
        VALUES.setProperty(key, value);
        if (file == null) return;
        try (var out = Files.newBufferedWriter(file)) {
            VALUES.store(out, "VOID CLIENT visuals");
        } catch (IOException exception) {
            Logger.getLogger("VOID").warning("Could not save " + file + ": " + exception.getMessage());
        }
    }

    public static void cycle(String key, int step) {
        List<String> choices = OPTIONS.get(key).choices();
        set(key, choices.get(Math.floorMod(choices.indexOf(get(key)) + step, choices.size())));
    }

    public static int accent() {
        return switch (get("accent")) {
            case "Cyan" -> 0xFF22D3EE;
            case "Pink" -> 0xFFF472B6;
            case "Crimson" -> 0xFFEF4461;
            case "Emerald" -> 0xFF34D399;
            case "White" -> 0xFFE5E7EB;
            default -> 0xFFA855F7;
        };
    }
}
