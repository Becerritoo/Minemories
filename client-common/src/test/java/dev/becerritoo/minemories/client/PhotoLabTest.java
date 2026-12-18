package dev.becerritoo.minemories.client;

import dev.becerritoo.minemories.common.PhotoProfile;
import dev.becerritoo.minemories.common.Optics;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhotoLabTest {
    @Test void histogramOnlyCountsTheCurrentLensAndFlagsHighlights() {
        int[] pixels = new int[160 * 96];
        java.util.Arrays.fill(pixels, 0xffffffff);
        var lens = Optics.dial(200, Optics.Mode.AUTO, 2, 2, 0);
        int width = lens.crop(160), height = lens.crop(96);
        for (int y = (96 - height) / 2; y < (96 - height) / 2 + height; y++) {
            int start = y * 160 + (160 - width) / 2;
            java.util.Arrays.fill(pixels, start, start + width, 0xff000000);
        }
        var profile = new PhotoProfile(PhotoProfile.Lens.CLEAR, 0, 0, 0, false, lens);
        var crop = ViewfinderMeter.measure(pixels, profile);
        assertEquals(width * height, crop.bins()[0]);
        assertEquals(0, crop.clipped());
        var full = ViewfinderMeter.measure(pixels, PhotoProfile.CLEAR);
        assertEquals(160 * 96 - width * height, full.bins()[31]);
        assertTrue(full.highlights()[0]);
    }

    @Test void lensCropsTheSameCentralAreaForProofAndExport() throws Exception {
        var image = new BufferedImage(170, 136, BufferedImage.TYPE_INT_RGB);
        image.setRGB(85, 68, 0xff884422);
        var out = new ByteArrayOutputStream();
        ImageIO.write(image, "png", out);
        var profile = new PhotoProfile(PhotoProfile.Lens.CLEAR, 0, 0, 0, false,
                Optics.dial(85, Optics.Mode.AUTO, 2, 2, 0));
        var source = new PhotoData(out.toByteArray(), 170, 136, 1L, profile.captureToken("nonce"));
        assertEquals(70, PhotoLab.proof(source).getWidth());
        var developed = PhotoLab.develop(source, profile);
        assertEquals(70, developed.width());
        assertEquals(56, developed.height());
        var result = ImageIO.read(new ByteArrayInputStream(developed.pngBytes()));
        assertEquals(0xff884422, result.getRGB(35, 28));
    }

    @Test void developFromOriginalWithoutChangingSession() throws Exception {
        var image = new BufferedImage(640, 320, BufferedImage.TYPE_INT_ARGB);
        image.setRGB(1, 1, 0xffccaabb);
        var bytes = new ByteArrayOutputStream();
        ImageIO.write(image, "png", bytes);
        var original = new PhotoData(bytes.toByteArray(), 640, 320, 123L, "session");
        assertEquals(480, PhotoLab.proof(original).getWidth());
        var result = PhotoLab.develop(original, new PhotoProfile(PhotoProfile.Lens.SILVER, 0, 0, 0, false));
        assertEquals("session", result.cameraCaptureToken());
        assertEquals(123L, result.capturedAtEpochMillis());
        BufferedImage developed = ImageIO.read(new ByteArrayInputStream(result.pngBytes()));
        assertEquals(640, developed.getWidth());
        int pixel = developed.getRGB(1, 1);
        assertEquals((pixel >> 16) & 255, pixel & 255);
        assertArrayEquals(bytes.toByteArray(), original.pngBytes());
        assertSame(original, PhotoLab.develop(original, PhotoProfile.CLEAR));
    }
}
