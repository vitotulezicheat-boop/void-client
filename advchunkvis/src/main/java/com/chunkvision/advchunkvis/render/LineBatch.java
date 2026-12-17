package com.chunkvision.advchunkvis.render;

import net.minecraft.gizmos.Gizmos;
import net.minecraft.world.phys.Vec3;

/**
 * Draws world-space line segments through Minecraft 26.3's built-in gizmo
 * system (the same one vanilla debug renderers use), so no custom GPU
 * pipeline is needed. Call from the level-render "before gizmos" event.
 */
public class LineBatch {

	private float width = 2.0f;

	public void begin() {
	}

	public void begin(float lineWidth) {
		this.width = Math.max(1.0f, lineWidth);
	}

	public void segment(double x1, double y1, double z1, double x2, double y2, double z2,
						 float r, float g, float b, float a) {
		int argb = (clamp(a) << 24) | (clamp(r) << 16) | (clamp(g) << 8) | clamp(b);
		Gizmos.line(new Vec3(x1, y1, z1), new Vec3(x2, y2, z2), argb, width);
	}

	public void end() {
	}

	private static int clamp(float v) {
		return Math.max(0, Math.min(255, Math.round(v * 255.0f)));
	}
}
