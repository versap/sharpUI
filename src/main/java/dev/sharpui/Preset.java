package dev.sharpui;

import java.util.List;
import org.jspecify.annotations.Nullable;

/**
 * A saved look: the five colours plus opacity. Custom presets also remember the
 * style (Flat/Glass); built-in presets leave the current style alone (style == null).
 */
public record Preset(String name, Theme.@Nullable Style style, int bgTop, int bgBottom, int accent, int surface, int panel, float opacity) {

	public static final List<Preset> BUILT_IN = List.of(
		new Preset("Midnight", null, Theme.DEFAULT_BG_TOP, Theme.DEFAULT_BG_BOTTOM, Theme.DEFAULT_ACCENT, Theme.DEFAULT_SURFACE, Theme.DEFAULT_PANEL, 1.0F),
		new Preset("Graphite", null, 0x1C1C1F, 0x0A0A0B, 0xE0E0E0, 0xFFFFFF, 0x000000, 1.0F),
		new Preset("Ocean", null, 0x0A2540, 0x0E6E8C, 0x7FDBFF, 0xDFF6FF, 0x021018, 1.0F),
		new Preset("Sunset", null, 0x3A1C4A, 0xD9644A, 0xFFB86B, 0xFFE8D6, 0x1A0A14, 1.0F),
		new Preset("Forest", null, 0x0E1F17, 0x2E5A3E, 0x9BE7A0, 0xE6FFE9, 0x06120C, 1.0F),
		new Preset("Rose", null, 0x2A1020, 0x7A2F57, 0xFF9FCB, 0xFFE6F2, 0x14060E, 1.0F)
	);

	/** The current look, captured under a name. */
	public static Preset capture(String name) {
		return new Preset(name, Theme.style, Theme.bgTop, Theme.bgBottom, Theme.accent, Theme.surface, Theme.panel, Theme.opacity);
	}

	/** Makes this preset the current look. */
	public void apply() {
		if (this.style != null) Theme.style = this.style;
		Theme.bgTop = this.bgTop;
		Theme.bgBottom = this.bgBottom;
		Theme.accent = this.accent;
		Theme.surface = this.surface;
		Theme.panel = this.panel;
		Theme.opacity = this.opacity;
		Theme.apply();
	}

	/** True if the current colours and opacity (and style, if this preset has one) match. */
	public boolean isActive() {
		return (this.style == null || this.style == Theme.style)
			&& this.bgTop == Theme.bgTop && this.bgBottom == Theme.bgBottom && this.accent == Theme.accent
			&& this.surface == Theme.surface && this.panel == Theme.panel
			&& Math.abs(this.opacity - Theme.opacity) < 0.005F;
	}
}
