package com.chunkvision.advchunkvis.inspect;

import java.util.List;

/**
 * Flags chunks whose sampled surface data looks unusual relative to
 * their neighbors: extreme height deltas within the chunk, chunks
 * that sit far above/below all of their loaded neighbors (floating
 * islands, sudden chasms), or chunks with a biome that doesn't match
 * any neighbor (biome singleton islands).
 */
public final class AnomalyDetector {

	private static final int INTERNAL_DELTA_THRESHOLD = 48;
	private static final int NEIGHBOR_AVG_DELTA_THRESHOLD = 24;

	private AnomalyDetector() {
	}

	public static void analyze(ChunkInspectionData target, List<ChunkInspectionData> loadedNeighbors) {
		target.anomalyFlag = false;
		target.anomalyDescription = "";

		if (target.heightDelta() >= INTERNAL_DELTA_THRESHOLD) {
			target.anomalyFlag = true;
			target.anomalyDescription = "Extreme internal height variance (" + target.heightDelta() + " blocks)";
			return;
		}

		if (loadedNeighbors.isEmpty()) {
			return;
		}

		double neighborAvg = 0;
		int neighborBiomeMatches = 0;
		for (ChunkInspectionData neighbor : loadedNeighbors) {
			neighborAvg += neighbor.avgSurfaceHeight;
			if (neighbor.dominantBiome.equals(target.dominantBiome)) {
				neighborBiomeMatches++;
			}
		}
		neighborAvg /= loadedNeighbors.size();

		double delta = Math.abs(target.avgSurfaceHeight - neighborAvg);
		if (delta >= NEIGHBOR_AVG_DELTA_THRESHOLD) {
			target.anomalyFlag = true;
			boolean higher = target.avgSurfaceHeight > neighborAvg;
			target.anomalyDescription = String.format(
					"Surface %s neighbors by ~%.0f blocks (possible %s)",
					higher ? "well above" : "well below",
					delta,
					higher ? "floating terrain" : "chasm/ravine"
			);
			return;
		}

		if (neighborBiomeMatches == 0 && loadedNeighbors.size() >= 3) {
			target.anomalyFlag = true;
			target.anomalyDescription = "Biome '" + target.dominantBiome + "' differs from all sampled neighbors";
		}
	}
}
