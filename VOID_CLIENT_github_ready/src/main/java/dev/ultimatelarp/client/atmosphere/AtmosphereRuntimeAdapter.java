package dev.ultimatelarp.client.atmosphere;

import dev.ultimatelarp.client.ModuleDefinition;
import dev.ultimatelarp.client.ModuleRuntime;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.Minecraft;

/** Reads persisted Atmosphere settings and publishes a spatial frame for the render backend. */
public final class AtmosphereRuntimeAdapter {
    private static final String MODULE_ID = "void_atmosphere";
    private static final AtmosphereController CONTROLLER = new AtmosphereController();
    private static long lastNanos;
    private static ModuleRuntime activeRuntime;
    private static volatile AtmosphereSceneBuilder.Scene currentScene;

    private AtmosphereRuntimeAdapter() {}

    public static void register(ModuleRuntime runtime) {
        activeRuntime = runtime;
        ClientTickEvents.END_CLIENT_TICK.register(client -> tick(client, runtime));
    }

    private static void tick(Minecraft client, ModuleRuntime runtime) {
        ModuleDefinition module = runtime.modules().stream()
                .filter(candidate -> candidate.id().equals(MODULE_ID)).findFirst().orElse(null);
        if (module == null || !runtime.isEnabled(module) || client.player == null || client.level == null) {
            lastNanos = 0;
            currentScene = null;
            return;
        }
        long now = System.nanoTime();
        double delta = lastNanos == 0 ? 1.0 / 20.0 : (now - lastNanos) / 1_000_000_000.0;
        lastNanos = now;
        var player = client.player;
        var position = new AtmosphereController.Vec3(player.getX(), player.getY(), player.getZ());
        String worldKey = client.level.dimension().toString();
        var frame = CONTROLLER.update(position, worldKey,
                runtime.setting(module, "application", "Around player"),
                runtime.setting(module, "style", "Violet Aurora"),
                parseDistance(runtime.setting(module, "radius", "32 blocks"), 32),
                parseDistance(runtime.setting(module, "fade", "16 blocks"), 16),
                runtime.setting(module, "blend", "Smooth"),
                parsePercent(runtime.setting(module, "stars", "100%"), 1),
                parseBloom(runtime.setting(module, "bloom", "Medium")), delta);
        currentScene = AtmosphereSceneBuilder.build(frame, worldKey);
    }

    private static double parseDistance(String value, double fallback) {
        try { return Double.parseDouble(value.replace("blocks", "").trim()); }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static double parsePercent(String value, double fallback) {
        try { return Double.parseDouble(value.replace("%", "").trim()) / 100.0; }
        catch (RuntimeException ignored) { return fallback; }
    }
    private static double parseBloom(String value) {
        if (value == null) return .5;
        return switch (value.toLowerCase()) { case "off" -> 0; case "low" -> .25; case "high" -> .75; case "ultra" -> 1; default -> .5; };
    }

    public static AtmosphereController.Frame currentFrame() { return CONTROLLER.frame(); }
    /** Immutable world-space scene snapshot for the eventual Minecraft renderer. */
    public static AtmosphereSceneBuilder.Scene currentScene() { return currentScene; }

    /** Compile the latest immutable scene into camera-relative triangles for a GPU backend. */
    public static AtmosphereRenderCompiler.RenderPacket currentRenderPacket(
            AtmosphereRenderCompiler.Camera camera) {
        return AtmosphereRenderCompiler.compile(currentScene, camera);
    }
    public static void setWorldAnchorHere() {
        Minecraft client = Minecraft.getInstance();
        if (client.player != null) CONTROLLER.setWorldAnchor(new AtmosphereController.Vec3(
                client.player.getX(), client.player.getY(), client.player.getZ()));
    }
    public static void resetSpatialState() { CONTROLLER.reset(); lastNanos = 0; currentScene = null; }
}
