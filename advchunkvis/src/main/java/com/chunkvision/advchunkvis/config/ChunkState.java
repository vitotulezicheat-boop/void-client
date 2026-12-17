package com.chunkvision.advchunkvis.config;

/**
 * Classification of a chunk's relationship to the player / client,
 * used to pick a border color independently for each state.
 */
public enum ChunkState {
	LOADED("Loaded", 0x9B5DE5),
	UNLOADED("Unloaded", 0x4A4A55),
	SELECTED("Selected", 0xF72585),
	PLAYER_CURRENT("Current ChunkAccess", 0x00F5D4),
	EXPLORED("Previously Explored", 0x7209B7),
	UNEXPLORED("Unexplored", 0x3A0CA3),
	WAYPOINT("Contains Waypoint", 0xFEE440),
	ANOMALY("Terrain Anomaly", 0xFF5400);

	private final String displayName;
	private final int defaultColor;

	ChunkState(String displayName, int defaultColor) {
		this.displayName = displayName;
		this.defaultColor = defaultColor;
	}

	public String displayName() {
		return displayName;
	}

	public int defaultColor() {
		return defaultColor;
	}
}
