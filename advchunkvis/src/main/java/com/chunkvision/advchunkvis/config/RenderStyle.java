package com.chunkvision.advchunkvis.config;

/**
 * The visual style used to draw a chunk border.
 */
public enum RenderStyle {
	SOLID("advchunkvis.style.solid"),
	DASHED("advchunkvis.style.dashed"),
	CORNER_BRACKETS("advchunkvis.style.corner_brackets"),
	GLOW("advchunkvis.style.glow"),
	TRANSLUCENT_WALL("advchunkvis.style.translucent_wall");

	private final String translationKey;

	RenderStyle(String translationKey) {
		this.translationKey = translationKey;
	}

	public String translationKey() {
		return translationKey;
	}

	public RenderStyle next() {
		RenderStyle[] values = values();
		return values[(this.ordinal() + 1) % values.length];
	}
}
