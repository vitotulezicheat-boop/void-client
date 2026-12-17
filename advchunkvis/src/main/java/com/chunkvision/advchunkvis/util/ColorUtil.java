package com.chunkvision.advchunkvis.util;

/**
 * Shared RGB / HEX / ARGB conversion helpers used by the config,
 * renderer and GUI code, so color math lives in exactly one place.
 */
public final class ColorUtil {

	private ColorUtil() {
	}

	public static int rgb(int r, int g, int b) {
		return ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
	}

	public static int argb(int a, int r, int g, int b) {
		return ((a & 0xFF) << 24) | ((r & 0xFF) << 16) | ((g & 0xFF) << 8) | (b & 0xFF);
	}

	public static int withAlpha(int rgb, float alpha01) {
		int a = Math.round(clamp01(alpha01) * 255f);
		return (a << 24) | (rgb & 0x00FFFFFF);
	}

	public static int red(int argbOrRgb) {
		return (argbOrRgb >> 16) & 0xFF;
	}

	public static int green(int argbOrRgb) {
		return (argbOrRgb >> 8) & 0xFF;
	}

	public static int blue(int argbOrRgb) {
		return argbOrRgb & 0xFF;
	}

	public static int alpha(int argb) {
		return (argb >>> 24) & 0xFF;
	}

	public static float redF(int argbOrRgb) {
		return red(argbOrRgb) / 255f;
	}

	public static float greenF(int argbOrRgb) {
		return green(argbOrRgb) / 255f;
	}

	public static float blueF(int argbOrRgb) {
		return blue(argbOrRgb) / 255f;
	}

	public static float alphaF(int argb) {
		return alpha(argb) / 255f;
	}

	/** Parses a "#RRGGBB", "RRGGBB", "#AARRGGBB" or "0x..." string. Returns -1 on failure. */
	public static int parseHex(String text) {
		if (text == null) {
			return -1;
		}
		String cleaned = text.trim();
		if (cleaned.startsWith("#")) {
			cleaned = cleaned.substring(1);
		} else if (cleaned.startsWith("0x") || cleaned.startsWith("0X")) {
			cleaned = cleaned.substring(2);
		}
		if (cleaned.length() != 6 && cleaned.length() != 8) {
			return -1;
		}
		try {
			long value = Long.parseLong(cleaned, 16);
			if (cleaned.length() == 6) {
				return (int) (0xFF000000L | value);
			}
			return (int) value;
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	public static String toHexRgb(int rgb) {
		return String.format("#%06X", rgb & 0xFFFFFF);
	}

	public static String toHexArgb(int argb) {
		return String.format("#%08X", argb);
	}

	private static float clamp01(float v) {
		if (v < 0f) {
			return 0f;
		}
		if (v > 1f) {
			return 1f;
		}
		return v;
	}

	/** Simple deterministic hue based on an integer seed, useful for auto-coloring categories. */
	public static int hueColor(int seed) {
		float hue = ((seed * 0.61803398875f) % 1f);
		return hsvToRgb(hue, 0.65f, 0.95f);
	}

	public static int hsvToRgb(float h, float s, float v) {
		int i = (int) (h * 6f);
		float f = h * 6f - i;
		float p = v * (1f - s);
		float q = v * (1f - f * s);
		float t = v * (1f - (1f - f) * s);
		float r;
		float g;
		float b;
		switch (i % 6) {
			case 0 -> {
				r = v;
				g = t;
				b = p;
			}
			case 1 -> {
				r = q;
				g = v;
				b = p;
			}
			case 2 -> {
				r = p;
				g = v;
				b = t;
			}
			case 3 -> {
				r = p;
				g = q;
				b = v;
			}
			case 4 -> {
				r = t;
				g = p;
				b = v;
			}
			default -> {
				r = v;
				g = p;
				b = q;
			}
		}
		return rgb(Math.round(r * 255f), Math.round(g * 255f), Math.round(b * 255f));
	}
}
