package dev.sharpui.mixin;

import dev.sharpui.FlatSprites;
import dev.sharpui.SharpState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import net.minecraft.resources.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/**
 * The single choke point: every widget sprite and every textured menu background
 * goes through these two methods. While a menu is drawing, swap them for flat boxes.
 */
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin {
	@Inject(
		method = "blitSprite(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIIII)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void sharpui$flatSprite(GuiPipeline pipeline, Identifier location, int x, int y, int width, int height, int color, CallbackInfo ci) {
		if (SharpState.active && FlatSprites.drawSprite((GuiGraphicsExtractor) (Object) this, location, x, y, width, height, color)) {
			ci.cancel();
		}
	}

	@Inject(
		method = "blit(Lnet/minecraft/client/gui/GuiPipeline;Lnet/minecraft/resources/Identifier;IIFFIIIIIII)V",
		at = @At("HEAD"),
		cancellable = true
	)
	private void sharpui$flatTexture(
		GuiPipeline pipeline, Identifier texture, int x, int y, float u, float v, int width, int height,
		int srcWidth, int srcHeight, int textureWidth, int textureHeight, int color, CallbackInfo ci
	) {
		if (SharpState.active && FlatSprites.drawTexture((GuiGraphicsExtractor) (Object) this, texture, x, y, width, height)) {
			ci.cancel();
		}
	}
}
