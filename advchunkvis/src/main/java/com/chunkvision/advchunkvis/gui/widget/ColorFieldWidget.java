package com.chunkvision.advchunkvis.gui.widget;

import com.chunkvision.advchunkvis.gui.Theme;
import com.chunkvision.advchunkvis.util.ColorUtil;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.Font;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * A HEX text field with a live color swatch, used for every
 * RGB/HEX-customizable color in the mod (chunk-state colors,
 * waypoint colors, etc.). Accepts "#RRGGBB", "RRGGBB" or "0xRRGGBB";
 * invalid input is rejected (field flashes red) rather than silently
 * truncated, and the swatch always reflects the last *valid* value.
 */
public class ColorFieldWidget extends EditBox {

	private int currentRgb;
	private final Consumer<Integer> onValidColor;
	private boolean lastInputValid = true;

	public ColorFieldWidget(Font textRenderer, int x, int y, int width, int height,
							 int initialRgb, Consumer<Integer> onValidColor) {
		super(textRenderer, x, y, width - 22, height, Component.literal("color"));
		this.currentRgb = initialRgb;
		this.onValidColor = onValidColor;
		setMaxLength(9);
		setValue(ColorUtil.toHexRgb(initialRgb));
		setResponder(this::handleTextChanged);
	}

	private void handleTextChanged(String text) {
		int parsed = ColorUtil.parseHex(text);
		if (parsed == -1) {
			lastInputValid = false;
			return;
		}
		lastInputValid = true;
		currentRgb = parsed & 0xFFFFFF;
		onValidColor.accept(currentRgb);
	}

	public int currentRgb() {
		return currentRgb;
	}

	public void setColor(int rgb) {
		this.currentRgb = rgb & 0xFFFFFF;
		setValue(ColorUtil.toHexRgb(this.currentRgb));
		lastInputValid = true;
	}

	/**
	 * Draws the parent text field, then the live swatch square to its
	 * right. Screen's drawable pipeline calls this automatically (it's
	 * the same hook {@link EditBox} uses), so callers never
	 * need to invoke it directly - just add the widget as normal.
	 */
	@Override
	public void extractWidgetRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractWidgetRenderState(context, mouseX, mouseY, delta);
		int swatchX = getX() + getWidth() + 4;
		int swatchY = getY();
		int size = getHeight();
		context.fill(swatchX, swatchY, swatchX + size, swatchY + size, 0xFF000000 | currentRgb);
		Theme.border(context, swatchX, swatchY, size, size, lastInputValid ? Theme.BORDER : Theme.DANGER);
	}
}
