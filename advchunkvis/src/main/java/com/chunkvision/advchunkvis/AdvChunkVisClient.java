package com.chunkvision.advchunkvis;

import com.chunkvision.advchunkvis.config.ConfigManager;
import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.inspect.WorldInspectionService;
import com.chunkvision.advchunkvis.perf.ChunkDataCache;
import com.chunkvision.advchunkvis.perf.PerformanceManager;
import com.chunkvision.advchunkvis.render.ChunkBorderRenderer;
import com.chunkvision.advchunkvis.render.ChunkSelectionManager;
import com.chunkvision.advchunkvis.waypoint.WaypointManager;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.screen.v1.ScreenEvents;
import net.fabricmc.fabric.api.client.screen.v1.Screens;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.network.chat.Component;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint. Minecraft 26.3 client-only mod: all logic here
 * is pure client-side world inspection and rendering, nothing that
 * requires a server mod counterpart, and nothing that sends any
 * additional packets to the server. Exposed as a set of static
 * singleton accessors purely for convenience, since every one of
 * these objects already only ever exists once per client session.
 */
public class AdvChunkVisClient implements ClientModInitializer {

	public static final String MOD_ID = "advchunkvis";
	private static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	private static ModConfig config;
	private static ChunkDataCache chunkCache;
	private static WorldInspectionService inspectionService;
	private static WaypointManager waypointManager;
	private static ChunkSelectionManager selectionManager;
	private static PerformanceManager performanceManager;
	private static ChunkBorderRenderer renderer;

	@Override
	public void onInitializeClient() {
		LOGGER.info("Initializing Advanced Chunk Visualizer");

		config = ConfigManager.get();
		chunkCache = new ChunkDataCache(config.effectiveCacheSize());
		inspectionService = new WorldInspectionService(chunkCache);
		waypointManager = new WaypointManager();
		selectionManager = new ChunkSelectionManager();
		performanceManager = new PerformanceManager();
		renderer = new ChunkBorderRenderer();

		LevelRenderEvents.BEFORE_GIZMOS.register(context -> {
			long start = System.nanoTime();
			try {
				renderer.render();
			} catch (Exception e) {
				// A rendering exception must never crash the client; log
				// once per occurrence at debug level and skip this frame.
				LOGGER.debug("advchunkvis render pass failed", e);
			} finally {
				performanceManager.onFrameRendered(System.nanoTime() - start);
			}
		});

		// The mod has no keybinds: its menu opens from a button on the pause screen.
		ScreenEvents.AFTER_INIT.register((client, screen, scaledWidth, scaledHeight) -> {
			if (screen instanceof PauseScreen) {
				Screens.getWidgets(screen).add(Button.builder(Component.literal("Chunk Visualizer"),
						b -> client.gui.setScreen(new com.chunkvision.advchunkvis.gui.AdvChunkVisScreen(screen)))
						.bounds(scaledWidth - 130, 8, 122, 20).build());
			}
		});

		ClientTickEvents.END_CLIENT_TICK.register(client -> {
			performanceManager.onClientTick();
		});

		ClientPlayConnectionEvents.JOIN.register((handler, sender, client) -> {
			// New world/server: cached inspection data from a previous
			// world is meaningless (different seed/dimension), so drop it
			// rather than risk showing stale heightmaps or biome reads.
			chunkCache.clear();
			inspectionService.clearExploredHistory();
			selectionManager.clear();
		});

		ClientPlayConnectionEvents.DISCONNECT.register((handler, client) -> {
			ConfigManager.save();
			waypointManager.save();
		});

		Runtime.getRuntime().addShutdownHook(new Thread(() -> {
			ConfigManager.save();
			if (waypointManager != null) {
				waypointManager.save();
			}
			if (inspectionService != null) {
				inspectionService.shutdown();
			}
		}, "advchunkvis-shutdown"));

		LOGGER.info("Advanced Chunk Visualizer initialized");
	}

	public static ModConfig config() {
		return config;
	}

	public static ChunkDataCache chunkCache() {
		return chunkCache;
	}

	public static WorldInspectionService inspectionService() {
		return inspectionService;
	}

	public static WaypointManager waypointManager() {
		return waypointManager;
	}

	public static ChunkSelectionManager selectionManager() {
		return selectionManager;
	}

	public static PerformanceManager performanceManager() {
		return performanceManager;
	}

	/** Applies a changed performance profile / manual cache size immediately, without a restart. */
	public static void onPerformanceSettingsChanged() {
		chunkCache.resize(config.effectiveCacheSize());
	}
}
