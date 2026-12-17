package com.chunkvision.advchunkvis.inspect;

import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.perf.ChunkDataCache;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.registry.entry.RegistryEntry;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Heightmap;
import net.minecraft.world.biome.Biome;
import net.minecraft.world.chunk.Chunk;
import net.minecraft.world.chunk.WorldChunk;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadFactory;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Reads whatever chunk data the client already has available (biome
 * ids, heightmaps, block storage) and turns it into
 * {@link ChunkInspectionData} snapshots. All of this works entirely
 * off chunks the client has already received and rendered locally;
 * nothing here requests new data from the server or issues any
 * additional network traffic, in keeping with "respect server
 * restrictions" and "minimize unnecessary network traffic".
 *
 * Sampling of a single chunk can be moderately expensive (iterating
 * block storage), so the actual sampling work is handed off to a
 * small background executor and the result handed back to the
 * cache/renderer on completion; callers never block the render
 * thread waiting for a sample.
 */
public class WorldInspectionService {

	private static final Logger LOGGER = LoggerFactory.getLogger("advchunkvis/inspect");

	private final ChunkDataCache cache;
	private final Set<Long> everExploredKeys = new HashSet<>();
	private final Set<Long> inFlight = new HashSet<>();
	private final ExecutorService backgroundExecutor;

	public WorldInspectionService(ChunkDataCache cache) {
		this.cache = cache;
		ThreadFactory factory = runnable -> {
			Thread t = new Thread(runnable, "advchunkvis-sampler");
			t.setDaemon(true);
			t.setPriority(Thread.MIN_PRIORITY + 1);
			return t;
		};
		this.backgroundExecutor = Executors.newFixedThreadPool(2, factory);
	}

	public void shutdown() {
		backgroundExecutor.shutdownNow();
	}

	public void clearExploredHistory() {
		everExploredKeys.clear();
	}

	/**
	 * Kicks off (or returns a cached) inspection snapshot for the given
	 * chunk. Returns the cached value immediately if present and still
	 * fresh (always returns whatever's cached, even if stale - a stale
	 * read is better than a blocking one - but also schedules a
	 * refresh in the background when stale or missing).
	 */
	public ChunkInspectionData getOrSample(MinecraftClient client, int chunkX, int chunkZ, ModConfig config) {
		ClientWorld world = client.world;
		if (world == null) {
			return null;
		}
		String dimensionId = world.getRegistryKey().getValue().toString();
		int dimHash = dimensionId.hashCode();
		long key = ChunkDataCache.key(chunkX, chunkZ, dimHash);

		ChunkInspectionData cached = cache.get(key);

		boolean chunkLoaded = world.getChunkManager().isChunkLoaded(chunkX, chunkZ);
		long freshnessWindow = 20L * config.effectiveSampleIntervalTicks() * 4L;
		boolean stale = cached == null
				|| (world.getTime() - cached.sampledAtTick) > freshnessWindow
				|| cached.loaded != chunkLoaded;

		if (stale && chunkLoaded && config.performanceProfile.deepAnalysis) {
			scheduleSample(client, world, chunkX, chunkZ, dimensionId, key, config);
		} else if (cached == null && !chunkLoaded) {
			// We've never seen this chunk loaded - record a lightweight
			// "unloaded" placeholder synchronously; this is cheap (no
			// block access) so it's fine on the render thread.
			ChunkInspectionData placeholder = new ChunkInspectionData(chunkX, chunkZ, dimensionId, world.getTime());
			placeholder.loaded = false;
			placeholder.everExplored = everExploredKeys.contains(key);
			cache.put(key, placeholder);
			return placeholder;
		}

		return cached;
	}

	private void scheduleSample(MinecraftClient client, ClientWorld world, int chunkX, int chunkZ,
								 String dimensionId, long key, ModConfig config) {
		synchronized (inFlight) {
			if (inFlight.contains(key)) {
				return;
			}
			inFlight.add(key);
		}

		backgroundExecutor.submit(() -> {
			try {
				ChunkInspectionData data = sampleChunk(client, world, chunkX, chunkZ, dimensionId, config);
				if (data != null) {
					cache.put(key, data);
				}
			} catch (Exception e) {
				LOGGER.debug("Chunk sampling failed for {},{}", chunkX, chunkZ, e);
			} finally {
				synchronized (inFlight) {
					inFlight.remove(key);
				}
			}
		});
	}

	/**
	 * Does the actual read-only inspection of a single chunk. Safe to
	 * call off the render thread: it only reads already-resident chunk
	 * data structures (no world mutation, no new network requests).
	 */
	private ChunkInspectionData sampleChunk(MinecraftClient client, ClientWorld world, int chunkX, int chunkZ,
											 String dimensionId, ModConfig config) {
		WorldChunk chunk = world.getChunk(chunkX, chunkZ);
		if (chunk == null) {
			return null;
		}

		long key = ChunkDataCache.key(chunkX, chunkZ, dimensionId.hashCode());
		everExploredKeys.add(key);

		ChunkInspectionData data = new ChunkInspectionData(chunkX, chunkZ, dimensionId, world.getTime());
		data.loaded = true;
		data.everExplored = true;

		int step = Math.max(1, config.blockDistributionSampleStep);
		int baseX = chunkX << 4;
		int baseZ = chunkZ << 4;

		Map<String, Integer> biomeCounts = new TreeMap<>();
		Map<String, Integer> blockCounts = new TreeMap<>();
		AtomicInteger heightSum = new AtomicInteger();
		int heightSamples = 0;

		int gridSize = Math.max(1, 16 / step);
		int[][] heightGrid = new int[gridSize][gridSize];

		int gi = 0;
		for (int ix = 0; ix < 16; ix += step, gi++) {
			int gj = 0;
			for (int iz = 0; iz < 16; iz += step, gj++) {
				int worldX = baseX + ix;
				int worldZ = baseZ + iz;

				int surfaceY = chunk.sampleHeightmap(Heightmap.Type.WORLD_SURFACE, ix, iz);
				if (gi < gridSize && gj < gridSize) {
					heightGrid[gi][gj] = surfaceY;
				}
				data.minSurfaceHeight = Math.min(data.minSurfaceHeight, surfaceY);
				data.maxSurfaceHeight = Math.max(data.maxSurfaceHeight, surfaceY);
				heightSum.addAndGet(surfaceY);
				heightSamples++;

				if (config.showBiomeInfo) {
					RegistryEntry<Biome> biomeEntry = world.getBiome(new BlockPos(worldX, surfaceY, worldZ));
					String biomeId = biomeEntry.getKey()
							.map(k -> k.getValue().toString())
							.orElse("unknown");
					biomeCounts.merge(biomeId, 1, Integer::sum);
				}

				if (config.showBlockDistribution) {
					BlockPos surfacePos = new BlockPos(worldX, surfaceY - 1, worldZ);
					String blockId = chunk.getBlockState(surfacePos).getBlock()
							.getTranslationKey()
							.replace("block.minecraft.", "minecraft:");
					blockCounts.merge(blockId, 1, Integer::sum);
					data.totalBlocksSampled++;
				}
			}
		}

		if (heightSamples > 0) {
			data.avgSurfaceHeight = heightSum.get() / (double) heightSamples;
		}
		data.heightmapSample = heightGrid;

		if (!biomeCounts.isEmpty()) {
			String dominant = null;
			int best = -1;
			for (Map.Entry<String, Integer> e : biomeCounts.entrySet()) {
				if (e.getValue() > best) {
					best = e.getValue();
					dominant = e.getKey();
				}
				data.biomeBreakdown.put(e.getKey(), e.getValue() / (float) heightSamples);
			}
			data.dominantBiome = dominant;
		}

		data.blockDistribution.putAll(blockCounts);

		if (config.detectAnomalies) {
			List<ChunkInspectionData> neighbors = new ArrayList<>();
			if (config.compareNeighborChunks) {
				for (int dx = -1; dx <= 1; dx++) {
					for (int dz = -1; dz <= 1; dz++) {
						if (dx == 0 && dz == 0) {
							continue;
						}
						int nx = chunkX + dx;
						int nz = chunkZ + dz;
						ChunkInspectionData neighborData = cache.get(ChunkDataCache.key(nx, nz, dimensionId.hashCode()));
						if (neighborData != null && neighborData.loaded) {
							neighbors.add(neighborData);
						}
					}
				}
			}
			AnomalyDetector.analyze(data, neighbors);
		}

		return data;
	}

	/** True if the given chunk position is currently loaded client-side. */
	public static boolean isLoaded(ClientWorld world, int chunkX, int chunkZ) {
		return world.getChunkManager().isChunkLoaded(chunkX, chunkZ);
	}

	public static ChunkPos toChunkPos(BlockPos pos) {
		return new ChunkPos(pos);
	}
}
