package dev.ultimatelarp.client.atmosphere;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

/**
 * Builds deterministic, renderer-neutral world-space primitives for Atmosphere.
 * A Minecraft render backend can turn these into stars, floating cubes and aurora ribbons.
 * No Minecraft or GPU objects are created here, so the geometry can be regression-tested alone.
 */
public final class AtmosphereSceneBuilder {
    public record Color(int red, int green, int blue, float alpha) {}
    public record Star(AtmosphereController.Vec3 position, float size, Color color) {}
    public record Cube(AtmosphereController.Vec3 position, float size, float rotation, Color color) {}
    public record Ribbon(List<AtmosphereController.Vec3> points, float width, Color color) {
        public Ribbon { points = List.copyOf(points); }
    }
    public record Scene(List<Star> stars, List<Cube> cubes, List<Ribbon> aurora,
                        AtmosphereController.Vec3 center, double radius, double intensity) {
        public Scene {
            stars = List.copyOf(stars);
            cubes = List.copyOf(cubes);
            aurora = List.copyOf(aurora);
        }
        public static Scene empty(AtmosphereController.Frame frame) {
            return new Scene(List.of(), List.of(), List.of(), frame.center(), frame.radius(), 0);
        }
    }

    private static final int MAX_STARS = 240;
    private static final int CUBE_COUNT = 18;
    private static final int RIBBON_COUNT = 3;
    private static final int RIBBON_SEGMENTS = 48;

    private AtmosphereSceneBuilder() {}

    public static Scene build(AtmosphereController.Frame frame, String worldKey) {
        if (frame == null || frame.center() == null || frame.intensity() <= 0 || frame.radius() <= 0) {
            return frame == null ? null : Scene.empty(frame);
        }
        long seed = stableSeed(frame, worldKey);
        Random random = new Random(seed);
        double radius = Math.max(1, frame.radius());
        float sceneAlpha = (float) clamp(frame.intensity(), 0, 1);
        Color base = new Color(frame.red(), frame.green(), frame.blue(), sceneAlpha);

        int starCount = (int) Math.round(MAX_STARS * clamp(frame.starAmount(), 0, 2));
        List<Star> stars = new ArrayList<>(starCount);
        for (int i = 0; i < starCount; i++) {
            AtmosphereController.Vec3 offset = randomSphere(random, radius * .96);
            double distance = length(offset);
            float fade = radialFade(distance, radius, frame.fadeDistance());
            float alpha = sceneAlpha * fade * (.55f + random.nextFloat() * .45f);
            if (alpha <= .005f) continue;
            float size = .035f + random.nextFloat() * .105f;
            stars.add(new Star(add(frame.center(), offset), size,
                    new Color(frame.red(), frame.green(), frame.blue(), alpha)));
        }

        List<Cube> cubes = new ArrayList<>(CUBE_COUNT);
        for (int i = 0; i < CUBE_COUNT; i++) {
            AtmosphereController.Vec3 offset = randomSphere(random, radius * .78);
            float fade = radialFade(length(offset), radius, frame.fadeDistance());
            float alpha = sceneAlpha * fade * .62f;
            if (alpha <= .005f) continue;
            cubes.add(new Cube(add(frame.center(), offset), .18f + random.nextFloat() * .48f,
                    random.nextFloat() * 360f,
                    new Color(frame.red(), frame.green(), frame.blue(), alpha)));
        }

        List<Ribbon> ribbons = new ArrayList<>(RIBBON_COUNT);
        for (int ribbonIndex = 0; ribbonIndex < RIBBON_COUNT; ribbonIndex++) {
            List<AtmosphereController.Vec3> points = new ArrayList<>(RIBBON_SEGMENTS + 1);
            double phase = ribbonIndex * (Math.PI * 2 / RIBBON_COUNT);
            double height = radius * (.12 + ribbonIndex * .045);
            for (int segment = 0; segment <= RIBBON_SEGMENTS; segment++) {
                double t = segment / (double) RIBBON_SEGMENTS;
                double angle = t * Math.PI * 2 + phase;
                double radial = radius * (.42 + .18 * Math.sin(t * Math.PI * 4 + phase));
                double y = height + Math.sin(t * Math.PI * 6 + phase) * radius * .055;
                points.add(new AtmosphereController.Vec3(
                        frame.center().x() + Math.cos(angle) * radial,
                        frame.center().y() + y,
                        frame.center().z() + Math.sin(angle) * radial));
            }
            float bloomScale = (float) (.55 + clamp(frame.bloom(), 0, 1) * .9);
            ribbons.add(new Ribbon(points, (float) (radius * .012 * bloomScale),
                    new Color(frame.red(), frame.green(), frame.blue(), sceneAlpha * .42f)));
        }
        return new Scene(stars, cubes, ribbons, frame.center(), radius, sceneAlpha);
    }

    private static AtmosphereController.Vec3 randomSphere(Random random, double radius) {
        double z = random.nextDouble() * 2 - 1;
        double angle = random.nextDouble() * Math.PI * 2;
        double ring = Math.sqrt(Math.max(0, 1 - z * z));
        double distance = radius * Math.cbrt(random.nextDouble());
        return new AtmosphereController.Vec3(Math.cos(angle) * ring * distance,
                z * distance, Math.sin(angle) * ring * distance);
    }

    private static float radialFade(double distance, double radius, double fadeDistance) {
        if (fadeDistance <= 0) return distance <= radius ? 1f : 0f;
        double start = Math.max(0, radius - Math.min(radius, fadeDistance));
        double t = clamp((radius - distance) / Math.max(.0001, radius - start), 0, 1);
        return (float) (t * t * (3 - 2 * t));
    }

    private static AtmosphereController.Vec3 add(AtmosphereController.Vec3 a, AtmosphereController.Vec3 b) {
        return new AtmosphereController.Vec3(a.x() + b.x(), a.y() + b.y(), a.z() + b.z());
    }
    private static double length(AtmosphereController.Vec3 v) { return Math.sqrt(v.x()*v.x() + v.y()*v.y() + v.z()*v.z()); }
    private static long stableSeed(AtmosphereController.Frame frame, String worldKey) {
        long seed = worldKey == null ? 0 : worldKey.hashCode();
        seed = seed * 31 + frame.style().hashCode();
        return seed;
    }
    private static double clamp(double value, double min, double max) { return Math.max(min, Math.min(max, value)); }
}
