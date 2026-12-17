package dev.ultimatelarp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.resources.Identifier;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Locale;
import java.util.logging.Logger;

public final class ClientBootstrap {
    private static final Logger LOGGER = Logger.getLogger("ULTIMATE_LARP_CLIENT");
    private static ModuleRuntime runtime;
    private static boolean hooksRegistered;

    private ClientBootstrap() {}

    public static void initialize(Edition edition) {
        try {
            var catalogue = ModuleCatalog.load();
            var registry = new ModuleRegistry(edition, catalogue);
            Path configDirectory = FabricLoader.getInstance().getConfigDir()
                    .resolve("ultimate-larp")
                    .resolve(edition.name().toLowerCase(Locale.ROOT));
            Files.createDirectories(configDirectory);
            var stateStore = new ModuleStateStore(configDirectory.resolve("modules.properties"));
            stateStore.load();
            runtime = new ModuleRuntime(registry, stateStore);
            BasicFeatureAdapters.register(runtime);
            HudVisualAdapters.register();
            dev.ultimatelarp.client.atmosphere.AtmosphereRuntimeAdapter.register(runtime);

            if (!hooksRegistered) {
                var category = registerMenuKey();
                dev.ultimatelarp.client.fx.VoidFx.register(configDirectory, category);
                hooksRegistered = true;
            }

            LOGGER.info(() -> "Loaded " + registry.all().size() + " catalogue entries for " + edition
                    + " (Nova=" + registry.countForCollection("NOVA")
                    + ", Bunny=" + registry.countForCollection("BUNNY") + ").");
            LOGGER.info("Module browser and persistent toggle runtime initialized. Feature adapters are being implemented in stages.");
        } catch (IOException | RuntimeException exception) {
            LOGGER.severe("VOID CLIENT failed to initialize: " + exception.getMessage());
            throw new IllegalStateException("VOID CLIENT bootstrap failed", exception);
        }
    }

    private static KeyMapping.Category registerMenuKey() {
        KeyMapping.Category category = KeyMapping.Category.register(
                Identifier.fromNamespaceAndPath("ultimate_larp", "main"));
        KeyMapping openMenu = KeyMappingHelper.registerKeyMapping(new KeyMapping(
                "key.ultimate_larp.open_menu", InputConstants.Type.KEYBOARD,
                InputConstants.getKey("key.keyboard.right.shift").getValue(), category));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (openMenu.consumeClick()) {
                ModuleRuntime active = runtime;
                if (active != null) client.gui.setScreen(new dev.ultimatelarp.client.gui.VoidMenuScreen(active, client.gui.screen()));
            }
        });
        return category;
    }

    public static ModuleRuntime runtime() { return runtime; }
}
