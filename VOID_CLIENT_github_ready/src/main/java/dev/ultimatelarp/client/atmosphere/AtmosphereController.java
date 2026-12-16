package dev.ultimatelarp.client.atmosphere;

import java.util.Locale;

/**
 * Spatial state engine for VOID CLIENT Atmosphere.
 * Rendering backends consume Frame; this class deliberately owns no Minecraft or GPU objects.
 */
public final class AtmosphereController {
    public record Vec3(double x, double y, double z) {
        public double distanceTo(Vec3 other) {
            double dx = x - other.x, dy = y - other.y, dz = z - other.z;
            return Math.sqrt(dx * dx + dy * dy + dz * dz);
        }
        public Vec3 lerp(Vec3 target, double amount) {
            double t = clamp(amount, 0, 1);
            return new Vec3(x + (target.x - x) * t, y + (target.y - y) * t, z + (target.z - z) * t);
        }
    }

    public record Frame(String style, Vec3 center, double radius, double fadeDistance, double intensity,
                        double starAmount, double bloom, int red, int green, int blue, String blendMode) {}

    private Vec3 worldAnchor;
    private Vec3 travelCenter;
    private String lastWorldKey = "";
    private double travelBlend = 1.0;
    private Frame frame = new Frame("Violet Aurora", new Vec3(0, 0, 0), 32, 16, 0, 1, .5, 130, 70, 255, "Smooth");

    public Frame update(Vec3 player, String worldKey, String application, String style,
                        double radius, double fadeDistance, String blendMode,
                        double starAmount, double bloom, double deltaSeconds) {
        if (player == null) return frame;
        String mode = normalize(application);
        String selectedStyle = normalizeStyle(style);
        double safeRadius = Math.max(1, radius);
        double safeFade = Math.max(0, Math.min(fadeDistance, safeRadius));
        double dt = Math.max(0, Math.min(deltaSeconds, .25));

        if (worldAnchor == null) worldAnchor = player;
        if (travelCenter == null) travelCenter = player;

        if (mode.equals("world area")) {
            // First position becomes the saved world-area anchor. A later explicit reset can change it.
        } else if (mode.equals("travel mode")) {
            String key = worldKey == null ? "" : worldKey;
            if (!key.equals(lastWorldKey)) {
                lastWorldKey = key;
                travelBlend = 0;
            }
            travelCenter = travelCenter.lerp(player, Math.min(1, dt * 3.0));
            travelBlend = Math.min(1, travelBlend + dt * 1.5);
        } else {
            // Around Player and Follow Player are both player-relative, with distinct falloff behavior.
            travelCenter = player;
        }

        Vec3 center = switch (mode) {
            case "world area" -> worldAnchor;
            case "travel mode" -> travelCenter;
            default -> player;
        };
        double distance = player.distanceTo(center);
        double intensity;
        if (mode.equals("follow player") || mode.equals("travel mode")) {
            intensity = 1.0;
        } else if (safeFade == 0) {
            intensity = distance <= safeRadius ? 1.0 : 0.0;
        } else {
            double fadeStart = safeRadius - safeFade;
            intensity = 1.0 - clamp((distance - fadeStart) / safeFade, 0, 1);
        }
        if (mode.equals("travel mode")) intensity *= smoothstep(travelBlend);

        int[] rgb = palette(selectedStyle);
        frame = new Frame(selectedStyle, center, safeRadius, safeFade, intensity,
                clamp(starAmount, 0, 2), clamp(bloom, 0, 1), rgb[0], rgb[1], rgb[2],
                blendMode == null ? "Smooth" : blendMode);
        return frame;
    }

    /** Re-anchor a World Area effect at the player's current location. */
    public void setWorldAnchor(Vec3 position) { if (position != null) worldAnchor = position; }
    public void reset() { worldAnchor = null; travelCenter = null; lastWorldKey = ""; travelBlend = 1; }
    public Frame frame() { return frame; }

    private static String normalize(String value) { return value == null ? "around player" : value.trim().toLowerCase(Locale.ROOT); }
    private static String normalizeStyle(String value) {
        if (value == null) return "Violet Aurora";
        return switch (value.trim().toLowerCase(Locale.ROOT)) {
            case "cyber" -> "Cyber";
            case "gray", "grey" -> "Gray";
            default -> "Violet Aurora";
        };
    }
    private static int[] palette(String style) {
        return switch (style) {
            case "Cyber" -> new int[]{35, 235, 255};
            case "Gray" -> new int[]{150, 158, 170};
            default -> new int[]{130, 70, 255};
        };
    }
    private static double smoothstep(double value) { double t = clamp(value, 0, 1); return t * t * (3 - 2 * t); }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}
