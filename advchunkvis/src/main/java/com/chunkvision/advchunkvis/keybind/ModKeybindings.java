package com.chunkvision.advchunkvis.keybind;

import com.chunkvision.advchunkvis.AdvChunkVisClient;
import com.chunkvision.advchunkvis.waypoint.Waypoint;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

import java.util.List;

/**
 * This mod registers no keybinds. Every action lives in the mod menu
 * (opened from the pause screen); this class only holds the shared
 * helper actions the menu calls.
 */
public final class ModKeybindings {

	private ModKeybindings() {
	}

	public static void addWaypointAtPlayer(Minecraft client) {
		if (client.player == null || client.level == null) {
			return;
		}
		String dimId = client.level.dimension().identifier().toString();
		List<Waypoint> existingInDim = AdvChunkVisClient.waypointManager().inDimension(dimId);
		String name = "Waypoint " + (existingInDim.size() + 1);
		Waypoint waypoint = new Waypoint(name, client.player.getBlockX(), client.player.getBlockY(),
				client.player.getBlockZ(), dimId, 0xF72585, "General");
		AdvChunkVisClient.waypointManager().add(waypoint);
		client.player.sendOverlayMessage(Component.literal("[ChunkVis] Added " + name));
	}
}
