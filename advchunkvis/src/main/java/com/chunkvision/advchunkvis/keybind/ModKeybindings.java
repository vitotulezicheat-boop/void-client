package com.chunkvision.advchunkvis.keybind;

import com.chunkvision.advchunkvis.AdvChunkVisClient;
import com.chunkvision.advchunkvis.config.ConfigManager;
import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.gui.AdvChunkVisScreen;
import com.chunkvision.advchunkvis.waypoint.Waypoint;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * Registers and polls every keybinding this mod exposes. All of
 * these are rebindable in the vanilla Controls screen under the
 * "Advanced ChunkAccess Visualizer" category, in addition to being
 * reachable from the mod's own Advanced Settings tab.
 */
public final class ModKeybindings {

	private static final String CATEGORY = "key.advchunkvis.category";

	public static KeyMapping toggleOverlay;
	public static KeyMapping openGui;
	public static KeyMapping addWaypoint;
	public static KeyMapping cycleStyle;
	public static KeyMapping selectChunk;
	public static KeyMapping toggleLabels;

	private ModKeybindings() {
	}

	public static void register() {
		toggleOverlay = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.toggle_overlay", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_APOSTROPHE, CATEGORY));
		openGui = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.open_gui", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_RIGHT_BRACKET, CATEGORY));
		addWaypoint = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.add_waypoint", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_B, CATEGORY));
		cycleStyle = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.cycle_style", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_UNKNOWN, CATEGORY));
		selectChunk = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.select_chunk", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_UNKNOWN, CATEGORY));
		toggleLabels = KeyMappingHelper.registerKeyBinding(new KeyMapping(
				"key.advchunkvis.toggle_labels", InputConstants.Type.KEYSYM, InputConstants.GLFW_KEY_UNKNOWN, CATEGORY));
	}

	/** Called once per client tick from the main mod entrypoint. */
	public static void pollAllAndHandle(Minecraft client) {
		ModConfig config = AdvChunkVisClient.config();

		while (toggleOverlay.wasPressed()) {
			config.overlayEnabled = !config.overlayEnabled;
			ConfigManager.save();
			notify(client, config.overlayEnabled ? "ChunkAccess overlay enabled" : "ChunkAccess overlay disabled");
		}

		while (openGui.wasPressed()) {
			client.setScreen(new AdvChunkVisScreen(null));
		}

		while (addWaypoint.wasPressed()) {
			handleAddWaypoint(client);
		}

		while (cycleStyle.wasPressed()) {
			config.borderStyle = config.borderStyle.next();
			ConfigManager.save();
			notify(client, "Border style: " + config.borderStyle.name());
		}

		while (selectChunk.wasPressed()) {
			AdvChunkVisClient.selectionManager().selectUnderCrosshair(client);
			var chunk = AdvChunkVisClient.selectionManager().primary();
			if (chunk != null) {
				notify(client, Component.translatable("advchunkvis.message.chunk_selected", chunk.x, chunk.z).getString());
			}
		}

		while (toggleLabels.wasPressed()) {
			config.renderLabels = !config.renderLabels;
			ConfigManager.save();
			notify(client, config.renderLabels ? "ChunkAccess labels enabled" : "ChunkAccess labels disabled");
		}
	}

	private static void handleAddWaypoint(Minecraft client) {
		if (client.player == null || client.world == null) {
			return;
		}
		String dimId = client.world.getRegistryKey().getValue().toString();
		int x = client.player.getBlockX();
		int y = client.player.getBlockY();
		int z = client.player.getBlockZ();

		List<Waypoint> existingInDim = AdvChunkVisClient.waypointManager().inDimension(dimId);
		String name = "Waypoint " + (existingInDim.size() + 1);

		Waypoint waypoint = new Waypoint(name, x, y, z, dimId, 0xF72585, "General");
		AdvChunkVisClient.waypointManager().add(waypoint);
		notify(client, Component.translatable("advchunkvis.message.waypoint_added", name).getString());
	}

	private static void notify(Minecraft client, String message) {
		if (client.player != null) {
			client.player.sendMessage(Component.literal("[ChunkVis] " + message), true);
		}
	}
}
