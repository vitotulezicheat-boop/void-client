package dev.ultimatelarp.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.rendertype.RenderTypes;
import net.minecraft.resources.Identifier;

/** Hands a Mesh to Minecraft's submit pipeline. */
public final class Draw {
    private static final Identifier WHITE = Identifier.fromNamespaceAndPath("ultimate_larp", "textures/white.png");
    private static final int FULL_BRIGHT = 0xF000F0;
    private static final int NO_OVERLAY = 0x000A0000;

    private Draw() {}

    /** Applies the selected chams style; time drives the animated ones. */
    public static void chams(Mesh mesh, String style, int accent, double time) {
        if (style.equals("Off")) return;
        for (int i = 0; i < mesh.quads.size(); i++) {
            Mesh.Quad q = mesh.quads.get(i);
            int color = switch (style) {
                case "Neon" -> Mesh.mix(accent, 0xFFFFFFFF, .5 + .5 * Math.sin(time * 3 + q.xyz()[1] * .35) - .35);
                case "Rainbow" -> Mesh.hsv(time * .2 + q.xyz()[1] * .025 + q.xyz()[0] * .012, .7, 1);
                default -> Mesh.alpha(Mesh.mix(accent, 0xFF7DF9FF, .6), 110);
            };
            mesh.quads.set(i, new Mesh.Quad(q.xyz(), color, true, style.equals("Hologram")));
        }
    }

    /** The pose stack must already be in mesh units. */
    public static void mesh(PoseStack pose, SubmitNodeCollector collector, Mesh mesh, int light) {
        collector.submitCustomGeometry(pose, RenderTypes.entityCutout(WHITE), (p, buffer) -> {
            for (Mesh.Quad q : mesh.quads) if (!q.additive()) emit(p, buffer, q, q.glow() ? FULL_BRIGHT : light);
        });
        if (mesh.quads.stream().noneMatch(Mesh.Quad::additive)) return;
        collector.submitCustomGeometry(pose, RenderTypes.lightning(), (p, buffer) -> {
            for (Mesh.Quad q : mesh.quads) {
                if (!q.additive()) continue;
                float[] v = q.xyz();
                for (int i = 0; i < 4; i++) buffer.addVertex(p, v[i*3], v[i*3+1], v[i*3+2]).setColor(q.argb());
                for (int i = 3; i >= 0; i--) buffer.addVertex(p, v[i*3], v[i*3+1], v[i*3+2]).setColor(q.argb());
            }
        });
    }

    private static void emit(PoseStack.Pose pose, VertexConsumer buffer, Mesh.Quad q, int light) {
        float[] v = q.xyz();
        float ux = v[6]-v[0], uy = v[7]-v[1], uz = v[8]-v[2];
        float wx = v[9]-v[3], wy = v[10]-v[4], wz = v[11]-v[5];
        float nx = uy*wz - uz*wy, ny = uz*wx - ux*wz, nz = ux*wy - uy*wx;
        float length = (float) Math.sqrt(nx*nx + ny*ny + nz*nz);
        if (length < 1e-6f) return;
        nx /= length; ny /= length; nz /= length;
        for (int i = 0; i < 4; i++) {
            buffer.addVertex(pose, v[i*3], v[i*3+1], v[i*3+2]).setColor(q.argb()).setUv(.5f, .5f)
                    .setOverlay(NO_OVERLAY).setLight(light).setNormal(pose, nx, ny, nz);
        }
    }
}
