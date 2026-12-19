package dev.becerritoo.minemories.client;

import com.mojang.blaze3d.platform.NativeImage;
import dev.becerritoo.minemories.common.PhotoProfile;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.atomic.AtomicBoolean;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Screenshot;
import net.minecraft.network.chat.Component;

/** 协调截图、隐藏和恢复 HUD，并把原图交给预览界面。 */
public final class CaptureManager {
    private static final AtomicBoolean CAPTURING = new AtomicBoolean();
    private static volatile boolean waitingForCleanFrame;
    private static volatile boolean previousHudHidden;
    private static volatile String captureToken = "";

    private CaptureManager() {
    }

    public static boolean start(Minecraft client) {
        return start(client, "");
    }

    public static boolean start(Minecraft client, String cameraCaptureToken) {
        if (client.player == null || client.level == null || client.gui.screen() != null) {
            return false;
        }
        if (!CAPTURING.compareAndSet(false, true)) {
            return true;
        }
        captureToken = cameraCaptureToken == null ? "" : cameraCaptureToken;
        if (!captureToken.isEmpty() || CameraAimController.isAimingCamera(client) || MinemoriesClient.config().cleanHud) {
            previousHudHidden = client.gui.hud.isHidden();
            if (!previousHudHidden) {
                client.gui.hud.toggle();
            }
            waitingForCleanFrame = true;
        } else {
            captureFramebuffer(client);
        }
        return true;
    }

    // 面板和定时快门触发时，玩家可能已放下相机。以拍摄令牌确定这一帧的视场。
    public static int renderingLens(Minecraft client) {
        if (waitingForCleanFrame && !captureToken.isEmpty()) return PhotoProfile.fromToken(captureToken).optics().mm();
        return CameraAimController.isAimingCamera(client) && client.options.getCameraType().isFirstPerson()
                ? CameraAimController.focalLength() : 35;
    }

    public static void afterFrameRendered(Minecraft client) {
        if (!waitingForCleanFrame) {
            return;
        }
        waitingForCleanFrame = false;
        if (client.gui.hud.isHidden() != previousHudHidden) {
            client.gui.hud.toggle();
        }
        captureFramebuffer(client);
    }

    private static void captureFramebuffer(Minecraft client) {
        try {
            var plane = captureToken.isEmpty() ? null : FocusPlane.capture(client, PhotoProfile.fromToken(captureToken));
            Screenshot.takeScreenshot(client.gameRenderer.mainRenderTarget(), image -> onImage(client, image, plane));
        } catch (RuntimeException exception) {
            CAPTURING.set(false);
            captureToken = "";
            notifyFailure(client, exception);
        }
    }

    /** 通过临时文件取得 PNG 字节；成功打开预览后由界面负责释放原图。 */
    private static void onImage(Minecraft client, NativeImage image, FocusPlane plane) {
        Path temporary = null;
        try {
            temporary = Files.createTempFile("minemories-preview-", ".png");
            image.writeToFile(temporary);
            byte[] bytes = Files.readAllBytes(temporary);
            String token = captureToken;
            captureToken = "";
            PhotoData photo = new PhotoData(bytes, image.getWidth(), image.getHeight(),
                    System.currentTimeMillis(), token, plane);
            client.execute(() -> {
                CAPTURING.set(false);
                if (client.player == null || client.level == null) {
                    image.close();
                    return;
                }
                PhotoProfile profile = PhotoProfile.fromToken(token);
                if (profile.equals(PhotoProfile.CLEAR)) {
                    client.gui.setScreen(new PreviewScreen(photo, image));
                } else {
                    image.close();
                    client.gui.setScreen(new DarkroomScreen(photo, profile, null, ""));
                }
            });
        } catch (IOException exception) {
            image.close();
            CAPTURING.set(false);
            captureToken = "";
            notifyFailure(client, exception);
        } finally {
            if (temporary != null) {
                try {
                    Files.deleteIfExists(temporary);
                } catch (IOException ignored) {
                }
            }
        }
    }

    private static void notifyFailure(Minecraft client, Exception failure) {
        System.getLogger("Minemories").log(System.Logger.Level.WARNING, "截图失败", failure);
        client.execute(() -> {
            if (client.player != null) {
                client.player.sendSystemMessage(Component.literal("§c无法拍摄，请稍后重试。"));
            }
        });
    }
}
