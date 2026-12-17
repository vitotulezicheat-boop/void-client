package dev.ultimatelarp.client.mixin;

import dev.ultimatelarp.client.fx.Emotes;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.client.model.player.PlayerModel;
import net.minecraft.client.renderer.entity.state.AvatarRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
public class PlayerModelMixin {
    @Inject(method = "setupAnim(Lnet/minecraft/client/renderer/entity/state/AvatarRenderState;)V", at = @At("TAIL"))
    private void voidclient$emote(AvatarRenderState state, CallbackInfo callback) {
        var player = Minecraft.getInstance().player;
        if (player != null && state.id == player.getId()) Emotes.pose((HumanoidModel<?>) (Object) this);
    }
}
