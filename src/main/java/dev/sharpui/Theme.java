package dev.sharpui;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;

/**
 * Every colour and shape rule SharpUI uses lives here.
 * Colours are ARGB (0xAARRGGBB). Two styles: FLAT (solid boxes, accent bar)
 * and GLASS (see-through boxes with a light edge and a top highlight).
 *
 * The user picks a few RGB colours (in game, saved to config/sharpui.json);
 * apply() turns them into every colour below.
 */
public final class Theme {
	private Theme() {}

	public enum Style { FLAT, GLASS }

	// ---- User settings (RGB only, no alpha) ----
	public static final int DEFAULT_BG_TOP = 0x0B1226;
	public static final int DEFAULT_BG_BOTTOM = 0x2B1B4A;
	public static final int DEFAULT_ACCENT = 0xFFFFFF;
	public static final int DEFAULT_SURFACE = 0xFFFFFF;
	public static final int DEFAULT_PANEL = 0x000000;
	public static final float MIN_OPACITY = 0.2F;
	public static final float MAX_OPACITY = 2.0F;

	public static Style style = Style.FLAT;
	public static int bgTop = DEFAULT_BG_TOP;
	public static int bgBottom = DEFAULT_BG_BOTTOM;
	public static int accent = DEFAULT_ACCENT;
	public static int surface = DEFAULT_SURFACE;  // colour of buttons/rows
	public static int panel = DEFAULT_PANEL;      // colour of panels, popups, tooltips
	public static float opacity = 1.0F;           // scales how solid buttons and panels are

	// ---- Derived colours (ARGB), set by apply() ----
	public static final int ACCENT_WIDTH = 2;
	public static int BG_TOP, BG_BOTTOM;
	public static int ACCENT, FIELD_EDGE_FOCUS, SLIDER_HANDLE, SLIDER_HANDLE_HOVER;
	public static int SCROLL_TRACK, SCROLL_THUMB, SEPARATOR;
	public static int WORLD_DIM;    // behind menus opened in a world (not the escape menu)
	public static int PANEL;        // escape menu panel
	public static int POPUP;        // popups and menu tooltips
	public static int ROW, ROW_HOVER, ROW_DISABLED;
	public static int FIELD, FIELD_EDGE;
	public static int LIST;
	public static int EDGE, EDGE_HOVER; // glass outline
	public static int HIGHLIGHT;        // glass top highlight

	static {
		apply();
	}

	public static void resetColors() {
		bgTop = DEFAULT_BG_TOP;
		bgBottom = DEFAULT_BG_BOTTOM;
		accent = DEFAULT_ACCENT;
		surface = DEFAULT_SURFACE;
		panel = DEFAULT_PANEL;
		opacity = 1.0F;
	}

	/** An RGB colour with the given alpha (0-255). */
	private static int argb(int alpha, int rgb) {
		return (Mth.clamp(alpha, 0, 255) << 24) | (rgb & 0xFFFFFF);
	}

	/** Like argb() but the alpha is scaled by the user's opacity setting. */
	private static int scaled(int alpha, int rgb) {
		return argb(Math.round(alpha * opacity), rgb);
	}

	public static void apply() {
		BG_TOP = argb(255, bgTop);
		BG_BOTTOM = argb(255, bgBottom);
		ACCENT = argb(255, accent);
		FIELD_EDGE_FOCUS = ACCENT;
		SLIDER_HANDLE = argb(0xB3, accent);
		SLIDER_HANDLE_HOVER = ACCENT;
		SCROLL_TRACK = argb(0x1A, surface);
		SCROLL_THUMB = argb(0x80, surface);
		SEPARATOR = argb(0x1A, surface);
		FIELD_EDGE = argb(0x40, surface);

		if (style == Style.GLASS) {
			WORLD_DIM = 0x59000000;
			PANEL = scaled(0x40, panel);
			POPUP = argb(0xC0, panel);
			ROW = scaled(0x1F, surface);
			ROW_HOVER = scaled(0x3D, surface);
			ROW_DISABLED = scaled(0x0F, surface);
			FIELD = 0x33000000;
			LIST = 0x1A000000;
			EDGE = argb(0x2E, surface);
			EDGE_HOVER = argb(0x6B, surface);
			HIGHLIGHT = argb(0x5C, surface);
		} else {
			WORLD_DIM = 0x80000000;
			PANEL = scaled(0x99, panel);
			POPUP = argb(0xE6, panel);
			ROW = scaled(0x1A, surface);
			ROW_HOVER = scaled(0x33, surface);
			ROW_DISABLED = scaled(0x0D, surface);
			FIELD = 0x66000000;
			LIST = 0x33000000;
			EDGE = argb(0x33, surface);
			EDGE_HOVER = EDGE;
			HIGHLIGHT = 0;
		}
	}

	public static boolean glass() {
		return style == Style.GLASS;
	}

	/** Scales a theme colour by the tint/alpha vanilla passed in (used for fades). */
	public static int tint(int color, int tint) {
		return tint == -1 ? color : ARGB.multiply(color, tint);
	}

	/**
	 * A box surface. Flat: a plain fill. Glass: fill + 1px light edge + brighter top highlight.
	 */
	public static void surface(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int fill, boolean hover, int tint) {
		if (x1 <= x0 || y1 <= y0) return;
		g.fill(x0, y0, x1, y1, tint(fill, tint));
		if (style == Style.GLASS) {
			edge(g, x0, y0, x1, y1, tint(hover ? EDGE_HOVER : EDGE, tint));
			g.fill(x0 + 1, y0, x1 - 1, y0 + 1, tint(HIGHLIGHT, tint));
		}
	}

	/** A 1px outline around (x0,y0)-(x1,y1), exclusive. */
	public static void edge(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
		if (ARGB.alpha(color) == 0 || x1 - x0 < 2 || y1 - y0 < 2) return;
		g.fill(x0, y0, x1, y0 + 1, color);
		g.fill(x0, y1 - 1, x1, y1, color);
		g.fill(x0, y0 + 1, x0 + 1, y1 - 1, color);
		g.fill(x1 - 1, y0 + 1, x1, y1 - 1, color);
	}
}
