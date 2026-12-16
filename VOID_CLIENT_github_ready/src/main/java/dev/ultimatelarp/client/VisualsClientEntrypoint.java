package dev.ultimatelarp.client;

import net.fabricmc.api.ClientModInitializer;

public final class VisualsClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientBootstrap.initialize(Edition.VISUALS);
    }
}
