package dev.ultimatelarp.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.entity.HumanoidArm;

/** First-person knife with swing and inspect animation. */
public final class KnifeView {
    private static final double INSPECT_SECONDS = 1.8;
    private static long inspectStarted = -1;

    private KnifeView() {}

    public static void inspect() { inspectStarted = System.nanoTime(); }

    public static double inspectProgress() {
        if (inspectStarted < 0) return 0;
        double p = (System.nanoTime() - inspectStarted) / 1e9 / INSPECT_SECONDS;
        if (p >= 1) { inspectStarted = -1; return 0; }
        return p;
    }

    public static int bladeColor(double time) {
        return switch (VoidSettings.get("finish")) {
            case "Accent" -> VoidSettings.accent();
            case "Gold" -> 0xFFE8B84A;
            case "Blood" -> 0xFF9E1B32;
            case "Ice" -> 0xFF9BE8FF;
            case "Rainbow" -> Mesh.hsv(time * .25, .65, 1);
            default -> 0xFFC3C9D9;
        };
    }

    public static void submit(PoseStack pose, SubmitNodeCollector collector, int light, HumanoidArm arm,
                              float attack, float lowered) {
        int side = arm == HumanoidArm.RIGHT ? 1 : -1;
        double time = System.nanoTime() / 1e9;
        double inspect = inspectProgress();
        float show = (float) Math.sin(Math.PI * inspect);
        float slash = (float) Math.sin(Math.sqrt(Math.max(0, attack)) * Math.PI);

        pose.pushPose();
        pose.translate(side * (.48f - show * .22f - slash * .3f),
                -.42f - lowered * .6f + show * .12f + slash * .08f,
                -.72f - slash * .12f);
        pose.rotateDegrees(Axis.YP, side * (-18 + show * 35));
        pose.rotateDegrees(Axis.ZP, side * (22 - show * 30 + slash * 55));
        pose.rotateDegrees(Axis.XP, -14 - slash * 60);
        float unit = .036f;
        pose.scale(unit * side, unit, unit);

        Mesh mesh = new Mesh();
        Models.knife(mesh, VoidSettings.get("knife"), bladeColor(time), VoidSettings.accent(), inspect);
        Draw.mesh(pose, collector, mesh, light);
        pose.popPose();
    }
}
