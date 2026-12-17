package com.chunkvision.advchunkvis.config;

/**
 * Pre-baked performance profiles. Each tunes how often background
 * sampling runs and how large the active render/inspection radius
 * is allowed to be.
 */
public enum PerformanceProfile {
	LOW_IMPACT(4, 20, 128, false),
	BALANCED(8, 10, 256, true),
	HIGH_QUALITY(16, 4, 512, true),
	UNCAPPED(32, 1, 1024, true);

	/** Maximum chunk radius this profile will render/inspect. */
	public final int maxRadius;
	/** Ticks between background re-sampling passes. */
	public final int sampleIntervalTicks;
	/** Maximum number of chunk entries kept in the data cache. */
	public final int maxCacheEntries;
	/** Whether expensive per-chunk analysis (block distribution,
	 * anomaly detection) runs at all. */
	public final boolean deepAnalysis;

	PerformanceProfile(int maxRadius, int sampleIntervalTicks, int maxCacheEntries, boolean deepAnalysis) {
		this.maxRadius = maxRadius;
		this.sampleIntervalTicks = sampleIntervalTicks;
		this.maxCacheEntries = maxCacheEntries;
		this.deepAnalysis = deepAnalysis;
	}
}
