package dev.ultimatelarp.client.fx;

import com.mojang.blaze3d.platform.InputConstants;
import dev.ultimatelarp.client.gui.EmoteWheelScreen;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.LivingEntityRenderLayerRegistrationCallback;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.renderer.entity.player.AvatarRenderer;

import java.nio.file.Path;

/** Wires the visual effects into the game. */
public final class VoidFx {
    private VoidFx() {}

    public static void register(Path configDirectory, KeyMapping.Category category) {
        VoidSettings.load(configDirectory.resolve("visuals.properties"));
        LivingEntityRenderLayerRegistrationCallback.EVENT.register((type, renderer, helper, context) -> {
            if (renderer instanceof AvatarRenderer<?> avatar) helper.register(new CosmeticLayer(avatar));
        });
        LevelRenderEvents.COLLECT_SUBMITS.register(WorldFx::render);
        KeyMapping wheel = key("emote_wheel", "key.keyboard.g", category);
        KeyMapping inspect = key("inspect", "key.keyboard.v", category);
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (wheel.consumeClick()) client.gui.setScreen(new EmoteWheelScreen());
            while (inspect.consumeClick()) KnifeView.inspect();
            Emotes.tick(client);
            WorldFx.tick(client);
        });
    }

    private static KeyMapping key(String name, String fallback, KeyMapping.Category category) {
        return KeyMappingHelper.registerKeyMapping(new KeyMapping("key.ultimate_larp." + name,
                InputConstants.Type.KEYBOARD, InputConstants.getKey(fallback).getValue(), category));
    }
}
