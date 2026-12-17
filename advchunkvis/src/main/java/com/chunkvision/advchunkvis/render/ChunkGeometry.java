package com.chunkvision.advchunkvis.render;

/**
 * Pure math helper: corner / edge geometry for a chunk's horizontal
 * footprint. Kept free of any rendering API so it's trivially
 * testable and reusable between the border renderer and the label
 * placement logic.
 */
public final class ChunkGeometry {

	private ChunkGeometry() {
	}

	public static double minX(int chunkX) {
		return chunkX << 4;
	}

	public static double minZ(int chunkZ) {
		return chunkZ << 4;
	}

	public static double maxX(int chunkX) {
		return (chunkX << 4) + 16;
	}

	public static double maxZ(int chunkZ) {
		return (chunkZ << 4) + 16;
	}

	public static double centerX(int chunkX) {
		return (chunkX << 4) + 8;
	}

	public static double centerZ(int chunkZ) {
		return (chunkZ << 4) + 8;
	}

	/** The four corners of the chunk footprint in (x,z) pairs, clockwise from NW. */
	public static double[][] corners(int chunkX, int chunkZ) {
		double x0 = minX(chunkX);
		double z0 = minZ(chunkZ);
		double x1 = maxX(chunkX);
		double z1 = maxZ(chunkZ);
		return new double[][] {
				{x0, z0},
				{x1, z0},
				{x1, z1},
				{x0, z1}
		};
	}
}
