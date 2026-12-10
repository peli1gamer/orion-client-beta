package dev.orion.bridge;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class BridgeControlClientTest {
    private static final String VALID_TOKEN = "0123456789abcdef0123456789abcdef";

    @Test
    void rejectsInvalidPorts() {
        assertThrows(IllegalArgumentException.class, () -> new BridgeControlClient(0, VALID_TOKEN));
        assertThrows(IllegalArgumentException.class, () -> new BridgeControlClient(65536, VALID_TOKEN));
    }

    @Test
    void rejectsShortSessionTokens() {
        assertThrows(IllegalArgumentException.class, () -> new BridgeControlClient(50051, "too-short"));
    }

    @Test
    void rejectsNullSessionToken() {
        assertThrows(NullPointerException.class, () -> new BridgeControlClient(50051, null));
    }
}
