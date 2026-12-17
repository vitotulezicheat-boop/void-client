package com.chunkvision.advchunkvis.perf;

import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.config.PerformanceProfile;

/**
 * Drives the adaptive-interval / background-processing behavior
 * described by the active {@link PerformanceProfile}. The renderer
 * and inspector consult this each tick/frame instead of hard-coding
 * "every N ticks" checks, so changing the profile or the manual
 * overrides in Advanced Settings takes effect immediately.
 *
 * Adaptive mode additionally watches the client's own frame time and
 * backs the sample interval off further under sustained load, so a
 * busy render (e.g. a crowded server, a shader pack, a low-end PC)
 * doesn't get compounded by this mod's own background work.
 */
public class PerformanceManager {

	private long tickCounter = 0;
	private long lastSampleTick = Long.MIN_VALUE;

	private final long[] frameTimesNanos = new long[64];
	private int frameTimeIndex = 0;
	private boolean frameTimesFilled = false;

	private int consecutiveSlowFrames = 0;

	public void onClientTick() {
		tickCounter++;
	}

	public void onFrameRendered(long frameNanos) {
		frameTimesNanos[frameTimeIndex] = frameNanos;
		frameTimeIndex = (frameTimeIndex + 1) % frameTimesNanos.length;
		if (frameTimeIndex == 0) {
			frameTimesFilled = true;
		}

		double avgMs = averageFrameTimeMs();
		if (avgMs > 33.0) { // sustained sub-30fps
			consecutiveSlowFrames++;
		} else {
			consecutiveSlowFrames = Math.max(0, consecutiveSlowFrames - 1);
		}
	}

	public double averageFrameTimeMs() {
		int count = frameTimesFilled ? frameTimesNanos.length : frameTimeIndex;
		if (count == 0) {
			return 0;
		}
		long sum = 0;
		for (int i = 0; i < count; i++) {
			sum += frameTimesNanos[i];
		}
		return (sum / (double) count) / 1_000_000.0;
	}

	/** Whether this tick is one where the background sampler should run, honoring the configured/adaptive interval. */
	public boolean shouldSampleThisTick(ModConfig config) {
		int interval = config.effectiveSampleIntervalTicks();
		if (config.adaptiveIntervals && consecutiveSlowFrames > 20) {
			// Under sustained load, back off to at most a quarter of the
			// normal rate rather than fighting the renderer for cycles.
			interval = Math.max(interval, interval * 4);
		}
		if (tickCounter - lastSampleTick >= interval) {
			lastSampleTick = tickCounter;
			return true;
		}
		return false;
	}

	public boolean isUnderLoad() {
		return consecutiveSlowFrames > 20;
	}

	public long tickCounter() {
		return tickCounter;
	}

	/** Effective render radius for this frame, shrunk automatically when the client is under sustained load. */
	public int effectiveRenderRadius(ModConfig config) {
		int radius = config.effectiveMaxRadius();
		if (config.adaptiveIntervals && isUnderLoad()) {
			radius = Math.max(2, radius / 2);
		}
		return radius;
	}
}
