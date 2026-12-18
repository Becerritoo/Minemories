package dev.becerritoo.minemories.client.mixin;

import dev.becerritoo.minemories.client.CameraAimController;
import dev.becerritoo.minemories.common.MapPaletteCodec;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.Hud;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** 只在实体相机瞄准时，用 Instax 实际裁切比例的三分线代替望远镜遮罩。 */
@Mixin(Hud.class)
abstract class InGameHudMixin {
    @Inject(method = "extractSpyglassOverlay", at = @At("HEAD"), cancellable = true)
    private void minemories$hideCameraSpyglassOverlay(GuiGraphicsExtractor context, float scale,
                                                       CallbackInfo callback) {
        if (CameraAimController.isAimingCamera(Minecraft.getInstance())) {
            callback.cancel();
            if (Minecraft.getInstance().gui.hud.isHidden()) return;
            int w = context.guiWidth(), h = context.guiHeight();
            int mm = CameraAimController.focalLength();
            int cw = Math.max(1, (int) Math.round(w * 35.0 / mm));
            int ch = Math.max(1, (int) Math.round(h * 35.0 / mm));
            if (mm != 35) {
                int left = (w - cw) / 2, top = (h - ch) / 2;
                context.fill(0, 0, left, h, 0x99050910);
                context.fill(left + cw, 0, w, h, 0x99050910);
                context.fill(left, 0, left + cw, top, 0x99050910);
                context.fill(left, top + ch, left + cw, h, 0x99050910);
                context.text(Minecraft.getInstance().font, net.minecraft.network.chat.Component.literal(mm + " mm"),
                        left, Math.max(2, top - 12), 0xfff6bd65);
            }
            double ratio = MapPaletteCodec.PHOTO_WIDTH / (double) MapPaletteCodec.PHOTO_HEIGHT;
            int fw = Math.min(cw, (int) Math.round(ch * ratio));
            int fh = Math.min(ch, (int) Math.round(cw / ratio));
            int x = (w - fw) / 2, y = (h - fh) / 2;
            context.fill(0, 0, x, h, 0x50050910);
            context.fill(x + fw, 0, w, h, 0x50050910);
            context.fill(x, 0, x + fw, y, 0x50050910);
            context.fill(x, y + fh, x + fw, h, 0x50050910);
            for (int i = 1; i <= 2; i++) {
                int gx = x + fw * i / 3, gy = y + fh * i / 3;
                context.fill(gx, y, gx + 1, y + fh, 0x56ffffff);
                context.fill(x, gy, x + fw, gy + 1, 0x56ffffff);
            }
            for (int sx = 0; sx < 2; sx++) {
                for (int sy = 0; sy < 2; sy++) {
                    int cx = x + sx * (fw - 1), cy = y + sy * (fh - 1);
                    context.fill(cx - sx * 13, cy, cx + 14 - sx * 13, cy + 1, 0xfff6bd65);
                    context.fill(cx, cy - sy * 13, cx + 1, cy + 14 - sy * 13, 0xfff6bd65);
                }
            }
        }
    }
}
