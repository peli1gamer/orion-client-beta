package dev.orion.bridge;

import dev.orion.contracts.v1.BridgeControlGrpc;
import dev.orion.contracts.v1.HandshakeRequest;
import dev.orion.contracts.v1.HandshakeResponse;
import dev.orion.contracts.v1.HealthRequest;
import dev.orion.contracts.v1.HealthResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.StatusRuntimeException;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Loopback-only gRPC client used by a user-installed Minecraft mod.
 *
 * The session token is supplied by the local launcher/configuration layer;
 * this class never reads or writes credentials itself.
 */
public final class BridgeControlClient implements AutoCloseable {
    private static final String PROTOCOL_VERSION = "1";
    private static final Duration RPC_TIMEOUT = Duration.ofSeconds(3);

    private final ManagedChannel channel;
    private final BridgeControlGrpc.BridgeControlBlockingStub stub;
    private final String sessionToken;

    public BridgeControlClient(int port, String sessionToken) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("port must be between 1 and 65535");
        }
        this.sessionToken = Objects.requireNonNull(sessionToken, "sessionToken");
        if (sessionToken.length() < 32) {
            throw new IllegalArgumentException("session token must contain at least 32 characters");
        }

        this.channel = ManagedChannelBuilder
                .forAddress("127.0.0.1", port)
                .usePlaintext()
                .build();
        this.stub = BridgeControlGrpc.newBlockingStub(channel);
    }

    public HandshakeResponse handshake(
            String instanceId,
            BridgeMetadata metadata
    ) {
        Objects.requireNonNull(metadata, "metadata");
        HandshakeRequest request = HandshakeRequest.newBuilder()
                .setProtocolVersion(PROTOCOL_VERSION)
                .setSessionToken(sessionToken)
                .setClientInstanceId(requireText(instanceId, "instanceId"))
                .setMinecraftVersion(metadata.minecraftVersion())
                .setLoaderId(metadata.loaderId())
                .setLoaderVersion(metadata.loaderVersion())
                .build();

        try {
            HandshakeResponse response = stub
                    .withDeadlineAfter(RPC_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                    .handshake(request);
            if (!response.getAccepted()) {
                throw new IllegalStateException(
                        "ORION core rejected bridge handshake: " + response.getRejectionReason()
                );
            }
            return response;
        } catch (StatusRuntimeException exception) {
            throw new IllegalStateException("Could not reach the local ORION core", exception);
        }
    }

    public HealthResponse getHealth() {
        try {
            return stub.withDeadlineAfter(RPC_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                    .getHealth(HealthRequest.getDefaultInstance());
        } catch (StatusRuntimeException exception) {
            throw new IllegalStateException("ORION health request failed", exception);
        }
    }

    private static String requireText(String value, String name) {
        Objects.requireNonNull(value, name);
        if (value.isBlank()) {
            throw new IllegalArgumentException(name + " must not be blank");
        }
        return value;
    }

    @Override
    public void close() {
        channel.shutdown();
        try {
            if (!channel.awaitTermination(2, TimeUnit.SECONDS)) {
                channel.shutdownNow();
            }
        } catch (InterruptedException exception) {
            channel.shutdownNow();
            Thread.currentThread().interrupt();
        }
    }
}
