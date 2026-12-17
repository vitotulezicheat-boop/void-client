package dev.ultimatelarp.client.fx;

import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.util.RandomSource;

/** Sky aurora and stars (drawn geometry) plus ambient and trail particles (vanilla particles). */
public final class WorldFx {
    private static final RandomSource RANDOM = RandomSource.create();
    private static final Mesh STARS = stars();

    private WorldFx() {}

    private static ParticleOptions particle(String name) {
        return switch (name) {
            case "Cherry" -> ParticleTypes.CHERRY_LEAVES;
            case "Embers" -> ParticleTypes.SMALL_FLAME;
            case "Flame" -> ParticleTypes.FLAME;
            case "Souls" -> ParticleTypes.SOUL_FIRE_FLAME;
            case "Soul" -> ParticleTypes.SOUL;
            case "Portal" -> ParticleTypes.PORTAL;
            default -> ParticleTypes.END_ROD;
        };
    }

    public static void tick(Minecraft client) {
        var player = client.player;
        var level = client.level;
        if (player == null || level == null || client.isPaused()) return;
        if (VoidSettings.on("ambient")) {
            ParticleOptions type = particle(VoidSettings.get("ambient"));
            for (int i = 0; i < 2; i++) {
                level.addParticle(type, player.getX() + (RANDOM.nextDouble() - .5) * 24,
                        player.getY() + RANDOM.nextDouble() * 9, player.getZ() + (RANDOM.nextDouble() - .5) * 24,
                        0, -.01, 0);
            }
        }
        var velocity = player.getDeltaMovement();
        if (VoidSettings.on("trail") && velocity.x * velocity.x + velocity.z * velocity.z > .003) {
            level.addParticle(particle(VoidSettings.get("trail")), player.getX() + (RANDOM.nextDouble() - .5) * .4,
                    player.getY() + .1, player.getZ() + (RANDOM.nextDouble() - .5) * .4, 0, .01, 0);
        }
    }

    private static Mesh stars() {
        Mesh mesh = new Mesh();
        RandomSource random = RandomSource.create(7);
        for (int i = 0; i < 260; i++) {
            mesh.push().ry(random.nextDouble() * 360).rx(-(12 + random.nextDouble() * 75)).move(0, 0, -100);
            double s = .12 + random.nextDouble() * .3;
            mesh.beam(0xC0FFFFFF, -s,0,0, 0,s,0, s,0,0, 0,-s,0);
            mesh.pop();
        }
        return mesh;
    }

    /** The level pose stack is camera-relative, so the sky stays centred on the viewer. */
    public static void render(LevelRenderContext context) {
        Minecraft client = Minecraft.getInstance();
        String sky = VoidSettings.get("sky");
        if (client.level == null || sky.equals("Off")) return;
        double time = System.nanoTime() / 1e9 % 3600;
        Mesh mesh = new Mesh();
        if (sky.contains("Star")) mesh.quads.addAll(STARS.quads);
        if (sky.contains("Aurora")) aurora(mesh, VoidSettings.accent(), time);
        Draw.mesh(context.poseStack(), context.submitNodeCollector(), mesh, 0xF000F0);
    }

    private static void aurora(Mesh mesh, int accent, double time) {
        for (int ribbon = 0; ribbon < 3; ribbon++) {
            int color = Mesh.alpha(Mesh.mix(accent, 0xFF34F5C5, ribbon / 2.0), 70);
            int fade = Mesh.alpha(color, 0);
            for (int i = 0; i < 40; i++) {
                double[] a = point(ribbon, i, time), b = point(ribbon, i + 1, time);
                double ha = 9 + 7 * Math.abs(Math.sin(i * .37 + time * .7 + ribbon));
                double hb = 9 + 7 * Math.abs(Math.sin((i + 1) * .37 + time * .7 + ribbon));
                mesh.beam(color, a[0],a[1],a[2], b[0],b[1],b[2], b[0],b[1]+hb*.4,b[2], a[0],a[1]+ha*.4,a[2]);
                mesh.beam(Mesh.alpha(fade, 28), a[0],a[1]+ha*.4,a[2], b[0],b[1]+hb*.4,b[2],
                        b[0],b[1]+hb,b[2], a[0],a[1]+ha,a[2]);
            }
        }
    }

    private static double[] point(int ribbon, int i, double time) {
        double angle = Math.toRadians(ribbon * 115 + i * 4.5 + time * 1.5);
        double radius = 62 + ribbon * 9 + Math.sin(i * .28 + time * .5) * 9;
        return new double[]{Math.cos(angle) * radius, 34 + ribbon * 7 + Math.sin(i * .2 + time * .9) * 4, Math.sin(angle) * radius};
    }
}
