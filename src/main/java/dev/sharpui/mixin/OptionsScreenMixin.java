package dev.sharpui.mixin;

import dev.sharpui.SharpSettingsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.layouts.LayoutElement;
import net.minecraft.client.gui.layouts.LayoutSettings;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.options.OptionsScreen;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

/** Adds a full-width "SharpUI Settings..." row under the Options grid. */
@Mixin(OptionsScreen.class)
public abstract class OptionsScreenMixin {
	@Unique private static final int GRID_ROW_WIDTH = 308;

	@ModifyArg(
		method = "init",
		at = @At(
			value = "INVOKE",
			target = "Lnet/minecraft/client/gui/layouts/HeaderAndFooterLayout;addToContents(Lnet/minecraft/client/gui/layouts/LayoutElement;)Lnet/minecraft/client/gui/layouts/LayoutElement;"
		)
	)
	private LayoutElement sharpui$addSettingsRow(LayoutElement grid) {
		Screen self = (Screen) (Object) this;
		LinearLayout column = LinearLayout.vertical();
		column.addChild(grid, LayoutSettings::alignHorizontallyCenter);
		column.addChild(
			Button.builder(Component.literal("SharpUI Settings..."),
				button -> Minecraft.getInstance().gui.setScreen(new SharpSettingsScreen(self))
			).width(GRID_ROW_WIDTH).build(),
			LayoutSettings::alignHorizontallyCenter
		);
		return column;
	}
}
