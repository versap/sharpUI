package dev.sharpui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * In-game colour settings. Left column: pick which colour to edit.
 * Right column: hex box + R/G/B sliders for that colour, plus live previews.
 * Changes apply instantly and are saved when the screen closes.
 */
public class SharpSettingsScreen extends Screen {
	private static final int COLUMN = 155;
	private static final int GAP = 10;
	private static final int ROW = 20;
	private static final int ROW_STEP = 24;
	private static final int WHITE = 0xFFFFFFFF;
	private static final int MUTED = 0xFFA0A0A0;
	private static final int SMALL = 20;

	private enum Slot {
		BG_TOP("Background Top"),
		BG_BOTTOM("Background Bottom"),
		ACCENT("Accent"),
		SURFACE("Buttons"),
		PANEL("Panels");

		final String label;

		Slot(String label) {
			this.label = label;
		}

		int defaultValue() {
			return switch (this) {
				case BG_TOP -> Theme.DEFAULT_BG_TOP;
				case BG_BOTTOM -> Theme.DEFAULT_BG_BOTTOM;
				case ACCENT -> Theme.DEFAULT_ACCENT;
				case SURFACE -> Theme.DEFAULT_SURFACE;
				case PANEL -> Theme.DEFAULT_PANEL;
			};
		}

		int get() {
			return switch (this) {
				case BG_TOP -> Theme.bgTop;
				case BG_BOTTOM -> Theme.bgBottom;
				case ACCENT -> Theme.accent;
				case SURFACE -> Theme.surface;
				case PANEL -> Theme.panel;
			};
		}

		void set(int rgb) {
			rgb &= 0xFFFFFF;
			switch (this) {
				case BG_TOP -> Theme.bgTop = rgb;
				case BG_BOTTOM -> Theme.bgBottom = rgb;
				case ACCENT -> Theme.accent = rgb;
				case SURFACE -> Theme.surface = rgb;
				case PANEL -> Theme.panel = rgb;
			}
			Theme.apply();
		}
	}

	private final Screen parent;
	private Slot selected = Slot.BG_TOP;
	private final Button[] slotButtons = new Button[Slot.values().length];
	private EditBox hexBox;
	private ChannelSlider red, green, blue;
	private boolean syncing;
	private int left, right, topY, listY, previewY;

	public SharpSettingsScreen(Screen parent) {
		super(Component.literal("SharpUI Settings"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SharpConfig.ensureLoaded();
		int contentHeight = ROW + GAP + Slot.values().length * ROW_STEP + GAP + ROW + 4 + ROW;
		this.left = this.width / 2 - COLUMN - GAP / 2;
		this.right = this.width / 2 + GAP / 2;
		this.topY = Math.max(28, (this.height - contentHeight) / 2);
		this.listY = this.topY + ROW + GAP;
		this.previewY = this.listY + 4 * ROW_STEP;

		// Row 1: style toggle and opacity.
		this.addRenderableWidget(Button.builder(this.styleLabel(), button -> {
			Theme.style = Theme.glass() ? Theme.Style.FLAT : Theme.Style.GLASS;
			Theme.apply();
			button.setMessage(this.styleLabel());
		}).bounds(this.left, this.topY, COLUMN, ROW).build());
		this.addRenderableWidget(new OpacitySlider(this.right, this.topY));

		// Left column: which colour to edit.
		Slot[] slots = Slot.values();
		for (int i = 0; i < slots.length; i++) {
			Slot slot = slots[i];
			int y = this.listY + i * ROW_STEP;
			this.slotButtons[i] = this.addRenderableWidget(
				Button.builder(Component.literal(slot.label), button -> this.select(slot))
					.bounds(this.left, y, COLUMN - SMALL - 4, ROW)
					.build()
			);
			// Per-colour reset.
			this.addRenderableWidget(
				Button.builder(Component.literal("\u21BA"), button -> {
					slot.set(slot.defaultValue());
					this.select(slot);
				})
					.bounds(this.left + COLUMN - SMALL, y, SMALL, ROW)
					.tooltip(Tooltip.create(Component.literal("Reset " + slot.label + " to default")))
					.build()
			);
		}

		// Right column: editor for the selected colour.
		this.hexBox = new EditBox(this.font, this.right, this.listY, COLUMN, ROW, Component.literal("Hex colour"));
		this.hexBox.setMaxLength(7);
		this.hexBox.setResponder(text -> {
			if (this.syncing) return;
			int rgb = SharpConfig.parseHex(text);
			if (rgb >= 0) {
				this.selected.set(rgb);
				this.syncSliders();
			}
		});
		this.addRenderableWidget(this.hexBox);
		this.red = this.addRenderableWidget(new ChannelSlider(this.right, this.listY + ROW_STEP, "Red", 16));
		this.green = this.addRenderableWidget(new ChannelSlider(this.right, this.listY + 2 * ROW_STEP, "Green", 8));
		this.blue = this.addRenderableWidget(new ChannelSlider(this.right, this.listY + 3 * ROW_STEP, "Blue", 0));

		// Footer.
		int footerY = this.listY + slots.length * ROW_STEP - ROW_STEP + ROW + GAP;
		this.addRenderableWidget(Button.builder(Component.literal("Presets..."), button -> {
			SharpConfig.save();
			this.minecraft.gui.setScreen(new SharpPresetsScreen(this));
		}).bounds(this.left, footerY, COLUMN, ROW).build());
		this.addRenderableWidget(Button.builder(Component.literal("Reset All"), button -> {
			Theme.resetColors();
			Theme.apply();
			this.rebuildWidgets();
		}).tooltip(Tooltip.create(Component.literal("Reset every colour and opacity to default")))
			.bounds(this.right, footerY, COLUMN, ROW).build());
		this.addRenderableWidget(Button.builder(Component.literal("Done"), button -> this.onClose())
			.bounds(this.left, footerY + ROW + 4, COLUMN * 2 + GAP, ROW).build());

		this.select(this.selected);
	}

	private Component styleLabel() {
		return Component.literal("Style: " + (Theme.glass() ? "Glass" : "Flat"));
	}

	private void select(Slot slot) {
		this.selected = slot;
		this.syncSliders();
		this.syncing = true;
		this.hexBox.setValue(SharpConfig.hex(slot.get()));
		this.syncing = false;
	}

	private void syncSliders() {
		int rgb = this.selected.get();
		this.red.show(rgb);
		this.green.show(rgb);
		this.blue.show(rgb);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, this.topY - 16, WHITE);

		// Colour swatch on each slot button, and an accent outline on the selected one.
		Slot[] slots = Slot.values();
		for (int i = 0; i < slots.length; i++) {
			Button button = this.slotButtons[i];
			int sx = button.getRight() - 16;
			int sy = button.getY() + 4;
			graphics.fill(sx, sy, sx + 12, sy + 12, 0xFF000000 | slots[i].get());
			Theme.edge(graphics, sx, sy, sx + 12, sy + 12, 0x80FFFFFF);
			if (slots[i] == this.selected) {
				Theme.edge(graphics, button.getX(), button.getY(), button.getRight(), button.getBottom(), Theme.ACCENT);
			}
		}

		// Previews: the selected colour, and the background gradient (not visible behind menus while in a world).
		int half = (COLUMN - 4) / 2;
		int py = this.previewY;
		graphics.fill(this.right, py, this.right + half, py + ROW, 0xFF000000 | this.selected.get());
		Theme.edge(graphics, this.right, py, this.right + half, py + ROW, 0x80FFFFFF);
		int gx = this.right + COLUMN - half;
		graphics.fillGradient(gx, py, this.right + COLUMN, py + ROW, Theme.BG_TOP, Theme.BG_BOTTOM);
		Theme.edge(graphics, gx, py, this.right + COLUMN, py + ROW, 0x80FFFFFF);
		graphics.centeredText(this.font, Component.literal("Gradient"), gx + half / 2, py + 6, MUTED);
	}

	@Override
	public void onClose() {
		this.minecraft.gui.setScreen(this.parent);
	}

	@Override
	public void removed() {
		SharpConfig.save();
		super.removed();
	}

	/** One 0-255 channel of the selected colour. */
	private class ChannelSlider extends AbstractSliderButton {
		private final String label;
		private final int shift;

		ChannelSlider(int x, int y, String label, int shift) {
			super(x, y, COLUMN, ROW, Component.empty(), 0.0);
			this.label = label;
			this.shift = shift;
			this.updateMessage();
		}

		private int channel() {
			return (int) Math.round(this.value * 255.0);
		}

		/** Show a colour's channel without writing it back. */
		void show(int rgb) {
			this.value = ((rgb >> this.shift) & 0xFF) / 255.0;
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.literal(this.label + ": " + this.channel()));
		}

		@Override
		protected void applyValue() {
			Slot slot = SharpSettingsScreen.this.selected;
			int rgb = slot.get() & ~(0xFF << this.shift) | (this.channel() << this.shift);
			slot.set(rgb);
			SharpSettingsScreen.this.syncing = true;
			SharpSettingsScreen.this.hexBox.setValue(SharpConfig.hex(rgb));
			SharpSettingsScreen.this.syncing = false;
		}
	}

	private static class OpacitySlider extends AbstractSliderButton {
		OpacitySlider(int x, int y) {
			super(x, y, COLUMN, ROW, Component.empty(),
				(Theme.opacity - Theme.MIN_OPACITY) / (Theme.MAX_OPACITY - Theme.MIN_OPACITY));
			this.updateMessage();
		}

		@Override
		protected void updateMessage() {
			this.setMessage(Component.literal("Opacity: " + Math.round(Theme.opacity * 100) + "%"));
		}

		@Override
		protected void applyValue() {
			Theme.opacity = (float) (Theme.MIN_OPACITY + this.value * (Theme.MAX_OPACITY - Theme.MIN_OPACITY));
			Theme.apply();
		}
	}
}
