package com.chunkvision.advchunkvis.render;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.ChunkPos;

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
		} else if (primary != null && primary.x() == chunkX && primary.z() == chunkZ) {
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
	public void selectUnderCrosshair(Minecraft client) {
		if (client.player == null) {
			return;
		}
		BlockPos pos;
		HitResult hit = client.hitResult;
		if (hit instanceof BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
			pos = blockHit.getBlockPos();
		} else {
			pos = client.player.blockPosition();
		}
		ChunkPos chunkPos = ChunkPos.containing(pos);
		selectExclusive(chunkPos.x(), chunkPos.z());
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
