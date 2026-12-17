package dev.becerritoo.minemories.client;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import java.nio.file.Files;
import java.nio.file.Path;
import static org.junit.jupiter.api.Assertions.*;

class ClientConfigTest {
    @Test void preservesUnreadableConfigEvenAfterSave(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("minemories.json");
        for (String text : new String[]{"{", "null", "{\"configVersion\":5}"}) {
            Files.writeString(file, text);
            ClientConfig.load(file).save();
            assertEquals(text, Files.readString(file));
        }
    }

    @Test void createsAndMigrates(@TempDir Path dir) throws Exception {
        Path file = dir.resolve("minemories.json");
        ClientConfig.load(file);
        assertTrue(Files.isRegularFile(file));
        Files.writeString(file, "{\"configVersion\":3,\"cleanHud\":false}");
        assertFalse(ClientConfig.load(file).cleanHud);
        assertTrue(Files.readString(file).contains("\"configVersion\": 4"));
    }
}
