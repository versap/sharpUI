package dev.sharpui.compat;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.sharpui.SharpSettingsScreen;

/**
 * Mod Menu integration: the config button next to SharpUI in the Mods list
 * opens SharpUI's settings. Only loaded by Mod Menu, so SharpUI still works without it.
 */
public class ModMenuCompat implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return SharpSettingsScreen::new;
	}
}
