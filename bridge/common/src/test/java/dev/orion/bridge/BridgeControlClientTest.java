package dev.orion.bridge;

import dev.orion.contracts.v1.BridgeControlGrpc;
import dev.orion.contracts.v1.DisconnectRequest;
import dev.orion.contracts.v1.DisconnectResponse;
import dev.orion.contracts.v1.HandshakeRequest;
import dev.orion.contracts.v1.HandshakeResponse;
import dev.orion.contracts.v1.HeartbeatRequest;
import dev.orion.contracts.v1.HeartbeatResponse;
import dev.orion.contracts.v1.HealthRequest;
import dev.orion.contracts.v1.HealthResponse;
import io.grpc.Server;
import io.grpc.stub.StreamObserver;
import io.grpc.netty.shaded.io.grpc.netty.NettyServerBuilder;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class BridgeControlClientTest {
    private static final String VALID_TOKEN = "0123456789abcdef0123456789abcdef";

    private Server server;
    private BridgeControlClient client;
    private final AtomicInteger disconnectCalls = new AtomicInteger();

    @BeforeEach
    void startServer() throws Exception {
        server = NettyServerBuilder.forPort(0)
                .addService(new BridgeControlGrpc.BridgeControlImplBase() {
                    @Override
                    public void handshake(HandshakeRequest request,
                                          StreamObserver<HandshakeResponse> observer) {
                        observer.onNext(HandshakeResponse.newBuilder()
                                .setAccepted(true)
                                .setBridgeVersion("test")
                                .build());
                        observer.onCompleted();
                    }

                    @Override
                    public void heartbeat(HeartbeatRequest request,
                                          StreamObserver<HeartbeatResponse> observer) {
                        observer.onNext(HeartbeatResponse.newBuilder()
                                .setAccepted(true)
                                .setServerTimeUnixMs(System.currentTimeMillis())
                                .build());
                        observer.onCompleted();
                    }

                    @Override
                    public void disconnect(DisconnectRequest request,
                                           StreamObserver<DisconnectResponse> observer) {
                        disconnectCalls.incrementAndGet();
                        observer.onNext(DisconnectResponse.newBuilder().setRemoved(true).build());
                        observer.onCompleted();
                    }

                    @Override
                    public void getHealth(HealthRequest request,
                                          StreamObserver<HealthResponse> observer) {
                        observer.onNext(HealthResponse.newBuilder()
                                .setState(HealthResponse.State.READY)
                                .build());
                        observer.onCompleted();
                    }
                })
                .build()
                .start();

        client = new BridgeControlClient(server.getPort(), VALID_TOKEN);
    }

    @AfterEach
    void stopServer() throws Exception {
        if (client != null) client.close();
        if (server != null) server.shutdownNow().awaitTermination();
    }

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

    @Test
    void handshakeHeartbeatAndDisconnectUseSameInstance() {
        var metadata = new BridgeMetadata("0.1.0", "1.21.11", "fabric", "test", List.of());
        var handshake = client.handshake("instance-test", metadata);
        assertTrue(handshake.getAccepted());

        var heartbeat = client.heartbeat();
        assertTrue(heartbeat.getAccepted());
        assertTrue(heartbeat.getServerTimeUnixMs() > 0);

        client.close();
        assertEquals(1, disconnectCalls.get());
    }

    @Test
    void requiresHandshakeBeforeHeartbeat() {
        assertThrows(IllegalStateException.class, () -> client.heartbeat());
    }
}
