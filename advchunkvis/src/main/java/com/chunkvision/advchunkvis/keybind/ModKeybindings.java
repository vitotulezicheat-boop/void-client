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
 * "Advanced Chunk Visualizer" category, in addition to being
 * reachable from the mod's own Advanced Settings tab.
 */
public final class ModKeybindings {

	private static final KeyMapping.Category CATEGORY =
			KeyMapping.Category.register(net.minecraft.resources.Identifier.fromNamespaceAndPath("advchunkvis", "main"));

	public static KeyMapping toggleOverlay;
	public static KeyMapping openGui;
	public static KeyMapping addWaypoint;
	public static KeyMapping cycleStyle;
	public static KeyMapping selectChunk;
	public static KeyMapping toggleLabels;

	private ModKeybindings() {
	}

	public static void register() {
		toggleOverlay = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.toggle_overlay", InputConstants.Type.KEYBOARD, InputConstants.KEY_APOSTROPHE, CATEGORY));
		openGui = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.open_gui", InputConstants.Type.KEYBOARD, InputConstants.KEY_RBRACKET, CATEGORY));
		addWaypoint = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.add_waypoint", InputConstants.Type.KEYBOARD, InputConstants.KEY_B, CATEGORY));
		cycleStyle = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.cycle_style", InputConstants.Type.KEYBOARD, InputConstants.KEY_SEMICOLON, CATEGORY));
		selectChunk = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.select_chunk", InputConstants.Type.KEYBOARD, InputConstants.KEY_COMMA, CATEGORY));
		toggleLabels = KeyMappingHelper.registerKeyMapping(new KeyMapping(
				"key.advchunkvis.toggle_labels", InputConstants.Type.KEYBOARD, InputConstants.KEY_PERIOD, CATEGORY));
	}

	/** Called once per client tick from the main mod entrypoint. */
	public static void pollAllAndHandle(Minecraft client) {
		ModConfig config = AdvChunkVisClient.config();

		while (toggleOverlay.consumeClick()) {
			config.overlayEnabled = !config.overlayEnabled;
			ConfigManager.save();
			notify(client, config.overlayEnabled ? "ChunkAccess overlay enabled" : "ChunkAccess overlay disabled");
		}

		while (openGui.consumeClick()) {
			client.gui.setScreen(new AdvChunkVisScreen(null));
		}

		while (addWaypoint.consumeClick()) {
			handleAddWaypoint(client);
		}

		while (cycleStyle.consumeClick()) {
			config.borderStyle = config.borderStyle.next();
			ConfigManager.save();
			notify(client, "Border style: " + config.borderStyle.name());
		}

		while (selectChunk.consumeClick()) {
			AdvChunkVisClient.selectionManager().selectUnderCrosshair(client);
			var chunk = AdvChunkVisClient.selectionManager().primary();
			if (chunk != null) {
				notify(client, Component.translatable("advchunkvis.message.chunk_selected", chunk.x(), chunk.z()).getString());
			}
		}

		while (toggleLabels.consumeClick()) {
			config.renderLabels = !config.renderLabels;
			ConfigManager.save();
			notify(client, config.renderLabels ? "ChunkAccess labels enabled" : "ChunkAccess labels disabled");
		}
	}

	private static void handleAddWaypoint(Minecraft client) {
		if (client.player == null || client.level == null) {
			return;
		}
		String dimId = client.level.dimension().identifier().toString();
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
			client.player.sendOverlayMessage(Component.literal("[ChunkVis] " + message));
		}
	}
}
