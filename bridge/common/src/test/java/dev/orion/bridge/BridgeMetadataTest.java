package dev.orion.bridge;

import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class BridgeMetadataTest {
    @Test
    void copiesCapabilitiesDefensively() {
        var source = new ArrayList<>(List.of("health.v1"));
        var metadata = new BridgeMetadata("0.1.0", "1.21.11", "fabric", "test", source);
        source.add("unexpected.v1");
        assertEquals(List.of("health.v1"), metadata.capabilities());
        assertThrows(UnsupportedOperationException.class,
                () -> metadata.capabilities().add("another.v1"));
    }

    @Test
    void rejectsNullRequiredFields() {
        assertThrows(NullPointerException.class,
                () -> new BridgeMetadata(null, "1.21.11", "fabric", "test", List.of()));
        assertThrows(NullPointerException.class,
                () -> new BridgeMetadata("0.1.0", null, "fabric", "test", List.of()));
        assertThrows(NullPointerException.class,
                () -> new BridgeMetadata("0.1.0", "1.21.11", "fabric", "test", null));
    }
}
