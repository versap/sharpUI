package dev.sharpui;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

/**
 * Presets: built-in looks on the left, the user's own on the right.
 * Click a preset to apply it. Type a name and press Save to store the current look.
 */
public class SharpPresetsScreen extends Screen {
	private static final int COLUMN = 155;
	private static final int GAP = 10;
	private static final int ROW = 20;
	private static final int ROW_STEP = 22;
	private static final int SMALL = 20;
	private static final int VISIBLE_ROWS = 6;
	private static final int CUSTOM_PER_PAGE = VISIBLE_ROWS - 1; // last row holds the page arrows
	private static final int WHITE = 0xFFFFFFFF;
	private static final int MUTED = 0xFFA0A0A0;

	private final Screen parent;
	private final List<Button> presetButtons = new ArrayList<>();
	private final List<Preset> buttonPresets = new ArrayList<>();
	private String nameText = "";
	private int page;
	private Preset pendingDelete;
	private int left, right, topY, listY;

	public SharpPresetsScreen(Screen parent) {
		super(Component.literal("SharpUI Presets"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		SharpConfig.ensureLoaded();
		this.presetButtons.clear();
		this.buttonPresets.clear();

		int contentHeight = ROW + 16 + VISIBLE_ROWS * ROW_STEP + GAP + ROW;
		this.left = this.width / 2 - COLUMN - GAP / 2;
		this.right = this.width / 2 + GAP / 2;
		this.topY = Math.max(28, (this.height - contentHeight) / 2);
		this.listY = this.topY + ROW + 16;
		int fullWidth = COLUMN * 2 + GAP;

		// Name box + Save.
		int saveWidth = 80;
		EditBox nameBox = new EditBox(this.font, this.left, this.topY, fullWidth - saveWidth - 4, ROW, Component.literal("Preset name"));
		nameBox.setMaxLength(32);
		nameBox.setHint(Component.literal("Name your current look..."));
		nameBox.setValue(this.nameText);
		nameBox.setResponder(text -> this.nameText = text);
		this.addRenderableWidget(nameBox);
		this.addRenderableWidget(Button.builder(Component.literal("Save"), button -> {
			String name = this.nameText.trim();
			if (name.isEmpty()) name = "Preset " + (SharpConfig.CUSTOM_PRESETS.size() + 1);
			SharpConfig.saveCustomPreset(name);
			this.nameText = "";
			this.page = this.lastPage();
			this.rebuildWidgets();
		}).tooltip(Tooltip.create(Component.literal("Save the current colours, opacity and style. Same name = overwrite.")))
			.bounds(this.left + fullWidth - saveWidth, this.topY, saveWidth, ROW).build());

		// Built-in presets.
		for (int i = 0; i < Preset.BUILT_IN.size() && i < VISIBLE_ROWS; i++) {
			this.addPresetButton(Preset.BUILT_IN.get(i), this.left, this.listY + i * ROW_STEP, COLUMN);
		}

		// Custom presets, paged.
		List<Preset> custom = SharpConfig.CUSTOM_PRESETS;
		this.page = Math.min(this.page, this.lastPage());
		int start = this.page * CUSTOM_PER_PAGE;
		for (int i = 0; i < CUSTOM_PER_PAGE && start + i < custom.size(); i++) {
			Preset preset = custom.get(start + i);
			int y = this.listY + i * ROW_STEP;
			this.addPresetButton(preset, this.right, y, COLUMN - SMALL - 4);
			boolean confirming = preset == this.pendingDelete;
			this.addRenderableWidget(Button.builder(Component.literal(confirming ? "!" : "×"), button -> {
				if (this.pendingDelete == preset) {
					SharpConfig.deleteCustomPreset(preset);
					this.pendingDelete = null;
				} else {
					this.pendingDelete = preset;
				}
				this.rebuildWidgets();
			}).tooltip(Tooltip.create(Component.literal(confirming ? "Click again to delete \"" + preset.name() + "\"" : "Delete")))
				.bounds(this.right + COLUMN - SMALL, y, SMALL, ROW).build());
		}

		if (custom.size() > CUSTOM_PER_PAGE) {
			int y = this.listY + CUSTOM_PER_PAGE * ROW_STEP;
			Button prev = this.addRenderableWidget(Button.builder(Component.literal("<"), button -> {
				this.page--;
				this.rebuildWidgets();
			}).bounds(this.right, y, SMALL, ROW).build());
			Button next = this.addRenderableWidget(Button.builder(Component.literal(">"), button -> {
				this.page++;
				this.rebuildWidgets();
			}).bounds(this.right + COLUMN - SMALL, y, SMALL, ROW).build());
			prev.active = this.page > 0;
			next.active = this.page < this.lastPage();
		}

		this.addRenderableWidget(Button.builder(Component.literal("Back"), button -> this.onClose())
			.bounds(this.left, this.listY + VISIBLE_ROWS * ROW_STEP + GAP, fullWidth, ROW).build());
	}

	private int lastPage() {
		return Math.max(0, (SharpConfig.CUSTOM_PRESETS.size() - 1) / CUSTOM_PER_PAGE);
	}

	private void addPresetButton(Preset preset, int x, int y, int width) {
		Button button = this.addRenderableWidget(Button.builder(Component.literal(preset.name()), b -> {
			preset.apply();
			this.pendingDelete = null;
		}).bounds(x, y, width, ROW).build());
		this.presetButtons.add(button);
		this.buttonPresets.add(preset);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
		super.extractRenderState(graphics, mouseX, mouseY, a);
		graphics.centeredText(this.font, this.title, this.width / 2, this.topY - 16, WHITE);
		graphics.text(this.font, Component.literal("Built-in"), this.left + 2, this.listY - 12, MUTED);
		graphics.text(this.font, Component.literal("Your presets"), this.right + 2, this.listY - 12, MUTED);

		if (SharpConfig.CUSTOM_PRESETS.isEmpty()) {
			graphics.text(this.font, Component.literal("None saved yet"), this.right + 4, this.listY + 6, MUTED);
		} else if (SharpConfig.CUSTOM_PRESETS.size() > CUSTOM_PER_PAGE) {
			String pageText = (this.page + 1) + " / " + (this.lastPage() + 1);
			graphics.centeredText(this.font, Component.literal(pageText), this.right + COLUMN / 2, this.listY + CUSTOM_PER_PAGE * ROW_STEP + 6, MUTED);
		}

		// A small gradient + accent chip on each preset, and an accent outline on the active one.
		for (int i = 0; i < this.presetButtons.size(); i++) {
			Button button = this.presetButtons.get(i);
			Preset preset = this.buttonPresets.get(i);
			int cx = button.getRight() - 20;
			int cy = button.getY() + 4;
			graphics.fillGradient(cx, cy, cx + 12, cy + 12, 0xFF000000 | preset.bgTop(), 0xFF000000 | preset.bgBottom());
			graphics.fill(cx + 8, cy + 8, cx + 12, cy + 12, 0xFF000000 | preset.accent());
			Theme.edge(graphics, cx, cy, cx + 12, cy + 12, 0x80FFFFFF);
			if (preset.isActive()) {
				Theme.edge(graphics, button.getX(), button.getY(), button.getRight(), button.getBottom(), Theme.ACCENT);
			}
		}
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
}
