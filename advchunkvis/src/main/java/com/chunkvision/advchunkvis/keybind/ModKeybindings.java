package com.chunkvision.advchunkvis.keybind;

import com.chunkvision.advchunkvis.AdvChunkVisClient;
import com.chunkvision.advchunkvis.config.ConfigManager;
import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.gui.AdvChunkVisScreen;
import com.chunkvision.advchunkvis.waypoint.Waypoint;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

import java.util.List;

/**
 * Registers and polls every keybinding this mod exposes. All of
 * these are rebindable in the vanilla Controls screen under the
 * "Advanced Chunk Visualizer" category, in addition to being
 * reachable from the mod's own Advanced Settings tab.
 */
public final class ModKeybindings {

	private static final String CATEGORY = "key.advchunkvis.category";

	public static KeyBinding toggleOverlay;
	public static KeyBinding openGui;
	public static KeyBinding addWaypoint;
	public static KeyBinding cycleStyle;
	public static KeyBinding selectChunk;
	public static KeyBinding toggleLabels;

	private ModKeybindings() {
	}

	public static void register() {
		toggleOverlay = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.toggle_overlay", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_APOSTROPHE, CATEGORY));
		openGui = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.open_gui", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_RIGHT_BRACKET, CATEGORY));
		addWaypoint = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.add_waypoint", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_B, CATEGORY));
		cycleStyle = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.cycle_style", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_UNKNOWN, CATEGORY));
		selectChunk = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.select_chunk", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_UNKNOWN, CATEGORY));
		toggleLabels = KeyBindingHelper.registerKeyBinding(new KeyBinding(
				"key.advchunkvis.toggle_labels", InputUtil.Type.KEYSYM, InputUtil.GLFW_KEY_UNKNOWN, CATEGORY));
	}

	/** Called once per client tick from the main mod entrypoint. */
	public static void pollAllAndHandle(MinecraftClient client) {
		ModConfig config = AdvChunkVisClient.config();

		while (toggleOverlay.wasPressed()) {
			config.overlayEnabled = !config.overlayEnabled;
			ConfigManager.save();
			notify(client, config.overlayEnabled ? "Chunk overlay enabled" : "Chunk overlay disabled");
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
				notify(client, Text.translatable("advchunkvis.message.chunk_selected", chunk.x, chunk.z).getString());
			}
		}

		while (toggleLabels.wasPressed()) {
			config.renderLabels = !config.renderLabels;
			ConfigManager.save();
			notify(client, config.renderLabels ? "Chunk labels enabled" : "Chunk labels disabled");
		}
	}

	private static void handleAddWaypoint(MinecraftClient client) {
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
		notify(client, Text.translatable("advchunkvis.message.waypoint_added", name).getString());
	}

	private static void notify(MinecraftClient client, String message) {
		if (client.player != null) {
			client.player.sendMessage(Text.literal("[ChunkVis] " + message), true);
		}
	}
}
