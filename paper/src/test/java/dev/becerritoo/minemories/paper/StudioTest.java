package dev.becerritoo.minemories.paper;

import java.awt.image.BufferedImage;
import java.util.List;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class StudioTest {
    @Test void consentIsOptInRevocableBoundToHostAndSpentOnExposure() {
        var book = new GroupInvitations();
        UUID host = UUID.randomUUID(), guest = UUID.randomUUID(), other = UUID.randomUUID();
        assertTrue(book.invite(host, guest, 0));
        assertTrue(book.consume(host, 1).isEmpty());
        book.invite(host, guest, 2);
        var first = book.current(guest, 2);
        assertFalse(book.invite(other, guest, 3));
        assertTrue(book.accept(guest, first, 4));
        assertTrue(book.decline(guest, book.current(guest, 5)));
        assertTrue(book.consume(host, 6).isEmpty());
        book.invite(host, guest, 10);
        assertFalse(book.accept(guest, first, 11));
        assertTrue(book.accept(guest, book.current(guest, 12), 12));
        assertTrue(book.consume(other, 13).isEmpty());
        assertEquals(Set.of(guest), book.consume(host, 14));
        assertTrue(book.consume(host, 15).isEmpty());
        book.invite(host, guest, 30);
        book.accept(guest, book.current(guest, 31), 31);
        assertTrue(book.consume(host, 60_030).isEmpty());
        book.invite(host, guest, 60_040);
        book.accept(guest, book.current(guest, 60_041), 60_041);
        book.quit(host);
        assertNull(book.current(guest, 60_042));
    }

    @Test void flashAndSpotLightAttenuateAndClamp() {
        var origin = new ServerSceneRenderer.Vec(0, 0, 0);
        var axis = new ServerSceneRenderer.Vec(0, 0, 1);
        var spot = new ServerSceneRenderer.Light(origin, axis, 0.91, 2);
        assertEquals(0.0, spot.contribution(axis.multiply(-1)));
        assertTrue(spot.contribution(axis) > spot.contribution(axis.multiply(4)));
        assertEquals(0x808080, ServerSceneRenderer.illuminate(0x808080, 0));
        assertEquals(0xffffff, ServerSceneRenderer.illuminate(0x808080, 2));
    }

    private static BufferedImage gray(int gray) {
        var image = new BufferedImage(1, 1, BufferedImage.TYPE_INT_RGB);
        image.setRGB(0, 0, gray * 0x010101);
        return image;
    }

    @Test void burstUsesThreePrintsWhileCompositesBlendIntoOne() {
        assertEquals(3, StudioMode.BURST.prints());
        assertEquals(1, StudioMode.DOUBLE.prints());
        var blend = StudioMode.DOUBLE.merge(List.of(gray(0), gray(255)));
        assertEquals(186, blend.getRGB(0, 0) & 255);
        var hdr = StudioMode.HDR.merge(List.of(gray(64), gray(64), gray(64)));
        assertTrue((hdr.getRGB(0, 0) & 255) > 64);
        var trail = StudioMode.LONG.merge(List.of(gray(255), gray(0), gray(0), gray(0), gray(0)));
        assertEquals(123, trail.getRGB(0, 0) & 255);
    }

    @Test void seriesChargesGlobalWindowOncePerFrameWithoutPartialAdmission() {
        var limit = new UploadRateLimiter();
        UUID user = UUID.randomUUID();
        assertFalse(limit.acquire(user, true, 0, 4, 5).allowed());
        assertTrue(limit.acquire(user, true, 0, 4, 3).allowed());
        assertTrue(limit.acquire(user, true, 0, 4).allowed());
        assertFalse(limit.acquire(user, true, 0, 4).allowed());
    }
}
