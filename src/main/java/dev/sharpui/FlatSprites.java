package dev.sharpui;

import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.resources.Identifier;

/**
 * Replaces vanilla's textured GUI sprites and background textures with flat,
 * code-drawn boxes. Anything not listed here is drawn by vanilla as normal.
 */
public final class FlatSprites {
	private FlatSprites() {}

	private enum Style {
		BUTTON, BUTTON_HOVER, BUTTON_DISABLED,
		SLIDER_TRACK, SLIDER_TRACK_HOVER, SLIDER_HANDLE, SLIDER_HANDLE_HOVER,
		FIELD, FIELD_FOCUS,
		CHECKBOX, CHECKBOX_HOVER, CHECKBOX_ON, CHECKBOX_ON_HOVER,
		SCROLL_TRACK, SCROLL_THUMB,
		TAB, TAB_HOVER, TAB_SELECTED, TAB_SELECTED_HOVER,
		POPUP, TOOLTIP_BACKGROUND, TOOLTIP_FRAME
	}

	private enum Texture { MENU_BACKGROUND, LIST_BACKGROUND, HEADER_SEPARATOR, FOOTER_SEPARATOR }

	private static final Map<Identifier, Style> SPRITES = new HashMap<>();
	private static final Map<Identifier, Texture> TEXTURES = new HashMap<>();

	private static void sprite(String path, Style style) {
		SPRITES.put(Identifier.withDefaultNamespace(path), style);
	}

	private static void texture(String path, Texture texture) {
		TEXTURES.put(Identifier.withDefaultNamespace(path), texture);
	}

	static {
		sprite("widget/button", Style.BUTTON);
		sprite("widget/button_highlighted", Style.BUTTON_HOVER);
		sprite("widget/button_disabled", Style.BUTTON_DISABLED);
		sprite("widget/realms_button", Style.BUTTON);
		sprite("widget/realms_button_highlighted", Style.BUTTON_HOVER);
		sprite("widget/realms_button_disabled", Style.BUTTON_DISABLED);

		sprite("widget/slider", Style.SLIDER_TRACK);
		sprite("widget/slider_highlighted", Style.SLIDER_TRACK_HOVER);
		sprite("widget/slider_handle", Style.SLIDER_HANDLE);
		sprite("widget/slider_handle_highlighted", Style.SLIDER_HANDLE_HOVER);

		sprite("widget/text_field", Style.FIELD);
		sprite("widget/text_field_highlighted", Style.FIELD_FOCUS);

		sprite("widget/checkbox", Style.CHECKBOX);
		sprite("widget/checkbox_highlighted", Style.CHECKBOX_HOVER);
		sprite("widget/checkbox_selected", Style.CHECKBOX_ON);
		sprite("widget/checkbox_selected_highlighted", Style.CHECKBOX_ON_HOVER);

		sprite("widget/scroller_background", Style.SCROLL_TRACK);
		sprite("widget/scroller", Style.SCROLL_THUMB);

		sprite("widget/tab", Style.TAB);
		sprite("widget/tab_highlighted", Style.TAB_HOVER);
		sprite("widget/tab_selected", Style.TAB_SELECTED);
		sprite("widget/tab_selected_highlighted", Style.TAB_SELECTED_HOVER);

		sprite("popup/background", Style.POPUP);
		sprite("tooltip/background", Style.TOOLTIP_BACKGROUND);
		sprite("tooltip/frame", Style.TOOLTIP_FRAME);

		texture("textures/gui/menu_background.png", Texture.MENU_BACKGROUND);
		texture("textures/gui/inworld_menu_background.png", Texture.MENU_BACKGROUND);
		texture("textures/gui/menu_list_background.png", Texture.LIST_BACKGROUND);
		texture("textures/gui/inworld_menu_list_background.png", Texture.LIST_BACKGROUND);
		texture("textures/gui/header_separator.png", Texture.HEADER_SEPARATOR);
		texture("textures/gui/inworld_header_separator.png", Texture.HEADER_SEPARATOR);
		texture("textures/gui/footer_separator.png", Texture.FOOTER_SEPARATOR);
		texture("textures/gui/inworld_footer_separator.png", Texture.FOOTER_SEPARATOR);
	}

	/** @return true if SharpUI drew this sprite and vanilla should skip it. */
	public static boolean drawSprite(GuiGraphicsExtractor g, Identifier id, int x, int y, int w, int h, int tint) {
		Style style = SPRITES.get(id);
		if (style == null) return false;
		int x1 = x + w;
		int y1 = y + h;
		switch (style) {
			case BUTTON, SLIDER_TRACK -> Theme.surface(g, x, y, x1, y1, Theme.ROW, false, tint);
			case BUTTON_DISABLED -> Theme.surface(g, x, y, x1, y1, Theme.ROW_DISABLED, false, tint);
			case BUTTON_HOVER -> {
				Theme.surface(g, x, y, x1, y1, Theme.ROW_HOVER, true, tint);
				// Flat style marks hover with a left accent bar; glass brightens the edge instead.
				if (!Theme.glass()) g.fill(x, y, x + Theme.ACCENT_WIDTH, y1, Theme.tint(Theme.ACCENT, tint));
			}
			case SLIDER_TRACK_HOVER -> Theme.surface(g, x, y, x1, y1, Theme.ROW_HOVER, true, tint);
			case SLIDER_HANDLE, SLIDER_HANDLE_HOVER -> {
				// A thin vertical bar in the middle of the handle so it never covers the label.
				int cx = x + w / 2;
				int color = style == Style.SLIDER_HANDLE ? Theme.SLIDER_HANDLE : Theme.SLIDER_HANDLE_HOVER;
				g.fill(cx - 1, y + 1, cx + 1, y1 - 1, Theme.tint(color, tint));
			}
			case FIELD, FIELD_FOCUS -> {
				g.fill(x + 1, y + 1, x1 - 1, y1 - 1, Theme.tint(Theme.FIELD, tint));
				Theme.edge(g, x, y, x1, y1, Theme.tint(style == Style.FIELD ? Theme.FIELD_EDGE : Theme.FIELD_EDGE_FOCUS, tint));
			}
			case CHECKBOX, CHECKBOX_HOVER, CHECKBOX_ON, CHECKBOX_ON_HOVER -> {
				boolean hover = style == Style.CHECKBOX_HOVER || style == Style.CHECKBOX_ON_HOVER;
				Theme.surface(g, x, y, x1, y1, hover ? Theme.ROW_HOVER : Theme.ROW, hover, tint);
				if (style == Style.CHECKBOX_ON || style == Style.CHECKBOX_ON_HOVER) {
					int inset = Math.max(3, w / 4);
					g.fill(x + inset, y + inset, x1 - inset, y1 - inset, Theme.tint(Theme.ACCENT, tint));
				}
			}
			case SCROLL_TRACK -> g.fill(x, y, x1, y1, Theme.tint(Theme.SCROLL_TRACK, tint));
			case SCROLL_THUMB -> g.fill(x + 1, y, x1 - 1, y1, Theme.tint(Theme.SCROLL_THUMB, tint));
			case TAB -> { /* unselected tabs are just text */ }
			case TAB_HOVER -> Theme.surface(g, x, y, x1, y1, Theme.ROW, true, tint);
			case TAB_SELECTED, TAB_SELECTED_HOVER -> {
				Theme.surface(g, x, y, x1, y1, style == Style.TAB_SELECTED ? Theme.ROW : Theme.ROW_HOVER, style == Style.TAB_SELECTED_HOVER, tint);
				g.fill(x + 2, y1 - 2, x1 - 2, y1, Theme.tint(Theme.ACCENT, tint));
			}
			case POPUP -> {
				Theme.surface(g, x, y, x1, y1, Theme.POPUP, false, tint);
				if (!Theme.glass()) Theme.edge(g, x, y, x1, y1, Theme.tint(Theme.EDGE, tint));
			}
			case TOOLTIP_BACKGROUND -> Theme.surface(g, x, y, x1, y1, Theme.POPUP, false, tint);
			case TOOLTIP_FRAME -> Theme.edge(g, x, y, x1, y1, Theme.tint(Theme.EDGE, tint));
		}
		return true;
	}

	/** @return true if SharpUI handled this background texture and vanilla should skip it. */
	public static boolean drawTexture(GuiGraphicsExtractor g, Identifier id, int x, int y, int w, int h) {
		Texture texture = TEXTURES.get(id);
		if (texture == null) return false;
		switch (texture) {
			case MENU_BACKGROUND -> {
				// Out of a world the base colour is already there; in a world, dim it flatly.
				if (Minecraft.getInstance().level != null) g.fill(x, y, x + w, y + h, Theme.WORLD_DIM);
			}
			case LIST_BACKGROUND -> g.fill(x, y, x + w, y + h, Theme.LIST);
			case HEADER_SEPARATOR -> g.fill(x, y + h - 1, x + w, y + h, Theme.SEPARATOR);
			case FOOTER_SEPARATOR -> g.fill(x, y, x + w, y + 1, Theme.SEPARATOR);
		}
		return true;
	}
}
