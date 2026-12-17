package dev.becerritoo.minemories.paper;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class DeliveryResultTest {
    @Test void onlyReportsRealDeliveries() {
        var ok = new DiscordDelivery.Result(true, "");
        assertFalse(DeliveryResult.of(false, false, false, ok).message().contains("impresa"));
        var failedPrint = DeliveryResult.of(true, false, true, ok);
        assertFalse(failedPrint.success());
        assertTrue(failedPrint.message().contains("publicado"));
        assertFalse(failedPrint.message().contains("impresa"));
        var failedPublish = DeliveryResult.of(true, true, true, new DiscordDelivery.Result(false, "offline"));
        assertFalse(failedPublish.success());
        assertTrue(failedPublish.message().contains("impresa"));
        assertTrue(DeliveryResult.of(true, true, false, ok).success());
    }
}
