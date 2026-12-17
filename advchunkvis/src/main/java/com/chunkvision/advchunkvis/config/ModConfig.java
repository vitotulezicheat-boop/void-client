package com.chunkvision.advchunkvis.config;

import java.util.EnumMap;
import java.util.Map;

/**
 * Plain-data holder for every persisted setting. Serialized to/from
 * JSON by {@link ConfigManager}. Every field has a sensible default
 * so a freshly-created config is immediately usable.
 */
public class ModConfig {

	// ----- ChunkAccess Visualization -----
	public boolean overlayEnabled = true;
	public boolean renderLabels = true;
	public boolean renderSelectedHighlight = true;
	public int visualizationRadius = 6; // in chunks, player-centered
	public RenderStyle borderStyle = RenderStyle.SOLID;
	public float opacity = 0.85f;
	public float lineThickness = 2.5f;
	public boolean glowEnabled = false;
	public float glowIntensity = 0.6f;
	public boolean colorByState = true;

	public Map<ChunkState, Integer> stateColors = defaultStateColors();

	// ----- World Inspection -----
	public boolean showBiomeInfo = true;
	public boolean showHeightmap = true;
	public boolean showBlockDistribution = true;
	public boolean detectAnomalies = true;
	public boolean compareNeighborChunks = true;
	public int blockDistributionSampleStep = 2; // sample every Nth block for speed

	// ----- Rendering -----
	public boolean use3dColumns = false;
	public boolean translucentOverlay = false;
	public float overlayHeight = 2.0f;
	public boolean shadowEffect = true;
	public boolean dashedGapScalesWithDistance = true;
	public int dashLength = 4;
	public int dashGap = 3;
	public int cornerBracketLength = 6;

	// ----- Waypoints -----
	public boolean renderWaypoints = true;
	public boolean waypointShowDistance = true;
	public boolean waypointShowCoordinates = true;
	public float waypointBeamOpacity = 0.5f;
	public int waypointMaxRenderDistance = 512;

	// ----- Performance -----
	public PerformanceProfile performanceProfile = PerformanceProfile.BALANCED;
	public boolean adaptiveIntervals = true;
	public boolean backgroundProcessing = true;
	public int manualSampleIntervalTicks = 10;
	public int manualCacheSize = 256;
	public boolean limitNetworkChatter = true;

	// ----- Advanced -----
	public boolean debugLogging = false;
	public boolean respectServerRestrictions = true;
	public int maxLabelRenderDistance = 128;
	public int guiTheme = 0; // 0 = dark purple/black (default), reserved for future themes

	private static Map<ChunkState, Integer> defaultStateColors() {
		Map<ChunkState, Integer> map = new EnumMap<>(ChunkState.class);
		for (ChunkState state : ChunkState.values()) {
			map.put(state, state.defaultColor());
		}
		return map;
	}

	public int colorFor(ChunkState state) {
		return stateColors.getOrDefault(state, state.defaultColor());
	}

	public void setColorFor(ChunkState state, int argbOrRgb) {
		stateColors.put(state, argbOrRgb);
	}

	/** Resets every field back to the built-in defaults, in place. */
	public void resetToDefaults() {
		ModConfig fresh = new ModConfig();
		this.overlayEnabled = fresh.overlayEnabled;
		this.renderLabels = fresh.renderLabels;
		this.renderSelectedHighlight = fresh.renderSelectedHighlight;
		this.visualizationRadius = fresh.visualizationRadius;
		this.borderStyle = fresh.borderStyle;
		this.opacity = fresh.opacity;
		this.lineThickness = fresh.lineThickness;
		this.glowEnabled = fresh.glowEnabled;
		this.glowIntensity = fresh.glowIntensity;
		this.colorByState = fresh.colorByState;
		this.stateColors = defaultStateColors();
		this.showBiomeInfo = fresh.showBiomeInfo;
		this.showHeightmap = fresh.showHeightmap;
		this.showBlockDistribution = fresh.showBlockDistribution;
		this.detectAnomalies = fresh.detectAnomalies;
		this.compareNeighborChunks = fresh.compareNeighborChunks;
		this.blockDistributionSampleStep = fresh.blockDistributionSampleStep;
		this.use3dColumns = fresh.use3dColumns;
		this.translucentOverlay = fresh.translucentOverlay;
		this.overlayHeight = fresh.overlayHeight;
		this.shadowEffect = fresh.shadowEffect;
		this.dashedGapScalesWithDistance = fresh.dashedGapScalesWithDistance;
		this.dashLength = fresh.dashLength;
		this.dashGap = fresh.dashGap;
		this.cornerBracketLength = fresh.cornerBracketLength;
		this.renderWaypoints = fresh.renderWaypoints;
		this.waypointShowDistance = fresh.waypointShowDistance;
		this.waypointShowCoordinates = fresh.waypointShowCoordinates;
		this.waypointBeamOpacity = fresh.waypointBeamOpacity;
		this.waypointMaxRenderDistance = fresh.waypointMaxRenderDistance;
		this.performanceProfile = fresh.performanceProfile;
		this.adaptiveIntervals = fresh.adaptiveIntervals;
		this.backgroundProcessing = fresh.backgroundProcessing;
		this.manualSampleIntervalTicks = fresh.manualSampleIntervalTicks;
		this.manualCacheSize = fresh.manualCacheSize;
		this.limitNetworkChatter = fresh.limitNetworkChatter;
		this.debugLogging = fresh.debugLogging;
		this.respectServerRestrictions = fresh.respectServerRestrictions;
		this.maxLabelRenderDistance = fresh.maxLabelRenderDistance;
		this.guiTheme = fresh.guiTheme;
	}

	/** Effective sample interval, taking the active performance profile into account. */
	public int effectiveSampleIntervalTicks() {
		return adaptiveIntervals ? performanceProfile.sampleIntervalTicks : manualSampleIntervalTicks;
	}

	/** Effective chunk cache capacity, taking the active performance profile into account. */
	public int effectiveCacheSize() {
		return adaptiveIntervals ? performanceProfile.maxCacheEntries : manualCacheSize;
	}

	/** Effective maximum visualization radius, clamped by the active performance profile. */
	public int effectiveMaxRadius() {
		return Math.min(visualizationRadius, performanceProfile.maxRadius);
	}
}
