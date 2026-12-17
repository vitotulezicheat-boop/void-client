package com.chunkvision.advchunkvis.render;

import net.minecraft.client.MinecraftClient;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;

import java.util.LinkedHashSet;
import java.util.Set;

/**
 * Tracks which chunk(s) are currently "selected" for highlighting
 * and detailed inspection. A chunk becomes selected either by
 * pressing the select keybinding while looking at it, or by clicking
 * it in the Chunk Inspector / World Information GUI tabs. Multiple
 * chunks can be selected at once so the inspector can show a
 * side-by-side comparison.
 */
public class ChunkSelectionManager {

	private static final int MAX_SELECTION = 9;

	private final Set<Long> selected = new LinkedHashSet<>();
	private ChunkPos primary;

	public boolean isSelected(int chunkX, int chunkZ) {
		return selected.contains(pack(chunkX, chunkZ));
	}

	public void toggle(int chunkX, int chunkZ) {
		long key = pack(chunkX, chunkZ);
		if (!selected.remove(key)) {
			if (selected.size() >= MAX_SELECTION) {
				return;
			}
			selected.add(key);
			primary = new ChunkPos(chunkX, chunkZ);
		} else if (primary != null && primary.x == chunkX && primary.z == chunkZ) {
			primary = selected.isEmpty() ? null : unpackFirst();
		}
	}

	public void selectExclusive(int chunkX, int chunkZ) {
		selected.clear();
		selected.add(pack(chunkX, chunkZ));
		primary = new ChunkPos(chunkX, chunkZ);
	}

	public void clear() {
		selected.clear();
		primary = null;
	}

	public ChunkPos primary() {
		return primary;
	}

	public Set<ChunkPos> all() {
		Set<ChunkPos> result = new LinkedHashSet<>();
		for (long key : selected) {
			result.add(unpack(key));
		}
		return result;
	}

	/** Selects the chunk the player is currently looking at (raycast against the targeted block, falling back to feet position). */
	public void selectUnderCrosshair(MinecraftClient client) {
		if (client.player == null) {
			return;
		}
		BlockPos pos;
		HitResult hit = client.crosshairTarget;
		if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
			pos = blockHit.getBlockPos();
		} else {
			pos = client.player.getBlockPos();
		}
		ChunkPos chunkPos = new ChunkPos(pos);
		selectExclusive(chunkPos.x, chunkPos.z);
	}

	private static long pack(int x, int z) {
		return (((long) x) << 32) ^ (z & 0xFFFFFFFFL);
	}

	private static ChunkPos unpack(long key) {
		int x = (int) (key >> 32);
		int z = (int) key;
		return new ChunkPos(x, z);
	}

	private ChunkPos unpackFirst() {
		for (long key : selected) {
			return unpack(key);
		}
		return null;
	}
}
