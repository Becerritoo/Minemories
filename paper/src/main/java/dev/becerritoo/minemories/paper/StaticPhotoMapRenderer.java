package dev.becerritoo.minemories.paper;

import org.bukkit.entity.Player;
import org.bukkit.map.MapCanvas;
import org.bukkit.map.MapRenderer;
import org.bukkit.map.MapView;
import org.jetbrains.annotations.NotNull;

/** 将一张地图的固定色板索引绘制到所有玩家共用的画布上。 */
final class StaticPhotoMapRenderer extends MapRenderer {
    private final byte[] pixels;
    private final long started;
    private int lastStage = -1;

    StaticPhotoMapRenderer(byte[] pixels, boolean fresh) {
        super(false);
        if (pixels.length != 128 * 128) {
            throw new IllegalArgumentException("El mapa debe contener 16384 píxeles");
        }
        this.pixels = pixels.clone();
        this.started = fresh ? System.nanoTime() : 0;
    }

    @Override
    public void render(@NotNull MapView map, @NotNull MapCanvas canvas, @NotNull Player player) {
        int stage = started == 0 ? 16 : (int) Math.min(16, (System.nanoTime() - started) / 500_000_000L);
        if (stage == lastStage) return;
        for (int i = 0; i < pixels.length; i++) {
            byte color = Development.color(pixels[i], stage);
            if (lastStage < 0 || color != Development.color(pixels[i], lastStage)) {
                canvas.setPixel(i % 128, i / 128, color);
            }
        }
        lastStage = stage;
    }
}
