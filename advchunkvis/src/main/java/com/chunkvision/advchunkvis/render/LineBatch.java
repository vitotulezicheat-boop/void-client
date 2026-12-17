package com.chunkvision.advchunkvis.render;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.BufferAllocator;
import net.minecraft.client.util.BufferBuilder;
import net.minecraft.util.math.Matrix4f;

/**
 * Thin helper around a {@link BufferBuilder} for drawing a batch of
 * world-space line segments with a single draw call. Thickness is
 * applied via {@code RenderSystem.lineWidth} (a GL-level line width,
 * which is a reasonable "performance-friendly" approximation of
 * variable thickness without emitting quads for every segment); the
 * {@link RenderStyle} GLOW path additionally draws a second, wider,
 * lower-alpha pass underneath for a soft neon halo.
 *
 * One instance is reused across frames; {@link #begin()} /
 * {@link #end(Matrix4f)} bracket a batch, mirroring the vanilla
 * debug-renderer line drawing pattern so this plays nicely with
 * other mods' renderers on the same frame.
 */
public class LineBatch implements AutoCloseable {

	private final BufferAllocator allocator = new BufferAllocator(1 << 16);
	private BufferBuilder builder;
	private boolean building = false;

	public void begin() {
		if (building) {
			return;
		}
		builder = new BufferBuilder(allocator, net.minecraft.client.render.VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.LINES);
		building = true;
	}

	public void segment(double x1, double y1, double z1, double x2, double y2, double z2,
						 float r, float g, float b, float a) {
		if (!building) {
			return;
		}
		float nx = (float) (x2 - x1);
		float ny = (float) (y2 - y1);
		float nz = (float) (z2 - z1);
		float len = (float) Math.sqrt(nx * nx + ny * ny + nz * nz);
		if (len > 1.0e-5f) {
			nx /= len;
			ny /= len;
			nz /= len;
		}
		builder.vertex((float) x1, (float) y1, (float) z1).color(r, g, b, a).normal(nx, ny, nz);
		builder.vertex((float) x2, (float) y2, (float) z2).color(r, g, b, a).normal(nx, ny, nz);
	}

	public void end(Matrix4f viewProjectionUnused) {
		if (!building) {
			return;
		}
		building = false;
		var built = builder.endNullable();
		if (built == null) {
			return;
		}
		RenderSystem.setShader(GameRenderer::getRenderTypeLinesProgram);
		BufferRenderer.drawWithGlobalProgram(built);
	}

	@Override
	public void close() {
		allocator.close();
	}
}
