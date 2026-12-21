package dev.sharpui.mixin;

import dev.sharpui.SharpState;
import dev.sharpui.Theme;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Screen.class)
public abstract class ScreenMixin {
	/** Turn SharpUI on only while a menu screen draws itself. */
	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("HEAD"))
	private void sharpui$begin(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		dev.sharpui.SharpConfig.ensureLoaded();
		SharpState.active = SharpState.shouldStyle((Screen) (Object) this);
	}

	@Inject(method = "extractRenderStateWithTooltipAndSubtitles", at = @At("RETURN"))
	private void sharpui$end(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a, CallbackInfo ci) {
		SharpState.active = false;
	}

	/** No panorama: a soft navy-to-purple gradient instead. */
	@Inject(method = "extractPanorama", at = @At("HEAD"), cancellable = true)
	private void sharpui$noPanorama(GuiGraphicsExtractor graphics, float a, CallbackInfo ci) {
		if (!SharpState.active) return;
		graphics.fillGradient(0, 0, graphics.guiWidth(), graphics.guiHeight(), Theme.BG_TOP, Theme.BG_BOTTOM);
		ci.cancel();
	}

	/** No background blur in any menu. */
	@Inject(method = "extractBlurredBackground", at = @At("HEAD"), cancellable = true)
	private void sharpui$noBlur(GuiGraphicsExtractor graphics, CallbackInfo ci) {
		if (SharpState.active) ci.cancel();
	}
}
