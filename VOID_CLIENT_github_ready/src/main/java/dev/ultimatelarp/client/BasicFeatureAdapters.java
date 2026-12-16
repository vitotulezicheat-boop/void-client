package dev.ultimatelarp.client;

import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;


/** Small, reversible feature adapters. Only behaviours implemented here are advertised as working. */
public final class BasicFeatureAdapters {
    private static Double originalGamma;
    private static boolean fullbrightWasApplied;

    private BasicFeatureAdapters() {}

    public static void register(ModuleRuntime runtime) {
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client, runtime));
    }

    private static void tick(Minecraft client, ModuleRuntime runtime) {
        boolean fullbright = runtime.modules().stream()
                .filter(module -> module.name().equalsIgnoreCase("Fullbright"))
                .anyMatch(runtime::isEnabled);

        if (fullbright && client.level != null) {
            if (!fullbrightWasApplied) {
                originalGamma = client.options.gamma().get();
                fullbrightWasApplied = true;
            }
            client.options.gamma().set(16.0);
        } else if (fullbrightWasApplied) {
            if (originalGamma != null) client.options.gamma().set(originalGamma);
            originalGamma = null;
            fullbrightWasApplied = false;
        }
    }

    /** Restore client-owned settings if the client is stopping or changing world. */
    public static void restore(Minecraft client) {
        if (fullbrightWasApplied && originalGamma != null) client.options.gamma().set(originalGamma);
        originalGamma = null;
        fullbrightWasApplied = false;
    }
}
