package dev.ultimatelarp.gametest;

import dev.ultimatelarp.client.ClientBootstrap;
import dev.ultimatelarp.client.fx.Emotes;
import dev.ultimatelarp.client.fx.KnifeView;
import dev.ultimatelarp.client.fx.VoidSettings;
import dev.ultimatelarp.client.gui.EmoteWheelScreen;
import dev.ultimatelarp.client.gui.VoidMenuScreen;
import net.fabricmc.fabric.api.client.gametest.v1.FabricClientGameTest;
import net.fabricmc.fabric.api.client.gametest.v1.context.ClientGameTestContext;
import net.fabricmc.fabric.api.client.gametest.v1.context.TestSingleplayerContext;
import net.minecraft.client.CameraType;

/** Boots a world, turns features on and screenshots them. */
@SuppressWarnings("UnstableApiUsage")
public final class VisualsGameTest implements FabricClientGameTest {
    @Override
    public void runTest(ClientGameTestContext context) {
        try (TestSingleplayerContext world = context.worldBuilder().create()) {
            world.getClientWorld().waitForChunksRender();
            world.getServer().runCommand("time set 13000");
            world.getServer().runCommand("give @a minecraft:netherite_sword");
            context.waitTicks(40);

            int knife = 0;
            for (String style : new String[]{"Karambit", "Butterfly", "M9 Bayonet"}) {
                context.runOnClient(client -> VoidSettings.set("knife", style));
                context.waitTicks(20);
                context.takeScreenshot("knife" + knife++);
            }
            context.runOnClient(client -> KnifeView.inspect());
            context.waitTicks(8);
            context.takeScreenshot("knife-inspect");

            context.runOnClient(client -> {
                VoidSettings.set("wings", "Seraph");
                VoidSettings.set("head", "Halo");
                VoidSettings.set("pet", "Void Drake");
                VoidSettings.set("sky", "Aurora + Stars");
                client.options.setCameraType(CameraType.THIRD_PERSON_BACK);
            });
            context.waitTicks(30);
            context.takeScreenshot("wings-seraph");
            context.runOnClient(client -> {
                VoidSettings.set("wings", "Dragon");
                VoidSettings.set("head", "Aether Crest");
                VoidSettings.set("tail", "Devil");
                VoidSettings.set("orbit", "Shards");
                client.options.setCameraType(CameraType.THIRD_PERSON_FRONT);
            });
            context.waitTicks(30);
            context.takeScreenshot("wings-dragon-front");

            context.runOnClient(client -> Emotes.play("Dab"));
            context.waitTicks(10);
            context.takeScreenshot("emote-dab");

            context.runOnClient(client -> client.gui.setScreen(new VoidMenuScreen(ClientBootstrap.runtime(), null)));
            context.waitTicks(15);
            context.takeScreenshot("menu");
            context.runOnClient(client -> client.gui.setScreen(new EmoteWheelScreen()));
            context.waitTicks(10);
            context.takeScreenshot("emote-wheel");
            context.runOnClient(client -> client.gui.setScreen(null));
        }
    }
}
