package dev.becerritoo.minemories.client;

import dev.becerritoo.minemories.common.PhotoProfile;
import java.awt.image.BufferedImage;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import javax.imageio.ImageIO;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class PhotoLabTest {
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
