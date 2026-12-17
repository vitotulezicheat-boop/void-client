package dev.ultimatelarp.client.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.ultimatelarp.client.fx.KnifeView;
import dev.ultimatelarp.client.fx.VoidSettings;
import net.minecraft.client.renderer.FirstPersonHandsAndItemsRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.state.level.FirstPersonHandsAndItemsRenderState;
import net.minecraft.client.renderer.state.level.PlayerRenderState;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(FirstPersonHandsAndItemsRenderer.class)
public class HandRendererMixin {
    @Inject(method = "submitArmWithItem", at = @At("HEAD"), cancellable = true)
    private void voidclient$knife(PlayerRenderState player, FirstPersonHandsAndItemsRenderState hands,
                                  float partialTick, float pitch, InteractionHand hand, float attack,
                                  ItemStack stack, float lowered, PoseStack pose,
                                  SubmitNodeCollector collector, int light, CallbackInfo callback) {
        if (hand != InteractionHand.MAIN_HAND || !VoidSettings.on("knife") || !stack.is(ItemTags.SWORDS)
                || player.avatarRenderState == null) return;
        HumanoidArm arm = player.avatarRenderState.mainArm;
        KnifeView.submit(pose, collector, light, arm, attack, lowered);
        callback.cancel();
    }
}
