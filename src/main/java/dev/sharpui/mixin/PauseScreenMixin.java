package dev.sharpui.mixin;

import dev.sharpui.Theme;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.StringWidget;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * Escape menu: a centred panel with full-width rows. No blur and no darkening;
 * the world stays fully visible around the panel.
 *
 * Vanilla still creates every button (and so do other mods); SharpUI only moves
 * and resizes them, so mod-added buttons end up inside the panel too.
 */
@Mixin(PauseScreen.class)
public abstract class PauseScreenMixin extends Screen {
	@Unique private static final int PANEL_WIDTH = 200;
	@Unique private static final int PADDING = 8;
	@Unique private static final int ROW_HEIGHT = 20;
	@Unique private static final int ROW_GAP = 2;
	@Unique private static final int SECTION_GAP = 6;
	@Unique private static final int ICON_GAP = 4;
	@Unique private static final int ICON_MAX_WIDTH = 24;

	@Shadow @Final private boolean showPauseMenu;
	@Shadow private @Nullable Button disconnectButton;

	@Unique private int sharpui$x0, sharpui$y0, sharpui$x1, sharpui$y1;
	@Unique private int sharpui$laidOutCount = -1;
	@Unique private int sharpui$laidOutWidth = -1;
	@Unique private int sharpui$laidOutHeight = -1;

	protected PauseScreenMixin(Component title) {
		super(title);
	}

	@Inject(method = "init", at = @At("TAIL"))
	private void sharpui$afterInit(CallbackInfo ci) {
		this.sharpui$laidOutCount = -1;
	}

	@Inject(method = "extractBackground", at = @At("HEAD"), cancellable = true)
	private void sharpui$background(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		ci.cancel();
		if (!this.showPauseMenu) return;

		// Re-layout whenever widgets are added/removed (including by other mods) or the window resizes.
		int count = this.children().size();
		if (count != this.sharpui$laidOutCount || this.width != this.sharpui$laidOutWidth || this.height != this.sharpui$laidOutHeight) {
			this.sharpui$layout();
			this.sharpui$laidOutCount = count;
			this.sharpui$laidOutWidth = this.width;
			this.sharpui$laidOutHeight = this.height;
		}

		Theme.surface(graphics, this.sharpui$x0, this.sharpui$y0, this.sharpui$x1, this.sharpui$y1, Theme.PANEL, false, -1);
		this.minecraft.gui.hud.extractDeferredSubtitles();
	}

	@Unique
	private void sharpui$layout() {
		StringWidget title = null;
		List<AbstractWidget> rows = new ArrayList<>();
		List<AbstractWidget> icons = new ArrayList<>();

		for (GuiEventListener child : this.children()) {
			if (child instanceof StringWidget s) {
				title = s;
			} else if (child instanceof AbstractWidget w && w != this.disconnectButton && w.visible) {
				(w.getWidth() <= ICON_MAX_WIDTH ? icons : rows).add(w);
			}
		}

		int rowWidth = PANEL_WIDTH - PADDING * 2;
		int contentHeight = 0;
		if (title != null) contentHeight += title.getHeight() + SECTION_GAP;
		if (!rows.isEmpty()) contentHeight += rows.size() * ROW_HEIGHT + (rows.size() - 1) * ROW_GAP;
		if (!icons.isEmpty()) contentHeight += SECTION_GAP + ROW_HEIGHT;
		if (this.disconnectButton != null) contentHeight += SECTION_GAP + ROW_HEIGHT;

		int panelHeight = contentHeight + PADDING * 2;
		this.sharpui$x0 = (this.width - PANEL_WIDTH) / 2;
		this.sharpui$y0 = Math.max(4, (this.height - panelHeight) / 2);
		this.sharpui$x1 = this.sharpui$x0 + PANEL_WIDTH;
		this.sharpui$y1 = this.sharpui$y0 + panelHeight;

		int left = this.sharpui$x0 + PADDING;
		int y = this.sharpui$y0 + PADDING;

		if (title != null) {
			title.setX(this.sharpui$x0 + (PANEL_WIDTH - title.getWidth()) / 2);
			title.setY(y);
			y += title.getHeight() + SECTION_GAP;
		}

		for (int i = 0; i < rows.size(); i++) {
			AbstractWidget row = rows.get(i);
			row.setRectangle(rowWidth, ROW_HEIGHT, left, y);
			y += ROW_HEIGHT + (i < rows.size() - 1 ? ROW_GAP : 0);
		}

		if (!icons.isEmpty()) {
			y += SECTION_GAP;
			int iconsWidth = -ICON_GAP;
			for (AbstractWidget icon : icons) iconsWidth += icon.getWidth() + ICON_GAP;
			int x = this.sharpui$x0 + (PANEL_WIDTH - iconsWidth) / 2;
			for (AbstractWidget icon : icons) {
				icon.setX(x);
				icon.setY(y);
				x += icon.getWidth() + ICON_GAP;
			}
			y += ROW_HEIGHT;
		}

		if (this.disconnectButton != null) {
			y += SECTION_GAP;
			this.disconnectButton.setRectangle(rowWidth, ROW_HEIGHT, left, y);
		}
	}
}
