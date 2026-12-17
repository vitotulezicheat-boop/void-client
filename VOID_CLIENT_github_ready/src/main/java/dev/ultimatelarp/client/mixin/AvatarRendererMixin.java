package dev.ultimatelarp.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.ultimatelarp.client.fx.Emotes;
import dev.ultimatelarp.client.gui.VoidMenuScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AvatarRenderer.class)
public class AvatarRendererMixin {
    @Inject(method = "setupRotations(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;FF)V",
            at = @At("TAIL"))
    private void voidclient$turn(AvatarRenderState state, PoseStack pose, float bodyRot, float scale,
                                 CallbackInfo callback) {
        var player = Minecraft.getInstance().player;
        if (player == null || state.id != player.getId()) return;
        float turn = Emotes.spin() + VoidMenuScreen.previewTurn();
        if (turn != 0) pose.rotateDegrees(Axis.YP, turn);
        if (Emotes.upsideDown()) {
            pose.translate(0, 1.85f, 0);
            pose.rotateDegrees(Axis.ZP, 180);
        }
    }
}
