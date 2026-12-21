package dev.sharpui;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.fabricmc.loader.api.FabricLoader;

/**
 * config/sharpui.json, for example:
 * { "style": "glass", "backgroundTop": "#0B1226", "backgroundBottom": "#2B1B4A",
 *   "accent": "#FFFFFF", "surface": "#FFFFFF", "panel": "#000000", "opacity": 1.0 }
 */
public final class SharpConfig {
	private SharpConfig() {}

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
	private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("sharpui.json");
	private static boolean loaded;

	/** The user's own saved presets, in the order they were made. */
	public static final List<Preset> CUSTOM_PRESETS = new ArrayList<>();

	/** Loads the config once, the first time SharpUI draws anything. */
	public static void ensureLoaded() {
		if (loaded) return;
		loaded = true;
		if (Files.exists(FILE)) {
			try (Reader reader = Files.newBufferedReader(FILE)) {
				JsonObject json = GSON.fromJson(reader, JsonObject.class);
				if (json != null) {
					if (json.has("style")) {
						Theme.style = "glass".equalsIgnoreCase(json.get("style").getAsString()) ? Theme.Style.GLASS : Theme.Style.FLAT;
					}
					Theme.bgTop = color(json, "backgroundTop", Theme.bgTop);
					Theme.bgBottom = color(json, "backgroundBottom", Theme.bgBottom);
					Theme.accent = color(json, "accent", Theme.accent);
					Theme.surface = color(json, "surface", Theme.surface);
					Theme.panel = color(json, "panel", Theme.panel);
					Theme.opacity = opacity(json, Theme.opacity);
					if (json.has("presets") && json.get("presets").isJsonArray()) {
						for (JsonElement element : json.getAsJsonArray("presets")) {
							Preset preset = readPreset(element.getAsJsonObject());
							if (preset != null) CUSTOM_PRESETS.add(preset);
						}
					}
				}
			} catch (Exception e) {
				SharpUI.LOGGER.warn("Could not read {}, using defaults", FILE, e);
			}
		}
		Theme.apply();
	}

	public static void save() {
		JsonObject json = new JsonObject();
		json.addProperty("style", Theme.glass() ? "glass" : "flat");
		json.addProperty("backgroundTop", hex(Theme.bgTop));
		json.addProperty("backgroundBottom", hex(Theme.bgBottom));
		json.addProperty("accent", hex(Theme.accent));
		json.addProperty("surface", hex(Theme.surface));
		json.addProperty("panel", hex(Theme.panel));
		json.addProperty("opacity", Math.round(Theme.opacity * 100) / 100.0);
		JsonArray presets = new JsonArray();
		for (Preset preset : CUSTOM_PRESETS) presets.add(writePreset(preset));
		json.add("presets", presets);
		try {
			Files.createDirectories(FILE.getParent());
			try (Writer writer = Files.newBufferedWriter(FILE)) {
				GSON.toJson(json, writer);
			}
		} catch (IOException e) {
			SharpUI.LOGGER.warn("Could not save {}", FILE, e);
		}
	}

	public static String hex(int rgb) {
		return String.format(Locale.ROOT, "#%06X", rgb & 0xFFFFFF);
	}

	/** Parses "#RRGGBB" or "RRGGBB"; returns -1 if invalid. */
	public static int parseHex(String text) {
		String s = text.trim();
		if (s.startsWith("#")) s = s.substring(1);
		if (s.length() != 6) return -1;
		try {
			return Integer.parseInt(s, 16);
		} catch (NumberFormatException e) {
			return -1;
		}
	}

	/** Saves the current look as a custom preset, replacing one with the same name. */
	public static void saveCustomPreset(String name) {
		Preset preset = Preset.capture(name);
		for (int i = 0; i < CUSTOM_PRESETS.size(); i++) {
			if (CUSTOM_PRESETS.get(i).name().equalsIgnoreCase(name)) {
				CUSTOM_PRESETS.set(i, preset);
				save();
				return;
			}
		}
		CUSTOM_PRESETS.add(preset);
		save();
	}

	public static void deleteCustomPreset(Preset preset) {
		CUSTOM_PRESETS.remove(preset);
		save();
	}

	private static JsonObject writePreset(Preset preset) {
		JsonObject json = new JsonObject();
		json.addProperty("name", preset.name());
		if (preset.style() != null) json.addProperty("style", preset.style() == Theme.Style.GLASS ? "glass" : "flat");
		json.addProperty("backgroundTop", hex(preset.bgTop()));
		json.addProperty("backgroundBottom", hex(preset.bgBottom()));
		json.addProperty("accent", hex(preset.accent()));
		json.addProperty("surface", hex(preset.surface()));
		json.addProperty("panel", hex(preset.panel()));
		json.addProperty("opacity", Math.round(preset.opacity() * 100) / 100.0);
		return json;
	}

	private static Preset readPreset(JsonObject json) {
		if (!json.has("name")) return null;
		Theme.Style style = null;
		if (json.has("style")) style = "glass".equalsIgnoreCase(json.get("style").getAsString()) ? Theme.Style.GLASS : Theme.Style.FLAT;
		return new Preset(
			json.get("name").getAsString(), style,
			color(json, "backgroundTop", Theme.DEFAULT_BG_TOP),
			color(json, "backgroundBottom", Theme.DEFAULT_BG_BOTTOM),
			color(json, "accent", Theme.DEFAULT_ACCENT),
			color(json, "surface", Theme.DEFAULT_SURFACE),
			color(json, "panel", Theme.DEFAULT_PANEL),
			opacity(json, 1.0F)
		);
	}

	private static float opacity(JsonObject json, float fallback) {
		if (!json.has("opacity")) return fallback;
		return Math.clamp(json.get("opacity").getAsFloat(), Theme.MIN_OPACITY, Theme.MAX_OPACITY);
	}

	private static int color(JsonObject json, String key, int fallback) {
		if (!json.has(key)) return fallback;
		int parsed = parseHex(json.get(key).getAsString());
		return parsed < 0 ? fallback : parsed;
	}
}
