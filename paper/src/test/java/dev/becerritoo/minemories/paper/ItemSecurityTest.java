package dev.becerritoo.minemories.paper;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.logging.Logger;
import static org.junit.jupiter.api.Assertions.*;

class ItemSecurityTest {
    @Test void neverReplacesExistingKeys(@TempDir Path dir) throws Exception {
        Logger log = Logger.getAnonymousLogger();
        var keys = ItemSecurity.load(dir.toFile(), log);
        Path file = dir.resolve("security.yml");
        Files.createFile(dir.resolve("cameras.db"));
        assertTrue(ItemSecurity.load(dir.toFile(), log).verify(keys.currentKeyId(), "sample", keys.sign("sample")));
        Files.writeString(file, "current-key: missing");
        assertThrows(IllegalStateException.class, () -> ItemSecurity.load(dir.toFile(), log));
        assertEquals("current-key: missing", Files.readString(file));
        Files.delete(file);
        assertThrows(IllegalStateException.class, () -> ItemSecurity.load(dir.toFile(), log));
        assertFalse(Files.exists(file));
    }
}
