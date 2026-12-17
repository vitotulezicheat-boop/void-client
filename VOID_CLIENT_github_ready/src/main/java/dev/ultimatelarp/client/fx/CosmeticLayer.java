package dev.ultimatelarp.client.fx;

import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;

/** Draws the local player's cosmetics on top of the player model. */
public final class CosmeticLayer extends RenderLayer<AvatarRenderState, PlayerModel> {
    public CosmeticLayer(RenderLayerParent<AvatarRenderState, PlayerModel> parent) {
        super(parent);
    }

    @Override
    public void submit(PoseStack pose, SubmitNodeCollector collector, int light, AvatarRenderState state,
                       float yaw, float pitch) {
        var player = Minecraft.getInstance().player;
        if (player == null || state.id != player.getId() || state.isInvisible) return;
        double time = state.ageInTicks / 20.0;
        double move = Math.min(1, state.walkAnimationSpeed);
        int accent = VoidSettings.accent();
        String chams = VoidSettings.get("chams");

        Mesh body = new Mesh();
        Models.body(body, VoidSettings.get("wings"), VoidSettings.get("tail"), VoidSettings.get("orbit"), accent, time, move);
        Models.pet(body, VoidSettings.get("pet"), accent, time);
        Draw.chams(body, chams, accent, time);
        pose.pushPose();
        getParentModel().body.translateAndRotate(pose);
        pose.scale(1 / 16f, -1 / 16f, 1 / 16f);
        Draw.mesh(pose, collector, body, light);
        pose.popPose();

        Mesh head = new Mesh();
        Models.head(head, VoidSettings.get("head"), accent, time);
        if (head.quads.isEmpty()) return;
        Draw.chams(head, chams, accent, time);
        pose.pushPose();
        getParentModel().head.translateAndRotate(pose);
        pose.scale(1 / 16f, -1 / 16f, 1 / 16f);
        Draw.mesh(pose, collector, head, light);
        pose.popPose();
    }
}
