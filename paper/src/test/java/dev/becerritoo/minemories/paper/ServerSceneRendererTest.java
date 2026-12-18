package dev.becerritoo.minemories.paper;

import dev.becerritoo.minemories.common.PhotoProfile;
import org.bukkit.World;
import org.junit.jupiter.api.Test;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class ServerSceneRendererTest {
    @Test
    void createsPersistentInstaxSizedMapWithoutLoadedChunks() {
        ServerSceneRenderer.Scene scene = new ServerSceneRenderer.Scene(
                0.5, 64, 0.5,
                new ServerSceneRenderer.Vec(0, 0, -1),
                new ServerSceneRenderer.Vec(1, 0, 0),
                new ServerSceneRenderer.Vec(0, 1, 0),
                -64, 320, 48, World.Environment.NORMAL, 6_000, false,
                Map.of(), List.of());

        ServerSceneRenderer.Rendered rendered = ServerSceneRenderer.render(scene);

        assertEquals(128, rendered.image().getWidth());
        assertEquals(128, rendered.image().getHeight());
        assertEquals(128 * 128, rendered.mapPixels().length);
        byte[] mural = ServerSceneRenderer.mural(rendered.mapPixels(), 4);
        assertEquals(512 * 512, mural.length);
        assertEquals(rendered.mapPixels()[2 * 128 + 8], mural[0]);
        assertEquals(rendered.mapPixels()[113 * 128 + 119], mural[mural.length - 1]);
        assertNotEquals(rendered.image().getRGB(0, 0), rendered.image().getRGB(64, 40));
        var silver = ServerSceneRenderer.render(scene, new PhotoProfile(PhotoProfile.Lens.SILVER, -2, 0, 0, false));
        assertEquals(rendered.image().getRGB(0, 0), silver.image().getRGB(0, 0));
        int center = silver.image().getRGB(64, 40);
        assertNotEquals(rendered.image().getRGB(64, 40), center);
        assertEquals((center & 255) * 0x010101, center & 0xffffff);
    }

    @Test void developmentStartsBlankAndEndsOnTheExactPaletteIndex() {
        byte black = 119;
        assertEquals(Development.color(black, 0), Development.color((byte) 34, 0));
        assertNotEquals(Development.color(black, 0), Development.color(black, 8));
        assertNotEquals(black, Development.color(black, 8));
        assertEquals(black, Development.color(black, 16));
    }

    @Test
    void upscalesWithHardPixelEdges() {
        BufferedImage source = new BufferedImage(2, 2, BufferedImage.TYPE_INT_RGB);
        source.setRGB(0, 0, 0xff112233);

        BufferedImage enlarged = ServerSceneRenderer.upscale(source, 4);

        assertEquals(8, enlarged.getWidth());
        assertEquals(8, enlarged.getHeight());
        assertEquals(source.getRGB(0, 0), enlarged.getRGB(3, 3));
    }
}
