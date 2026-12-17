package com.chunkvision.advchunkvis.waypoint;

import java.util.UUID;

/**
 * A single user-created waypoint. Plain data class, persisted as
 * JSON by {@link WaypointManager}.
 */
public class Waypoint {

	public String id = UUID.randomUUID().toString();
	public String name;
	public int x;
	public int y;
	public int z;
	public String dimension; // e.g. "minecraft:overworld"
	public int color = 0xF72585;
	public String category = "General";
	public boolean visible = true;
	public long createdAt = System.currentTimeMillis();
	public String note = "";

	public Waypoint() {
	}

	public Waypoint(String name, int x, int y, int z, String dimension, int color, String category) {
		this.name = name;
		this.x = x;
		this.y = y;
		this.z = z;
		this.dimension = dimension;
		this.color = color;
		this.category = category;
	}

	public double distanceSquaredTo(double px, double py, double pz) {
		double dx = x + 0.5 - px;
		double dy = y + 0.5 - py;
		double dz = z + 0.5 - pz;
		return dx * dx + dy * dy + dz * dz;
	}

	public double distanceTo(double px, double py, double pz) {
		return Math.sqrt(distanceSquaredTo(px, py, pz));
	}

	public int chunkX() {
		return x >> 4;
	}

	public int chunkZ() {
		return z >> 4;
	}

	public String coordinateString() {
		return x + ", " + y + ", " + z;
	}

	@Override
	public String toString() {
		return "Waypoint{" + name + " @ " + coordinateString() + " [" + dimension + "]}";
	}
}
