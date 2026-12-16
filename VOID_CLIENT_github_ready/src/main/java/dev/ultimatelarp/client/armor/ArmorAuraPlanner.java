package dev.ultimatelarp.client.armor;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Objects;

/** Renderer-neutral plan for a cosmetic aura applied independently to equipped armor slots. */
public final class ArmorAuraPlanner {
    private ArmorAuraPlanner() {}

    public enum Slot { HELMET, CHESTPLATE, LEGGINGS, BOOTS }
    public enum Style { COSMIC, CYBER, VIOLET_FLAME, ICE, CUSTOM }

    public record Rgb(int red, int green, int blue) {
        public Rgb {
            red = clamp(red, 0, 255); green = clamp(green, 0, 255); blue = clamp(blue, 0, 255);
        }
    }

    /** materialId is deliberately an identifier, not a vanilla-only enum: modded armor is supported. */
    public record EquippedPiece(Slot slot, String materialId, String itemId, boolean enchanted) {
        public EquippedPiece {
            Objects.requireNonNull(slot, "slot");
            materialId = clean(materialId, "unknown");
            itemId = clean(itemId, "unknown");
        }
    }

    public record Config(boolean enabled, Style style, Rgb customColor, float opacity,
                         float glow, float particleDensity, float animationSpeed,
                         boolean helmet, boolean chestplate, boolean leggings, boolean boots,
                         boolean respectVanillaGlint, boolean showParticles) {
        public Config {
            style = style == null ? Style.COSMIC : style;
            customColor = customColor == null ? new Rgb(80, 190, 255) : customColor;
            opacity = clamp(opacity, 0f, 1f);
            glow = clamp(glow, 0f, 2f);
            particleDensity = clamp(particleDensity, 0f, 2f);
            animationSpeed = clamp(animationSpeed, 0f, 4f);
        }
        public boolean allows(Slot slot) {
            return switch (slot) {
                case HELMET -> helmet; case CHESTPLATE -> chestplate;
                case LEGGINGS -> leggings; case BOOTS -> boots;
            };
        }
    }

    public record PiecePass(Slot slot, String materialId, String itemId, Rgb color,
                            float alpha, float glow, float particleDensity,
                            float animationPhase, boolean preserveVanillaGlint,
                            String renderLayer) {}
    public record Frame(List<PiecePass> passes, int skippedDisabledSlots) {
        public Frame { passes = List.copyOf(passes); }
    }

    public static Frame plan(Config config, List<EquippedPiece> equipped, long tick, float partialTick) {
        if (config == null || !config.enabled() || equipped == null || equipped.isEmpty())
            return new Frame(List.of(), equipped == null ? 0 : equipped.size());
        List<PiecePass> passes = new ArrayList<>();
        int skipped = 0;
        float phase = (float) (((tick + clamp(partialTick, 0f, 1f)) * 0.035 * config.animationSpeed()) % 1.0);
        for (EquippedPiece piece : equipped) {
            if (piece == null) continue;
            if (!config.allows(piece.slot())) { skipped++; continue; }
            Rgb color = palette(config.style(), config.customColor(), piece.slot(), phase);
            float slotOffset = piece.slot().ordinal() * 0.1375f;
            passes.add(new PiecePass(piece.slot(), piece.materialId(), piece.itemId(), color,
                    config.opacity(), config.glow(), config.showParticles() ? config.particleDensity() : 0f,
                    (phase + slotOffset) % 1f, config.respectVanillaGlint() && piece.enchanted(),
                    "void_armor_aura_translucent"));
        }
        return new Frame(passes, skipped);
    }

    public static Rgb palette(Style style, Rgb custom, Slot slot, float phase) {
        Objects.requireNonNull(slot, "slot");
        float wave = (float) (0.5 + 0.5 * Math.sin((phase + slot.ordinal() * 0.11) * Math.PI * 2));
        return switch (style == null ? Style.COSMIC : style) {
            case COSMIC -> new Rgb((int)(55 + 55 * wave), (int)(95 + 100 * wave), (int)(205 + 45 * wave));
            case CYBER -> new Rgb(25, (int)(185 + 65 * wave), 255);
            case VIOLET_FLAME -> new Rgb((int)(150 + 90 * wave), 35, 255);
            case ICE -> new Rgb((int)(100 + 80 * wave), (int)(205 + 40 * wave), 255);
            case CUSTOM -> custom == null ? new Rgb(80, 190, 255) : custom;
        };
    }

    private static String clean(String value, String fallback) {
        if (value == null || value.isBlank()) return fallback;
        return value.trim().toLowerCase(Locale.ROOT);
    }
    private static int clamp(int v, int lo, int hi) { return Math.max(lo, Math.min(hi, v)); }
    private static float clamp(float v, float lo, float hi) {
        if (!Float.isFinite(v)) return lo;
        return Math.max(lo, Math.min(hi, v));
    }
}
