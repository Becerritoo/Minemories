package dev.becerritoo.minemories.client.mixin;

import dev.becerritoo.minemories.client.CaptureManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 在一帧绘制完成后通知截图管理器，以便取得隐藏 HUD 后的画面。 */
@Mixin(GameRenderer.class)
abstract class GameRendererMixin {
    @Shadow
    @Final
    private Minecraft minecraft;

    @Inject(method = "render", at = @At("RETURN"))
    private void minemories$captureCleanFrame(CallbackInfo callback) {
        CaptureManager.afterFrameRendered(minecraft);
    }
}
