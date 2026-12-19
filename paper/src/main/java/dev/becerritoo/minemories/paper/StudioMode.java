package dev.becerritoo.minemories.paper;

import java.awt.image.BufferedImage;
import java.util.List;

/** 每次快门的采样数、采样间隔与实际交付数。 */
enum StudioMode {
    SINGLE("棚拍单张", 1, 0), BURST("三连拍", 3, 5), LONG("长曝光", 5, 5),
    DOUBLE("双重曝光", 2, 40), HDR("HDR 包围曝光", 3, 2);

    final String label;
    final int frames, ticks;
    StudioMode(String label, int frames, int ticks) {
        this.label = label;
        this.frames = frames;
        this.ticks = ticks;
    }
    int prints() { return this == BURST ? frames : 1; }

    /** 在冲洗、相纸边框与地图量化之前合成。HDR 模拟 -2/0/+2 EV，优先采用曝光适中的通道。 */
    BufferedImage merge(List<BufferedImage> samples) {
        BufferedImage first = samples.getFirst();
        if (samples.size() == 1) return first;
        if (samples.size() != frames || this == BURST) throw new IllegalArgumentException("曝光帧数不符");
        for (int y = 0; y < first.getHeight(); y++) for (int x = 0; x < first.getWidth(); x++) {
            int rgb = 0;
            for (int shift = 0; shift <= 16; shift += 8) {
                double sum = 0, weights = 0;
                for (int i = 0; i < frames; i++) {
                    double value = ((samples.get(i).getRGB(x, y) >> shift) & 255) / 255.0;
                    double light = Math.pow(value, 2.2);
                    double gain = this == HDR ? Math.scalb(1.0, (i - 1) * 2) : 1;
                    double signal = Math.min(1, light * gain);
                    double weight = this == HDR ? 0.001 + signal * (1 - signal) : 1;
                    sum += signal * weight / gain;
                    weights += weight;
                }
                double linear = sum / weights;
                if (this == HDR) linear = 2 * linear / (1 + linear);
                rgb |= (int) Math.round(255 * Math.pow(linear, 1 / 2.2)) << shift;
            }
            first.setRGB(x, y, rgb);
        }
        return first;
    }
}
