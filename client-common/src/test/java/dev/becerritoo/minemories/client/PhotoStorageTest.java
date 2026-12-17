package dev.becerritoo.minemories.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.concurrent.Executors;
import static org.junit.jupiter.api.Assertions.*;

class PhotoStorageTest {
    @Test void simultaneousPhotosAreNeverOverwritten(@TempDir Path directory) throws Exception {
        try (var pool = Executors.newFixedThreadPool(2)) {
            var a = pool.submit(() -> PhotoStorage.writeUnique(directory, "same", new byte[]{1}));
            var b = pool.submit(() -> PhotoStorage.writeUnique(directory, "same", new byte[]{2}));
            assertNotEquals(a.get(), b.get());
            assertArrayEquals(new byte[]{1}, Files.readAllBytes(a.get()));
            assertArrayEquals(new byte[]{2}, Files.readAllBytes(b.get()));
            assertTrue(Files.exists(directory.resolve("same_2.png")));
        }
    }
}
