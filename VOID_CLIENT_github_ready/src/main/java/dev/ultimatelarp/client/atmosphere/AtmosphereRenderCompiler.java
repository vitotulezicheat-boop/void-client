package dev.ultimatelarp.client.atmosphere;

import java.util.ArrayList;
import java.util.List;

/**
 * Compiles the renderer-neutral Atmosphere scene into camera-relative triangle batches.
 * The output is deliberately independent of Minecraft's version-specific GPU API; a
 * version-specific backend can upload these immutable vertices without changing geometry.
 */
public final class AtmosphereRenderCompiler {
    public record Vec3(double x, double y, double z) {
        Vec3 add(Vec3 v) { return new Vec3(x + v.x, y + v.y, z + v.z); }
        Vec3 subtract(Vec3 v) { return new Vec3(x - v.x, y - v.y, z - v.z); }
        Vec3 scale(double s) { return new Vec3(x * s, y * s, z * s); }
        double length() { return Math.sqrt(x*x + y*y + z*z); }
        Vec3 normalized() { double n = length(); return n < 1e-9 ? new Vec3(0, 1, 0) : scale(1 / n); }
        Vec3 cross(Vec3 v) { return new Vec3(y*v.z-z*v.y, z*v.x-x*v.z, x*v.y-y*v.x); }
    }
    public record Camera(Vec3 position, Vec3 right, Vec3 up) {
        public Camera {
            if (position == null || right == null || up == null) throw new IllegalArgumentException("Camera vectors are required");
            right = right.normalized(); up = up.normalized();
        }
    }
    public record Vertex(float x, float y, float z, float red, float green, float blue, float alpha) {}
    public record Batch(String layer, List<Vertex> vertices) {
        public Batch { vertices = List.copyOf(vertices); }
    }
    public record RenderPacket(List<Batch> batches, int vertexCount) {
        public RenderPacket { batches = List.copyOf(batches); }
        public static RenderPacket empty() { return new RenderPacket(List.of(), 0); }
    }

    private AtmosphereRenderCompiler() {}

    public static RenderPacket compile(AtmosphereSceneBuilder.Scene scene, Camera camera) {
        if (scene == null || camera == null || scene.intensity() <= 0) return RenderPacket.empty();
        List<Vertex> stars = new ArrayList<>();
        List<Vertex> cubes = new ArrayList<>();
        List<Vertex> ribbons = new ArrayList<>();
        for (AtmosphereSceneBuilder.Star star : scene.stars()) addBillboard(stars, star.position(), star.size(), star.color(), camera);
        for (AtmosphereSceneBuilder.Cube cube : scene.cubes()) addCube(cubes, cube, camera.position());
        for (AtmosphereSceneBuilder.Ribbon ribbon : scene.aurora()) addRibbon(ribbons, ribbon, camera);
        List<Batch> batches = new ArrayList<>(3);
        int count = 0;
        if (!stars.isEmpty()) { batches.add(new Batch("atmosphere_stars", stars)); count += stars.size(); }
        if (!cubes.isEmpty()) { batches.add(new Batch("atmosphere_cubes", cubes)); count += cubes.size(); }
        if (!ribbons.isEmpty()) { batches.add(new Batch("atmosphere_aurora", ribbons)); count += ribbons.size(); }
        return new RenderPacket(batches, count);
    }

    private static void addBillboard(List<Vertex> out, AtmosphereController.Vec3 world, float size,
                                     AtmosphereSceneBuilder.Color color, Camera camera) {
        Vec3 center = relative(world, camera.position());
        Vec3 right = camera.right().scale(size * .5), up = camera.up().scale(size * .5);
        Vec3 a = center.subtract(right).subtract(up), b = center.add(right).subtract(up);
        Vec3 c = center.add(right).add(up), d = center.subtract(right).add(up);
        quad(out, a, b, c, d, color);
    }

    private static void addCube(List<Vertex> out, AtmosphereSceneBuilder.Cube cube, Vec3 camera) {
        Vec3 center = relative(cube.position(), camera);
        double h = cube.size() * .5;
        double angle = Math.toRadians(cube.rotation());
        double cos = Math.cos(angle), sin = Math.sin(angle);
        Vec3[] p = new Vec3[8];
        for (int i = 0; i < 8; i++) {
            double x = (i & 1) == 0 ? -h : h;
            double y = (i & 2) == 0 ? -h : h;
            double z = (i & 4) == 0 ? -h : h;
            p[i] = center.add(new Vec3(x*cos-z*sin, y, x*sin+z*cos));
        }
        int[][] faces = {{0,1,3,2},{4,6,7,5},{0,4,5,1},{2,3,7,6},{0,2,6,4},{1,5,7,3}};
        for (int[] f : faces) quad(out, p[f[0]], p[f[1]], p[f[2]], p[f[3]], cube.color());
    }

    private static void addRibbon(List<Vertex> out, AtmosphereSceneBuilder.Ribbon ribbon, Camera camera) {
        List<AtmosphereController.Vec3> points = ribbon.points();
        if (points.size() < 2) return;
        double half = Math.max(.001, ribbon.width() * .5);
        for (int i = 0; i < points.size() - 1; i++) {
            Vec3 a = relative(points.get(i), camera.position());
            Vec3 b = relative(points.get(i + 1), camera.position());
            Vec3 tangent = b.subtract(a).normalized();
            Vec3 view = a.add(b).scale(.5).scale(-1).normalized();
            Vec3 side = tangent.cross(view);
            if (side.length() < 1e-6) side = camera.right();
            side = side.normalized().scale(half);
            quad(out, a.subtract(side), a.add(side), b.add(side), b.subtract(side), ribbon.color());
        }
    }

    private static void quad(List<Vertex> out, Vec3 a, Vec3 b, Vec3 c, Vec3 d, AtmosphereSceneBuilder.Color color) {
        triangle(out, a, b, c, color); triangle(out, a, c, d, color);
    }
    private static void triangle(List<Vertex> out, Vec3 a, Vec3 b, Vec3 c, AtmosphereSceneBuilder.Color color) {
        float r = color.red() / 255f, g = color.green() / 255f, bl = color.blue() / 255f;
        out.add(vertex(a, r, g, bl, color.alpha()));
        out.add(vertex(b, r, g, bl, color.alpha()));
        out.add(vertex(c, r, g, bl, color.alpha()));
    }
    private static Vertex vertex(Vec3 p, float r, float g, float b, float a) {
        return new Vertex((float)p.x, (float)p.y, (float)p.z, r, g, b, clamp(a));
    }
    private static Vec3 relative(AtmosphereController.Vec3 p, Vec3 camera) {
        return new Vec3(p.x() - camera.x, p.y() - camera.y, p.z() - camera.z);
    }
    private static float clamp(float a) { return Math.max(0, Math.min(1, a)); }
}
