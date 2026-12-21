package dev.sharpui;

import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.Screen;

/**
 * The one rule: SharpUI only styles menus. It is switched on while a menu screen
 * draws itself, and stays off for the HUD, chat, inventories, containers,
 * signs, books and anything else Mojang marks as in-game UI.
 */
public final class SharpState {
	private SharpState() {}

	/** True only while a SharpUI-styled screen is being drawn this frame. */
	public static boolean active;

	public static boolean shouldStyle(Screen screen) {
		return !screen.isInGameUi() && !(screen instanceof ChatScreen);
	}
}
