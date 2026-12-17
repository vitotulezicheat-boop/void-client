package com.chunkvision.advchunkvis.render;

import com.chunkvision.advchunkvis.AdvChunkVisClient;
import com.chunkvision.advchunkvis.config.ChunkState;
import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.config.RenderStyle;
import com.chunkvision.advchunkvis.inspect.ChunkInspectionData;
import com.chunkvision.advchunkvis.util.ColorUtil;
import com.chunkvision.advchunkvis.waypoint.Waypoint;
import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Matrix4f;
import net.minecraft.util.math.Vec3d;

import java.util.List;

/**
 * Top-level driver for all in-world drawing: chunk borders (in every
 * {@link RenderStyle}), the selected-chunk highlight, coordinate
 * labels, and waypoint beams/labels. Hooked into
 * {@code WorldRenderEvents.AFTER_TRANSLUCENT} from
 * {@link AdvChunkVisClient}.
 *
 * Rendering is intentionally kept as a handful of batched draw calls
 * (one line batch per style group, not per chunk) so the radius can
 * be pushed up without the frame cost scaling linearly with the
 * number of GL state changes.
 */
public class ChunkBorderRenderer {

	private final LineBatch lineBatch = new LineBatch();

	public void render(WorldRenderContext context) {
		MinecraftClient client = MinecraftClient.getInstance();
		if (client.player == null || client.world == null) {
			return;
		}
		ModConfig config = AdvChunkVisClient.config();
		if (!config.overlayEnabled) {
			return;
		}

		Camera camera = context.camera();
		Vec3d camPos = camera.getPos();
		MatrixStack matrices = context.matrixStack();
		if (matrices == null) {
			return;
		}

		int radius = AdvChunkVisClient.performanceManager().effectiveRenderRadius(config);
		ChunkPos playerChunk = client.player.getChunkPos();

		RenderSystem.enableBlend();
		RenderSystem.defaultBlendFunc();
		RenderSystem.disableCull();
		RenderSystem.depthMask(false);
		float oldLineWidth = config.lineThickness;
		RenderSystem.lineWidth(Math.max(1.0f, oldLineWidth));

		matrices.push();
		matrices.translate(-camPos.x, -camPos.y, -camPos.z);

		lineBatch.begin();
		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				int cx = playerChunk.x + dx;
				int cz = playerChunk.z + dz;
				renderChunkBorder(client, config, matrices, cx, cz, playerChunk, camPos);
			}
		}
		lineBatch.end(null);

		if (config.renderWaypoints) {
			renderWaypointBeams(client, config, camPos);
		}

		matrices.pop();

		RenderSystem.depthMask(true);
		RenderSystem.enableCull();
		RenderSystem.disableBlend();

		if (config.renderLabels) {
			renderLabels(context, client, config, playerChunk, radius, camPos);
		}
	}

	private void renderChunkBorder(MinecraftClient client, ModConfig config, MatrixStack matrices,
									int cx, int cz, ChunkPos playerChunk, Vec3d camPos) {
		ChunkInspectionData data = AdvChunkVisClient.inspectionService()
				.getOrSample(client, cx, cz, config);

		ChunkState state = classify(cx, cz, playerChunk, data);
		boolean selected = AdvChunkVisClient.selectionManager().isSelected(cx, cz);
		if (selected) {
			state = ChunkState.SELECTED;
		}

		int baseColor = config.colorByState ? config.colorFor(state) : config.colorFor(ChunkState.LOADED);
		float alpha = config.opacity;
		float r = ColorUtil.redF(baseColor);
		float g = ColorUtil.greenF(baseColor);
		float b = ColorUtil.blueF(baseColor);

		double groundY = estimateRenderHeight(client, data, cx, cz);
		double top = config.use3dColumns ? groundY + config.overlayHeight : groundY;

		double[][] corners = ChunkGeometry.corners(cx, cz);

		switch (config.borderStyle) {
			case SOLID -> drawSolidEdges(corners, groundY, top, config, r, g, b, alpha);
			case DASHED -> drawDashedEdges(corners, groundY, top, config, r, g, b, alpha);
			case CORNER_BRACKETS -> drawCornerBrackets(corners, groundY, top, config, r, g, b, alpha);
			case GLOW -> {
				drawSolidEdges(corners, groundY, top, config, r, g, b, alpha * 0.4f);
				drawSolidEdges(corners, groundY, top, config, r, g, b, alpha);
			}
			case TRANSLUCENT_WALL -> {
				drawSolidEdges(corners, groundY, top, config, r, g, b, alpha);
				drawVerticalFill(corners, groundY, top, r, g, b, alpha * 0.15f);
			}
		}

		if (config.glowEnabled && config.borderStyle != RenderStyle.GLOW) {
			drawSolidEdges(corners, groundY, top, config, r, g, b, alpha * 0.35f * config.glowIntensity);
		}

		if (selected && config.renderSelectedHighlight) {
			drawVerticalFill(corners, groundY, groundY + 0.5, r, g, b, 0.25f);
		}
	}

	private double estimateRenderHeight(MinecraftClient client, ChunkInspectionData data, int cx, int cz) {
		if (data != null && data.loaded) {
			return data.avgSurfaceHeight;
		}
		if (client.player != null) {
			return client.player.getY();
		}
		return 64;
	}

	private void drawSolidEdges(double[][] corners, double y0, double y1, ModConfig config,
								 float r, float g, float b, float a) {
		for (int i = 0; i < 4; i++) {
			double[] c1 = corners[i];
			double[] c2 = corners[(i + 1) % 4];
			lineBatch.segment(c1[0], y0, c1[1], c2[0], y0, c2[1], r, g, b, a);
			if (y1 > y0) {
				lineBatch.segment(c1[0], y1, c1[1], c2[0], y1, c2[1], r, g, b, a);
				lineBatch.segment(c1[0], y0, c1[1], c1[0], y1, c1[1], r, g, b, a);
			}
		}
	}

	private void drawDashedEdges(double[][] corners, double y0, double y1, ModConfig config,
								  float r, float g, float b, float a) {
		int dash = Math.max(1, config.dashLength);
		int gap = Math.max(1, config.dashGap);
		int period = dash + gap;
		for (int i = 0; i < 4; i++) {
			double[] c1 = corners[i];
			double[] c2 = corners[(i + 1) % 4];
			double dx = c2[0] - c1[0];
			double dz = c2[1] - c1[1];
			double length = Math.sqrt(dx * dx + dz * dz);
			double ux = dx / length;
			double uz = dz / length;
			double traveled = 0;
			while (traveled < length) {
				double segEnd = Math.min(length, traveled + dash);
				double sx1 = c1[0] + ux * traveled;
				double sz1 = c1[1] + uz * traveled;
				double sx2 = c1[0] + ux * segEnd;
				double sz2 = c1[1] + uz * segEnd;
				lineBatch.segment(sx1, y0, sz1, sx2, y0, sz2, r, g, b, a);
				if (y1 > y0) {
					lineBatch.segment(sx1, y1, sz1, sx2, y1, sz2, r, g, b, a);
				}
				traveled += period;
			}
		}
	}

	private void drawCornerBrackets(double[][] corners, double y0, double y1, ModConfig config,
									 float r, float g, float b, float a) {
		int len = Math.max(1, config.cornerBracketLength);
		for (int i = 0; i < 4; i++) {
			double[] corner = corners[i];
			double[] prev = corners[(i + 3) % 4];
			double[] next = corners[(i + 1) % 4];

			double toPrevX = normalize(prev[0] - corner[0]);
			double toPrevZ = normalize(prev[1] - corner[1]);
			double toNextX = normalize(next[0] - corner[0]);
			double toNextZ = normalize(next[1] - corner[1]);

			lineBatch.segment(corner[0], y0, corner[1],
					corner[0] + toPrevX * len, y0, corner[1] + toPrevZ * len, r, g, b, a);
			lineBatch.segment(corner[0], y0, corner[1],
					corner[0] + toNextX * len, y0, corner[1] + toNextZ * len, r, g, b, a);

			if (y1 > y0) {
				lineBatch.segment(corner[0], y1, corner[1],
						corner[0] + toPrevX * len, y1, corner[1] + toPrevZ * len, r, g, b, a);
				lineBatch.segment(corner[0], y1, corner[1],
						corner[0] + toNextX * len, y1, corner[1] + toNextZ * len, r, g, b, a);
				lineBatch.segment(corner[0], y0, corner[1], corner[0], y1, corner[1], r, g, b, a);
			}
		}
	}

	private double normalize(double v) {
		if (v == 0) {
			return 0;
		}
		return v / 16.0;
	}

	private void drawVerticalFill(double[][] corners, double y0, double y1, float r, float g, float b, float a) {
		// Drawn as a loose line "curtain": several horizontal passes
		// between y0 and y1, which reads as a translucent wall at
		// normal view distance while staying inside the simple line
		// pipeline (no extra shader/quad pass needed).
		int passes = 6;
		for (int p = 0; p <= passes; p++) {
			double y = y0 + (y1 - y0) * (p / (double) passes);
			for (int i = 0; i < 4; i++) {
				double[] c1 = corners[i];
				double[] c2 = corners[(i + 1) % 4];
				lineBatch.segment(c1[0], y, c1[1], c2[0], y, c2[1], r, g, b, a);
			}
		}
	}

	private void renderWaypointBeams(MinecraftClient client, ModConfig config, Vec3d camPos) {
		if (client.player == null) {
			return;
		}
		String dimId = client.world.getRegistryKey().getValue().toString();
		List<Waypoint> waypoints = AdvChunkVisClient.waypointManager().inDimension(dimId);
		lineBatch.begin();
		for (Waypoint wp : waypoints) {
			if (!wp.visible) {
				continue;
			}
			double dist = wp.distanceTo(client.player.getX(), client.player.getY(), client.player.getZ());
			if (dist > config.waypointMaxRenderDistance) {
				continue;
			}
			float r = ColorUtil.redF(wp.color);
			float g = ColorUtil.greenF(wp.color);
			float b = ColorUtil.blueF(wp.color);
			lineBatch.segment(wp.x + 0.5, wp.y, wp.z + 0.5, wp.x + 0.5, wp.y + 320, wp.z + 0.5,
					r, g, b, config.waypointBeamOpacity);
		}
		lineBatch.end(null);
	}

	private void renderLabels(WorldRenderContext context, MinecraftClient client, ModConfig config,
							   ChunkPos playerChunk, int radius, Vec3d camPos) {
		TextRenderer textRenderer = client.textRenderer;
		VertexConsumerProvider.Immediate immediate = client.getBufferBuilders().getEntityVertexConsumers();
		MatrixStack matrices = context.matrixStack();
		if (matrices == null) {
			return;
		}

		for (int dx = -radius; dx <= radius; dx++) {
			for (int dz = -radius; dz <= radius; dz++) {
				int cx = playerChunk.x + dx;
				int cz = playerChunk.z + dz;
				double labelX = ChunkGeometry.centerX(cx);
				double labelZ = ChunkGeometry.centerZ(cz);
				double groundY = estimateGroundForLabel(client, cx, cz);

				double distSq = camPos.squaredDistanceTo(labelX, groundY, labelZ);
				if (distSq > (double) config.maxLabelRenderDistance * config.maxLabelRenderDistance) {
					continue;
				}

				Text label = Text.literal(cx + ", " + cz);
				renderBillboardText(matrices, immediate, textRenderer, label, labelX, groundY + 0.6, labelZ, camPos);
			}
		}

		if (config.renderWaypoints) {
			renderWaypointLabels(client, config, matrices, immediate, textRenderer, camPos);
		}

		immediate.draw();
	}

	private void renderWaypointLabels(MinecraftClient client, ModConfig config, MatrixStack matrices,
									   VertexConsumerProvider.Immediate immediate, TextRenderer textRenderer,
									   Vec3d camPos) {
		if (client.player == null) {
			return;
		}
		String dimId = client.world.getRegistryKey().getValue().toString();
		for (Waypoint wp : AdvChunkVisClient.waypointManager().inDimension(dimId)) {
			if (!wp.visible) {
				continue;
			}
			double dist = wp.distanceTo(client.player.getX(), client.player.getY(), client.player.getZ());
			if (dist > config.waypointMaxRenderDistance) {
				continue;
			}
			StringBuilder sb = new StringBuilder(wp.name);
			if (config.waypointShowCoordinates) {
				sb.append(" [").append(wp.coordinateString()).append("]");
			}
			if (config.waypointShowDistance) {
				sb.append(" (").append((int) dist).append("m)");
			}
			renderBillboardText(matrices, immediate, textRenderer, Text.literal(sb.toString()),
					wp.x + 0.5, wp.y + 1.2, wp.z + 0.5, camPos);
		}
	}

	private void renderBillboardText(MatrixStack matrices, VertexConsumerProvider.Immediate immediate,
									  TextRenderer textRenderer, Text text, double x, double y, double z, Vec3d camPos) {
		matrices.push();
		matrices.translate(x - camPos.x, y - camPos.y, z - camPos.z);
		matrices.multiply(MinecraftClient.getInstance().gameRenderer.getCamera().getRotation());
		matrices.scale(-0.025f, -0.025f, 0.025f);

		float width = textRenderer.getWidth(text);
		matrices.translate(-width / 2.0, 0, 0);

		Matrix4f positionMatrix = matrices.peek().getPositionMatrix();
		textRenderer.draw(text, 0, 0, 0xFFFFFF, false, positionMatrix, immediate,
				TextRenderer.TextLayerType.SEE_THROUGH, 0x40000000, 0xF000F0);
		matrices.pop();
	}

	private double estimateGroundForLabel(MinecraftClient client, int cx, int cz) {
		ChunkInspectionData data = AdvChunkVisClient.chunkCache()
				.get(com.chunkvision.advchunkvis.perf.ChunkDataCache.key(cx, cz,
						client.world.getRegistryKey().getValue().toString().hashCode()));
		if (data != null && data.loaded) {
			return data.avgSurfaceHeight;
		}
		return client.player != null ? client.player.getY() : 64;
	}

	private ChunkState classify(int cx, int cz, ChunkPos playerChunk, ChunkInspectionData data) {
		if (cx == playerChunk.x && cz == playerChunk.z) {
			return ChunkState.PLAYER_CURRENT;
		}
		if (data != null) {
			if (data.anomalyFlag) {
				return ChunkState.ANOMALY;
			}
			if (!data.loaded) {
				return data.everExplored ? ChunkState.EXPLORED : ChunkState.UNEXPLORED;
			}
			return ChunkState.LOADED;
		}
		return ChunkState.UNLOADED;
	}
}
