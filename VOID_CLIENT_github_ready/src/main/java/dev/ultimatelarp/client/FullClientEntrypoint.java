package dev.ultimatelarp.client;

import net.fabricmc.api.ClientModInitializer;

public final class FullClientEntrypoint implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        ClientBootstrap.initialize(Edition.FULL);
    }
}
