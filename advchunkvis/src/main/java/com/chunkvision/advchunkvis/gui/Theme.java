package com.chunkvision.advchunkvis.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The "premium dark-purple and black" visual language used across
 * every tab of {@link AdvChunkVisScreen}. Centralizing the palette
 * and the handful of drawing primitives here means every panel
 * looks consistent, and a future theme (config.guiTheme) only has
 * to change this one class.
 */
public final class Theme {

	private Theme() {
	}

	public static final int BLACK_BG = 0xF0100014;
	public static final int PANEL_BG = 0xF0170A22;
	public static final int PANEL_BG_ALT = 0xF01E0E2E;
	public static final int BORDER = 0xFF6A2FBF;
	public static final int BORDER_DIM = 0xFF3A1A5C;
	public static final int ACCENT = 0xFFB15DFF;
	public static final int ACCENT_BRIGHT = 0xFFD9A6FF;
	public static final int ACCENT_HOVER = 0xFFE8C7FF;
	public static final int TEXT_PRIMARY = 0xFFF0E6FF;
	public static final int TEXT_SECONDARY = 0xFFB9A3D9;
	public static final int TEXT_MUTED = 0xFF7C6894;
	public static final int SUCCESS = 0xFF00F5D4;
	public static final int WARNING = 0xFFFEE440;
	public static final int DANGER = 0xFFFF4D6D;

	public static void panel(GuiGraphicsExtractor ctx, int x, int y, int width, int height) {
		ctx.fill(x, y, x + width, y + height, PANEL_BG);
		border(ctx, x, y, width, height, BORDER_DIM);
	}

	public static void panelAlt(GuiGraphicsExtractor ctx, int x, int y, int width, int height) {
		ctx.fill(x, y, x + width, y + height, PANEL_BG_ALT);
		border(ctx, x, y, width, height, BORDER_DIM);
	}

	public static void border(GuiGraphicsExtractor ctx, int x, int y, int width, int height, int color) {
		ctx.fill(x, y, x + width, y + 1, color);
		ctx.fill(x, y + height - 1, x + width, y + height, color);
		ctx.fill(x, y, x + 1, y + height, color);
		ctx.fill(x + width - 1, y, x + width, y + height, color);
	}

	public static void accentBar(GuiGraphicsExtractor ctx, int x, int y, int width) {
		ctx.fillGradient(x, y, x + width, y + 2, ACCENT, ACCENT_BRIGHT);
	}

	public static void sectionLabel(GuiGraphicsExtractor ctx, net.minecraft.client.font.Font tr, String text, int x, int y) {
		ctx.drawText(tr, text, x, y, ACCENT_BRIGHT, false);
	}
}
