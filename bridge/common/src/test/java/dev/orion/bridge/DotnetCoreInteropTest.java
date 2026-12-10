package dev.orion.bridge;

import dev.orion.contracts.v1.HealthResponse;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.condition.EnabledIfSystemProperty;

import static org.junit.jupiter.api.Assertions.*;

class DotnetCoreInteropTest {
    @Test
    @EnabledIfSystemProperty(named = "orion.integration", matches = "true")
    void javaBridgeCompletesHandshakeHeartbeatAndDisconnectWithDotnetCore() {
        var token = System.getProperty("orion.token");
        var port = Integer.getInteger("orion.port", 50051);
        assertNotNull(token, "Set -Dorion.token to the local test-only session token.");

        var metadata = new BridgeMetadata("0.1.0", "1.21.11", "fabric", "integration-test", java.util.List.of());
        try (var client = new BridgeControlClient(port, token)) {
            var handshake = client.handshake("java-dotnet-integration", metadata);
            assertTrue(handshake.getAccepted());
            assertEquals("1.21.11", handshake.getMinecraftVersion());

            var heartbeat = client.heartbeat();
            assertTrue(heartbeat.getAccepted());

            var health = client.getHealth();
            assertEquals(HealthResponse.State.READY, health.getState());
        }
    }
}
