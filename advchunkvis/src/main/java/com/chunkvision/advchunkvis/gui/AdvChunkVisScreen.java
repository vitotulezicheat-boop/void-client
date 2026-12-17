package com.chunkvision.advchunkvis.gui;

import com.chunkvision.advchunkvis.AdvChunkVisClient;
import com.chunkvision.advchunkvis.config.ChunkState;
import com.chunkvision.advchunkvis.config.ConfigManager;
import com.chunkvision.advchunkvis.config.ModConfig;
import com.chunkvision.advchunkvis.config.PerformanceProfile;
import com.chunkvision.advchunkvis.config.RenderStyle;
import com.chunkvision.advchunkvis.gui.widget.ColorFieldWidget;
import com.chunkvision.advchunkvis.gui.widget.LabeledSliderWidget;
import com.chunkvision.advchunkvis.inspect.ChunkInspectionData;
import com.chunkvision.advchunkvis.perf.ChunkDataCache;
import com.chunkvision.advchunkvis.waypoint.Waypoint;
import com.chunkvision.advchunkvis.waypoint.WaypointManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.network.chat.Component;

import java.util.List;
import java.util.Map;

/**
 * The single premium dark-purple/black GUI, with the eight tabs
 * called for: Dashboard, ChunkAccess Visualizer, ChunkAccess Inspector, World
 * Information, Rendering, Waypoints, Performance, Advanced Settings.
 *
 * All widgets read from and write directly to the live
 * {@link ModConfig} instance, saving on every change, so the effect
 * is visible in the world immediately (the renderer reads the same
 * instance every frame) with nothing left in an "unsaved" limbo.
 */
public class AdvChunkVisScreen extends Screen {

	private static final int TAB_BAR_HEIGHT = 24;
	private static final int CONTENT_MARGIN = 10;

	private ModTab activeTab = ModTab.DASHBOARD;
	private final Screen parent;
	private final ModConfig config = AdvChunkVisClient.config();

	private int renderingColorsTop = -1;

	public AdvChunkVisScreen(Screen parent) {
		super(Component.translatable("advchunkvis.gui.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		buildTabBar();
		buildActiveTabContent();
	}

	private void buildTabBar() {
		int tabCount = ModTab.values().length;
		int totalWidth = Math.min(width - 2 * CONTENT_MARGIN, 560);
		int startX = (width - totalWidth) / 2;
		int tabWidth = totalWidth / tabCount;
		int y = 6;

		for (int i = 0; i < tabCount; i++) {
			ModTab tab = ModTab.values()[i];
			int x = startX + i * tabWidth;
			addDrawableChild(new TabButton(x, y, tabWidth - 2, 18, tab));
		}
	}

	private void buildActiveTabContent() {
		int contentTop = TAB_BAR_HEIGHT + 14;
		switch (activeTab) {
			case DASHBOARD -> buildDashboard(contentTop);
			case VISUALIZER -> buildVisualizer(contentTop);
			case INSPECTOR -> buildInspector(contentTop);
			case WORLD_INFO -> buildWorldInfo(contentTop);
			case RENDERING -> buildRendering(contentTop);
			case WAYPOINTS -> buildWaypoints(contentTop);
			case PERFORMANCE -> buildPerformance(contentTop);
			case ADVANCED -> buildAdvanced(contentTop);
		}
	}

	private void switchTab(ModTab tab) {
		this.activeTab = tab;
		clearChildren();
		buildTabBar();
		buildActiveTabContent();
	}

	// ---------------------------------------------------------------
	// Dashboard
	// ---------------------------------------------------------------

	private void buildDashboard(int top) {
		int colX = width / 2 - 150;
		int y = top + 50;

		addDrawableChild(toggleButton(colX, y, "Overlay Enabled", config.overlayEnabled, v -> {
			config.overlayEnabled = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(colX, y, "Coordinate Labels", config.renderLabels, v -> {
			config.renderLabels = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(colX, y, "Waypoint Rendering", config.renderWaypoints, v -> {
			config.renderWaypoints = v;
			ConfigManager.save();
		}));
		y += 30;

		addDrawableChild(Button.builder(Component.literal("Open Full Visualizer Settings"), b -> switchTab(ModTab.VISUALIZER))
				.dimensions(colX, y, 300, 20).build());
		y += 24;
		addDrawableChild(Button.builder(Component.literal("Manage Waypoints"), b -> switchTab(ModTab.WAYPOINTS))
				.dimensions(colX, y, 300, 20).build());
		y += 24;
		addDrawableChild(Button.builder(Component.literal("Reset All Settings To Defaults"), b -> {
			config.resetToDefaults();
			ConfigManager.save();
			AdvChunkVisClient.onPerformanceSettingsChanged();
			switchTab(ModTab.DASHBOARD);
		}).dimensions(colX, y, 300, 20).build());
	}

	// ---------------------------------------------------------------
	// ChunkAccess Visualizer
	// ---------------------------------------------------------------

	private void buildVisualizer(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 1, config.performanceProfile.maxRadius, config.visualizationRadius,
				v -> "Radius: " + v.intValue() + " chunks",
				v -> {
					config.visualizationRadius = v.intValue();
					ConfigManager.save();
				}));
		y += 24;

		addDrawableChild(CycleButton.<RenderStyle>builder(style -> Component.literal(style.name().replace('_', ' ')))
				.values(RenderStyle.values())
				.initially(config.borderStyle)
				.build(x, y, w, 20, Component.literal("Border Style"), (btn, value) -> {
					config.borderStyle = value;
					ConfigManager.save();
				}));
		y += 24;

		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 0.05, 1.0, config.opacity,
				v -> "Opacity: " + Math.round(v * 100) + "%",
				v -> {
					config.opacity = v.floatValue();
					ConfigManager.save();
				}));
		y += 24;

		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 0.5, 8.0, config.lineThickness,
				v -> String.format("Thickness: %.1f", v),
				v -> {
					config.lineThickness = v.floatValue();
					ConfigManager.save();
				}));
		y += 24;

		addDrawableChild(toggleButton(x, y, "Neon Glow", config.glowEnabled, v -> {
			config.glowEnabled = v;
			ConfigManager.save();
		}));
		y += 24;

		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 0.0, 1.0, config.glowIntensity,
				v -> "Glow Intensity: " + Math.round(v * 100) + "%",
				v -> {
					config.glowIntensity = v.floatValue();
					ConfigManager.save();
				}));
		y += 24;

		addDrawableChild(toggleButton(x, y, "Color By ChunkAccess State", config.colorByState, v -> {
			config.colorByState = v;
			ConfigManager.save();
		}));
		y += 24;

		addDrawableChild(toggleButton(x, y, "Selected ChunkAccess Highlight", config.renderSelectedHighlight, v -> {
			config.renderSelectedHighlight = v;
			ConfigManager.save();
		}));
	}

	// ---------------------------------------------------------------
	// ChunkAccess Inspector
	// ---------------------------------------------------------------

	private void buildInspector(int top) {
		int x = width / 2 - 150;
		int y = top + 20;

		addDrawableChild(Button.builder(Component.literal("Select ChunkAccess Under Crosshair"), b -> {
			if (client != null) {
				AdvChunkVisClient.selectionManager().selectUnderCrosshair(client);
			}
		}).dimensions(x, y, 300, 20).build());
		y += 24;
		addDrawableChild(Button.builder(Component.literal("Clear Selection"), b ->
				AdvChunkVisClient.selectionManager().clear())
				.dimensions(x, y, 300, 20).build());
		// The actual inspection readout is drawn live in render(), below
		// the buttons, since it needs to reflect the latest sampled data
		// every frame rather than a value frozen at init() time.
	}

	// ---------------------------------------------------------------
	// World Information
	// ---------------------------------------------------------------

	private void buildWorldInfo(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(toggleButton(x, y, "Show Biome Info", config.showBiomeInfo, v -> {
			config.showBiomeInfo = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Show Heightmaps", config.showHeightmap, v -> {
			config.showHeightmap = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Show Block Distribution", config.showBlockDistribution, v -> {
			config.showBlockDistribution = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Detect Terrain Anomalies", config.detectAnomalies, v -> {
			config.detectAnomalies = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Compare Neighbor Chunks", config.compareNeighborChunks, v -> {
			config.compareNeighborChunks = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 1, 4, config.blockDistributionSampleStep,
				v -> "Sample Step: every " + v.intValue() + " blocks",
				v -> {
					config.blockDistributionSampleStep = v.intValue();
					ConfigManager.save();
				}));
	}

	// ---------------------------------------------------------------
	// Rendering
	// ---------------------------------------------------------------

	private void buildRendering(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(toggleButton(x, y, "3D Column Rendering", config.use3dColumns, v -> {
			config.use3dColumns = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 0.5, 16.0, config.overlayHeight,
				v -> String.format("Column Height: %.1f", v),
				v -> {
					config.overlayHeight = v.floatValue();
					ConfigManager.save();
				}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Translucent Overlay", config.translucentOverlay, v -> {
			config.translucentOverlay = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Shadow Effect", config.shadowEffect, v -> {
			config.shadowEffect = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w / 2 - 2, 20, 1, 16, config.dashLength,
				v -> "Dash: " + v.intValue(),
				v -> {
					config.dashLength = v.intValue();
					ConfigManager.save();
				}));
		addDrawableChild(new LabeledSliderWidget(x + w / 2 + 2, y, w / 2 - 2, 20, 1, 16, config.dashGap,
				v -> "Gap: " + v.intValue(),
				v -> {
					config.dashGap = v.intValue();
					ConfigManager.save();
				}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 1, 8, config.cornerBracketLength,
				v -> "Corner Bracket Length: " + v.intValue(),
				v -> {
					config.cornerBracketLength = v.intValue();
					ConfigManager.save();
				}));
		y += 30;
		// The "Per-State Border Colors" heading above this row of fields
		// is drawn live in render() (it needs the Font/GuiGraphicsExtractor
		// that aren't available here in init()); renderingColorsTop
		// records where that row starts so render() can align the label.
		renderingColorsTop = y;
		int colorY = y;
		int col = 0;
		for (ChunkState state : ChunkState.values()) {
			int cx = x + (col % 2) * (w / 2 + 4);
			int cy = colorY + (col / 2) * 22;
			addDrawableChild(new StateColorRow(cx, cy, w / 2 - 6, state));
			col++;
		}
	}

	/** A compact color field bound to one {@link ChunkState}'s configured color. */
	private class StateColorRow extends ColorFieldWidget {
		StateColorRow(int x, int y, int width, ChunkState state) {
			super(AdvChunkVisScreen.this.textRenderer, x, y, width, 16, config.colorFor(state), rgb -> {
				config.setColorFor(state, rgb);
				ConfigManager.save();
			});
		}
	}

	// ---------------------------------------------------------------
	// Waypoints
	// ---------------------------------------------------------------

	private void buildWaypoints(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(Button.builder(Component.literal("+ New Waypoint At Current Position"), b -> {
			if (client == null || client.player == null || client.world == null) {
				return;
			}
			String dimId = client.world.getRegistryKey().getValue().toString();
			WaypointManager manager = AdvChunkVisClient.waypointManager();
			Waypoint wp = new Waypoint(
					"Waypoint " + (manager.count() + 1),
					client.player.getBlockX(), client.player.getBlockY(), client.player.getBlockZ(),
					dimId, 0xF72585, "General");
			manager.add(wp);
			switchTab(ModTab.WAYPOINTS);
		}).dimensions(x, y, (w - 6) / 2, 20).build());

		addDrawableChild(Button.builder(Component.literal("Export Collection"), b -> {
			try {
				java.nio.file.Path exportPath = net.fabricmc.loader.api.FabricLoader.getInstance().getConfigDir()
						.resolve("advchunkvis_export_" + System.currentTimeMillis() + ".json");
				AdvChunkVisClient.waypointManager().exportCollection(exportPath, null);
				notifyPlayer("Exported waypoints to " + exportPath.getFileName());
			} catch (java.io.IOException e) {
				notifyPlayer("Export failed: " + e.getMessage());
			}
		}).dimensions(x + (w + 6) / 2, y, (w - 6) / 2, 20).build());
		y += 26;

		List<Waypoint> waypoints = AdvChunkVisClient.waypointManager().all();
		int maxRows = Math.max(0, (height - y - 40) / 22);
		int shown = Math.min(maxRows, waypoints.size());
		for (int i = 0; i < shown; i++) {
			Waypoint wp = waypoints.get(i);
			addDrawableChild(new WaypointRow(x, y, w, wp));
			addDrawableChild(Button.builder(Component.literal(wp.visible ? "V" : "H"), b -> {
				wp.visible = !wp.visible;
				AdvChunkVisClient.waypointManager().update(wp);
				switchTab(ModTab.WAYPOINTS);
			}).dimensions(x + w - 34, y, 16, 18).build());
			addDrawableChild(Button.builder(Component.literal("X"), b -> {
				AdvChunkVisClient.waypointManager().remove(wp.id);
				notifyPlayer(Component.translatable("advchunkvis.message.waypoint_removed", wp.name).getString());
				switchTab(ModTab.WAYPOINTS);
			}).dimensions(x + w - 17, y, 17, 18).build());
			y += 22;
		}

		if (waypoints.size() > shown) {
			addDrawableChild(Button.builder(
					Component.literal("+" + (waypoints.size() - shown) + " more (resize window or delete some)"),
					b -> {}).dimensions(x, y, w, 16).build());
		}
	}

	private void notifyPlayer(String message) {
		if (client != null && client.player != null) {
			client.player.sendMessage(Component.literal("[ChunkVis] " + message), true);
		}
	}

	private class WaypointRow extends Button {
		private final Waypoint waypoint;

		WaypointRow(int x, int y, int width, Waypoint waypoint) {
			super(x, y, width - 36, 18, Component.literal(rowLabel(waypoint)), b -> {}, DEFAULT_NARRATION_SUPPLIER);
			this.waypoint = waypoint;
		}

		private static String rowLabel(Waypoint wp) {
			return "[" + wp.category + "] " + wp.name + "  (" + wp.x + ", " + wp.y + ", " + wp.z + ")";
		}

		@Override
		public void onClick(double mouseX, double mouseY) {
			// Primary click: copy coordinates (per the spec's "coordinate
			// copying" requirement). Visibility and deletion are handled
			// by the adjacent "V"/"X" buttons built alongside this row.
			if (client != null) {
				client.keyboard.setClipboard(waypoint.coordinateString());
				notifyPlayer(Component.translatable("advchunkvis.message.coords_copied").getString());
			}
		}
	}

	// ---------------------------------------------------------------
	// Performance
	// ---------------------------------------------------------------

	private void buildPerformance(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(CycleButton.<PerformanceProfile>builder(p -> Component.literal(profileLabel(p)))
				.values(PerformanceProfile.values())
				.initially(config.performanceProfile)
				.build(x, y, w, 20, Component.literal("Performance Profile"), (btn, value) -> {
					config.performanceProfile = value;
					ConfigManager.save();
					AdvChunkVisClient.onPerformanceSettingsChanged();
				}));
		y += 24;

		addDrawableChild(toggleButton(x, y, "Adaptive Processing Intervals", config.adaptiveIntervals, v -> {
			config.adaptiveIntervals = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Background Processing", config.backgroundProcessing, v -> {
			config.backgroundProcessing = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Minimize Network Chatter", config.limitNetworkChatter, v -> {
			config.limitNetworkChatter = v;
			ConfigManager.save();
		}));
		y += 24;

		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 1, 40, config.manualSampleIntervalTicks,
				v -> "Manual Sample Interval: " + v.intValue() + " ticks",
				v -> {
					config.manualSampleIntervalTicks = v.intValue();
					ConfigManager.save();
				}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 32, 2048, config.manualCacheSize,
				v -> "Manual Cache Size: " + v.intValue() + " chunks",
				v -> {
					config.manualCacheSize = v.intValue();
					ConfigManager.save();
					AdvChunkVisClient.onPerformanceSettingsChanged();
				}));
	}

	private static String profileLabel(PerformanceProfile profile) {
		return switch (profile) {
			case LOW_IMPACT -> "Low Impact";
			case BALANCED -> "Balanced";
			case HIGH_QUALITY -> "High Quality";
			case UNCAPPED -> "Uncapped";
		};
	}

	// ---------------------------------------------------------------
	// Advanced Settings
	// ---------------------------------------------------------------

	private void buildAdvanced(int top) {
		int x = width / 2 - 150;
		int y = top + 20;
		int w = 300;

		addDrawableChild(toggleButton(x, y, "Debug Logging", config.debugLogging, v -> {
			config.debugLogging = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(toggleButton(x, y, "Respect Server Restrictions", config.respectServerRestrictions, v -> {
			config.respectServerRestrictions = v;
			ConfigManager.save();
		}));
		y += 24;
		addDrawableChild(new LabeledSliderWidget(x, y, w, 20, 16, 256, config.maxLabelRenderDistance,
				v -> "Max Label Distance: " + v.intValue(),
				v -> {
					config.maxLabelRenderDistance = v.intValue();
					ConfigManager.save();
				}));
		y += 30;
		addDrawableChild(Button.builder(Component.literal("Open Controls (Keybindings)"), b -> {
			if (client != null) {
				client.setScreen(new net.minecraft.client.gui.screen.option.ControlsOptionsScreen(this, client.options));
			}
		}).dimensions(x, y, w, 20).build());
		y += 24;
		addDrawableChild(Button.builder(Component.literal("Reset All Settings To Defaults"), b -> {
			config.resetToDefaults();
			ConfigManager.save();
			AdvChunkVisClient.onPerformanceSettingsChanged();
			switchTab(ModTab.ADVANCED);
		}).dimensions(x, y, w, 20).build());
	}

	// ---------------------------------------------------------------
	// Shared helpers
	// ---------------------------------------------------------------

	private Button toggleButton(int x, int y, String label, boolean initial, java.util.function.Consumer<Boolean> onChange) {
		return CycleButton.onOffBuilder(initial)
				.build(x, y, 300, 20, Component.literal(label), (btn, value) -> onChange.accept(value));
	}

	private class TabButton extends Button {
		private final ModTab tab;

		TabButton(int x, int y, int width, int height, ModTab tab) {
			super(x, y, width, height, Component.translatable(tab.translationKey), b -> {}, DEFAULT_NARRATION_SUPPLIER);
			this.tab = tab;
		}

		@Override
		public void onClick(double mouseX, double mouseY) {
			switchTab(tab);
		}

		@Override
		public void renderWidget(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
			boolean active = tab == activeTab;
			int bg = active ? Theme.PANEL_BG_ALT : Theme.BLACK_BG;
			context.fill(getX(), getY(), getX() + getWidth(), getY() + getHeight(), bg);
			Theme.border(context, getX(), getY(), getWidth(), getHeight(), active ? Theme.ACCENT : Theme.BORDER_DIM);
			int textColor = active ? Theme.ACCENT_BRIGHT : Theme.TEXT_SECONDARY;
			context.drawCenteredTextWithShadow(textRenderer, getMessage(),
					getX() + getWidth() / 2, getY() + (getHeight() - 8) / 2, textColor);
		}
	}

	@Override
	public void render(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		renderBackground(context, mouseX, mouseY, delta);
		Theme.panel(context, CONTENT_MARGIN - 4, 2, width - 2 * (CONTENT_MARGIN - 4), height - 4);
		Theme.accentBar(context, CONTENT_MARGIN - 4, TAB_BAR_HEIGHT + 8, width - 2 * (CONTENT_MARGIN - 4));

		super.render(context, mouseX, mouseY, delta);

		context.drawCenteredTextWithShadow(textRenderer, title, width / 2, TAB_BAR_HEIGHT + 2, Theme.TEXT_MUTED);

		if (activeTab == ModTab.INSPECTOR) {
			renderInspectorReadout(context);
		} else if (activeTab == ModTab.PERFORMANCE) {
			renderPerformanceReadout(context);
		} else if (activeTab == ModTab.RENDERING && renderingColorsTop >= 0) {
			Theme.sectionLabel(context, textRenderer, "Per-State Border Colors (RGB/HEX)", width / 2 - 150, renderingColorsTop - 11);
		} else if (activeTab == ModTab.DASHBOARD) {
			renderDashboardSummary(context);
		}
	}

	@Override
	public void renderBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		context.fill(0, 0, width, height, 0xCC050008);
	}

	private void renderDashboardSummary(GuiGraphicsExtractor context) {
		int x = width / 2 - 150;
		int y = TAB_BAR_HEIGHT + 14;
		context.drawTextWithShadow(textRenderer, "Advanced ChunkAccess Visualizer - Dashboard", x, y, Theme.TEXT_PRIMARY);
		context.drawTextWithShadow(textRenderer,
				"Radius " + config.visualizationRadius + "  |  Style " + config.borderStyle.name()
						+ "  |  Waypoints " + AdvChunkVisClient.waypointManager().count(),
				x, y + 12, Theme.TEXT_SECONDARY);
		context.drawTextWithShadow(textRenderer,
				"Profile " + profileLabel(config.performanceProfile)
						+ "  |  Cache " + AdvChunkVisClient.chunkCache().size() + "/" + AdvChunkVisClient.chunkCache().capacity(),
				x, y + 24, Theme.TEXT_SECONDARY);
	}

	private void renderInspectorReadout(GuiGraphicsExtractor context) {
		int x = width / 2 - 150;
		int y = TAB_BAR_HEIGHT + 70;
		int w = 300;

		var selection = AdvChunkVisClient.selectionManager().primary();
		if (selection == null) {
			context.drawTextWithShadow(textRenderer, "No chunk selected.", x, y, Theme.TEXT_MUTED);
			return;
		}

		ChunkInspectionData data = null;
		if (client != null) {
			data = AdvChunkVisClient.chunkCache().get(ChunkDataCache.key(selection.x, selection.z,
					client.world == null ? 0 : client.world.getRegistryKey().getValue().toString().hashCode()));
		}

		context.drawTextWithShadow(textRenderer, "Selected ChunkAccess: [" + selection.x + ", " + selection.z + "]", x, y, Theme.ACCENT_BRIGHT);
		y += 12;

		if (data == null) {
			context.drawTextWithShadow(textRenderer, "No data sampled yet (chunk may not be loaded).", x, y, Theme.TEXT_MUTED);
			return;
		}

		context.drawTextWithShadow(textRenderer, "Loaded: " + data.loaded + "   Explored: " + data.everExplored, x, y, Theme.TEXT_SECONDARY);
		y += 11;
		context.drawTextWithShadow(textRenderer, "Dominant Biome: " + data.dominantBiome, x, y, Theme.TEXT_SECONDARY);
		y += 11;
		context.drawTextWithShadow(textRenderer,
				String.format("Surface Height: min %d / avg %.1f / max %d", data.minSurfaceHeight, data.avgSurfaceHeight, data.maxSurfaceHeight),
				x, y, Theme.TEXT_SECONDARY);
		y += 11;
		if (data.anomalyFlag) {
			context.drawTextWithShadow(textRenderer, "Anomaly: " + data.anomalyDescription, x, y, Theme.WARNING);
			y += 11;
		}

		context.drawTextWithShadow(textRenderer, "Top Blocks:", x, y, Theme.ACCENT);
		y += 11;
		int shown = 0;
		for (Map.Entry<String, Integer> entry : data.blockDistribution.entrySet()) {
			if (shown++ >= 6) {
				break;
			}
			context.drawTextWithShadow(textRenderer, " - " + entry.getKey() + ": " + entry.getValue(), x, y, Theme.TEXT_MUTED);
			y += 10;
		}
	}

	private void renderPerformanceReadout(GuiGraphicsExtractor context) {
		int x = width / 2 - 150;
		int y = TAB_BAR_HEIGHT + 160;
		double frameMs = AdvChunkVisClient.performanceManager().averageFrameTimeMs();
		context.drawTextWithShadow(textRenderer,
				String.format("Avg render-pass time: %.3f ms   Under load: %s", frameMs, AdvChunkVisClient.performanceManager().isUnderLoad()),
				x, y, Theme.TEXT_SECONDARY);
		context.drawTextWithShadow(textRenderer,
				"Cache: " + AdvChunkVisClient.chunkCache().size() + " / " + AdvChunkVisClient.chunkCache().capacity() + " chunks",
				x, y + 11, Theme.TEXT_SECONDARY);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}

	@Override
	public void close() {
		if (client != null) {
			client.setScreen(parent);
		}
	}
}
