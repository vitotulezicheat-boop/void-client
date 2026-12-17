package com.chunkvision.advchunkvis.gui.widget;

import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * A {@link AbstractSliderButton} that formats its own label from a
 * caller-supplied formatter and reports the live (0..1-mapped) value
 * back out through a callback, used throughout the Visualizer /
 * Rendering / Waypoints / Performance tabs for every numeric
 * setting (opacity, thickness, radius, intervals, etc.).
 */
public class LabeledSliderWidget extends AbstractSliderButton {

	private final double min;
	private final double max;
	private final Function<Double, String> labelFormatter;
	private final Consumer<Double> onChange;

	public LabeledSliderWidget(int x, int y, int width, int height, double min, double max, double initial,
								Function<Double, String> labelFormatter, Consumer<Double> onChange) {
		super(x, y, width, height, Component.literal(labelFormatter.apply(initial)), normalize(initial, min, max));
		this.min = min;
		this.max = max;
		this.labelFormatter = labelFormatter;
		this.onChange = onChange;
	}

	private static double normalize(double value, double min, double max) {
		if (max <= min) {
			return 0;
		}
		return (value - min) / (max - min);
	}

	private double denormalize() {
		return min + (max - min) * this.value;
	}

	@Override
	protected void updateMessage() {
		setMessage(Component.literal(labelFormatter.apply(denormalize())));
	}

	@Override
	protected void applyValue() {
		onChange.accept(denormalize());
	}
}
