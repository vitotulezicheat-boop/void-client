package com.chunkvision.advchunkvis.inspect;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Immutable-ish snapshot of everything the World Inspection layer
 * knows about one chunk, as of the tick it was sampled. Produced by
 * {@link WorldInspectionService} and held in the
 * {@link com.chunkvision.advchunkvis.perf.ChunkDataCache}.
 */
public class ChunkInspectionData {

	public final int chunkX;
	public final int chunkZ;
	public final String dimensionId;
	public final long sampledAtTick;

	/** Whether this chunk is currently loaded client-side. */
	public boolean loaded;
	/** Whether the client has ever received this chunk this session. */
	public boolean everExplored;

	/** Dominant biome id for the chunk center column, e.g. "minecraft:plains". */
	public String dominantBiome = "unknown";
	/** biomeId -> fraction of sampled columns (0..1), for mixed-biome chunks. */
	public final Map<String, Float> biomeBreakdown = new LinkedHashMap<>();

	/** Highest motion-blocking surface y per sampled column, min/max/avg. */
	public int minSurfaceHeight = Integer.MAX_VALUE;
	public int maxSurfaceHeight = Integer.MIN_VALUE;
	public double avgSurfaceHeight = 0;
	/** Compact heightmap grid, sampled on a coarse step for speed. Row-major, size depends on sample step. */
	public int[][] heightmapSample;

	/** blockId -> count, from a sampled column-and-layer walk of the chunk. */
	public final Map<String, Integer> blockDistribution = new LinkedHashMap<>();
	public int totalBlocksSampled = 0;

	/** True if {@link AnomalyDetector} flagged this chunk (e.g. extreme height delta, floating islands, void gaps). */
	public boolean anomalyFlag = false;
	public String anomalyDescription = "";

	public ChunkInspectionData(int chunkX, int chunkZ, String dimensionId, long sampledAtTick) {
		this.chunkX = chunkX;
		this.chunkZ = chunkZ;
		this.dimensionId = dimensionId;
		this.sampledAtTick = sampledAtTick;
	}

	public int heightDelta() {
		if (minSurfaceHeight == Integer.MAX_VALUE || maxSurfaceHeight == Integer.MIN_VALUE) {
			return 0;
		}
		return maxSurfaceHeight - minSurfaceHeight;
	}

	public int blockX() {
		return chunkX << 4;
	}

	public int blockZ() {
		return chunkZ << 4;
	}
}
