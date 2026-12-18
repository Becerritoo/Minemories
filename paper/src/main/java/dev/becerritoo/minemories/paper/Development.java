package dev.becerritoo.minemories.paper;

import dev.becerritoo.minemories.common.MapPaletteCodec;

/** 先浮现明暗，再恢复色彩。每个阶段只量化一次色表，不对每张地图重复做颜色搜索。 */
final class Development {
    private static final byte[][] STAGES = stages();

    static byte color(byte target, int stage) {
        return stage == 16 ? target : STAGES[stage][target & 255];
    }

    private static byte[][] stages() {
        byte[][] table = new byte[16][];
        for (int step = 0; step < table.length; step++) {
            double t = step / 16.0;
            int[] colors = new int[256];
            for (int i = 0; i < MapPaletteCodec.paletteSize(); i++) {
                int rgb = MapPaletteCodec.rgb((byte) i);
                int gray = ((rgb >> 16 & 255) * 3 + (rgb >> 8 & 255) * 6 + (rgb & 255)) / 10;
                for (int shift = 0; shift <= 16; shift += 8) {
                    int c = (rgb >> shift) & 255;
                    int base = shift == 0 ? 219 : shift == 8 ? 238 : 244;
                    colors[i] |= (int) (base * (1 - t) + t * (gray + t * (c - gray))) << shift;
                }
            }
            table[step] = MapPaletteCodec.quantize(colors, 16, 16, false);
        }
        return table;
    }
}
