package com.example.targethealth;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/** Settings screen: sliders for position and colors, with a live preview. */
public class TargetHealthConfigScreen extends Screen {
	private static final int WIDTH = 150;
	private static final int STEP = 24;

	private boolean previewAbsorption = false;

	public TargetHealthConfigScreen() {
		super(Component.literal("Target Health Settings"));
	}

	@Override
	protected void init() {
		TargetHealthConfig cfg = TargetHealthConfig.get();

		// Left column: colors
		int lx = 10;
		int y = 28;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Normal red", 0, 255, (cfg.normalColor >> 16) & 0xFF,
				v -> cfg.normalColor = (cfg.normalColor & 0x00FFFF) | (v << 16)));
		y += STEP;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Normal green", 0, 255, (cfg.normalColor >> 8) & 0xFF,
				v -> cfg.normalColor = (cfg.normalColor & 0xFF00FF) | (v << 8)));
		y += STEP;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Normal blue", 0, 255, cfg.normalColor & 0xFF,
				v -> cfg.normalColor = (cfg.normalColor & 0xFFFF00) | v));
		y += STEP + 8;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Absorb red", 0, 255, (cfg.absorptionColor >> 16) & 0xFF,
				v -> cfg.absorptionColor = (cfg.absorptionColor & 0x00FFFF) | (v << 16)));
		y += STEP;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Absorb green", 0, 255, (cfg.absorptionColor >> 8) & 0xFF,
				v -> cfg.absorptionColor = (cfg.absorptionColor & 0xFF00FF) | (v << 8)));
		y += STEP;
		addRenderableWidget(new IntSlider(lx, y, WIDTH, "Absorb blue", 0, 255, cfg.absorptionColor & 0xFF,
				v -> cfg.absorptionColor = (cfg.absorptionColor & 0xFFFF00) | v));

		// Right column: position and buttons
		int rx = this.width - WIDTH - 10;
		y = 28;
		addRenderableWidget(new IntSlider(rx, y, WIDTH, "X offset", -250, 250, cfg.offsetX, v -> cfg.offsetX = v));
		y += STEP;
		addRenderableWidget(new IntSlider(rx, y, WIDTH, "Y offset", -150, 150, cfg.offsetY, v -> cfg.offsetY = v));
		y += STEP + 8;
		addRenderableWidget(Button.builder(absorptionLabel(), button -> {
			previewAbsorption = !previewAbsorption;
			button.setMessage(absorptionLabel());
		}).pos(rx, y).size(WIDTH, 20).build());
		y += STEP;
		addRenderableWidget(Button.builder(Component.literal("Reset to defaults"), button -> {
			cfg.resetToDefaults();
			rebuildWidgets();
		}).pos(rx, y).size(WIDTH, 20).build());
		y += STEP;
		addRenderableWidget(Button.builder(Component.literal("Done"), button -> onClose())
				.pos(rx, y).size(WIDTH, 20).build());
	}

	private Component absorptionLabel() {
		return Component.literal("Preview absorption: " + (previewAbsorption ? "ON" : "OFF"));
	}

	@Override
	public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
		renderBackground(graphics, mouseX, mouseY, delta);
		super.render(graphics, mouseX, mouseY, delta);
		graphics.drawString(this.font, this.title, this.width / 2 - this.font.width(this.title) / 2, 8, 0xFFFFFFFF, true);

		// Live preview at the real position
		TargetHealthClient.draw(graphics, this.font, 12, 20, previewAbsorption ? 4 : 0);
	}

	@Override
	public void removed() {
		TargetHealthConfig.save();
	}

	/** A slider that shows "Label: value" and reports whole numbers. */
	private static class IntSlider extends AbstractSliderButton {
		private final String label;
		private final int min;
		private final int max;
		private final IntConsumer onChange;

		IntSlider(int x, int y, int width, String label, int min, int max, int value, IntConsumer onChange) {
			super(x, y, width, 20, Component.empty(), (value - min) / (double) (max - min));
			this.label = label;
			this.min = min;
			this.max = max;
			this.onChange = onChange;
			updateMessage();
		}

		private int current() {
			return min + (int) Math.round(this.value * (max - min));
		}

		@Override
		protected void updateMessage() {
			if (label == null) {
				return;
			}
			setMessage(Component.literal(label + ": " + current()));
		}

		@Override
		protected void applyValue() {
			onChange.accept(current());
		}
	}
}
