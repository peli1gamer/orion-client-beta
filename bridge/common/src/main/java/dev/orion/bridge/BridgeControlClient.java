package dev.orion.bridge;

import dev.orion.contracts.v1.BridgeControlGrpc;
import dev.orion.contracts.v1.DisconnectRequest;
import dev.orion.contracts.v1.HandshakeRequest;
import dev.orion.contracts.v1.HandshakeResponse;
import dev.orion.contracts.v1.HeartbeatRequest;
import dev.orion.contracts.v1.HeartbeatResponse;
import dev.orion.contracts.v1.HealthRequest;
import dev.orion.contracts.v1.HealthResponse;
import io.grpc.ManagedChannel;
import io.grpc.ManagedChannelBuilder;
import io.grpc.Metadata;
import io.grpc.StatusRuntimeException;
import io.grpc.stub.MetadataUtils;

import java.time.Duration;
import java.util.Objects;
import java.util.concurrent.TimeUnit;

/**
 * Loopback-only gRPC client used by a user-installed Minecraft mod.
 * Session credentials are attached as gRPC metadata, not protobuf fields.
 */
public final class BridgeControlClient implements AutoCloseable {
    private static final String PROTOCOL_VERSION = "1";
    private static final String TOKEN_HEADER = "x-orion-session-token";
    private static final Duration RPC_TIMEOUT = Duration.ofSeconds(3);

    private final ManagedChannel channel;
    private final BridgeControlGrpc.BridgeControlBlockingStub stub;
    private String registeredInstanceId;

    public BridgeControlClient(int port, String sessionToken) {
        if (port < 1 || port > 65535) {
            throw new IllegalArgumentException("port must be between 1 and 65535");
        }
        Objects.requireNonNull(sessionToken, "sessionToken");
        if (sessionToken.length() < 32) {
            throw new IllegalArgumentException("session token must contain at least 32 characters");
        }

        Metadata headers = new Metadata();
        Metadata.Key<String> tokenKey = Metadata.Key.of(
                TOKEN_HEADER, Metadata.ASCII_STRING_MARSHALLER);
        headers.put(tokenKey, sessionToken);

        this.channel = ManagedChannelBuilder
                .forAddress("127.0.0.1", port)
                .usePlaintext()
                .build();
        this.stub = BridgeControlGrpc.newBlockingStub(channel)
                .withInterceptors(MetadataUtils.newAttachHeadersInterceptor(headers));
    }

    public synchronized HandshakeResponse handshake(String instanceId, BridgeMetadata metadata) {
        Objects.requireNonNull(metadata, "metadata");
        if (registeredInstanceId != null) {
            throw new IllegalStateException("This client already completed a handshake.");
        }

        HandshakeRequest request = HandshakeRequest.newBuilder()
                .setProtocolVersion(PROTOCOL_VERSION)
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
            registeredInstanceId = instanceId;
            return response;
        } catch (StatusRuntimeException exception) {
            throw new IllegalStateException("Could not reach the local ORION core", exception);
        }
    }

    public synchronized HeartbeatResponse heartbeat() {
        if (registeredInstanceId == null) {
            throw new IllegalStateException("Handshake must succeed before sending heartbeats.");
        }

        try {
            HeartbeatResponse response = stub
                    .withDeadlineAfter(RPC_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                    .heartbeat(HeartbeatRequest.newBuilder()
                            .setClientInstanceId(registeredInstanceId)
                            .build());
            if (!response.getAccepted()) {
                registeredInstanceId = null;
                throw new IllegalStateException("ORION core rejected heartbeat: " + response.getRejectionReason());
            }
            return response;
        } catch (StatusRuntimeException exception) {
            throw new IllegalStateException("ORION heartbeat failed", exception);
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
    public synchronized void close() {
        if (registeredInstanceId != null && !channel.isShutdown()) {
            try {
                stub.withDeadlineAfter(RPC_TIMEOUT.toMillis(), TimeUnit.MILLISECONDS)
                        .disconnect(DisconnectRequest.newBuilder()
                                .setClientInstanceId(registeredInstanceId)
                                .build());
            } catch (StatusRuntimeException ignored) {
                // The server may already be stopped; stale-session cleanup is the fallback.
            } finally {
                registeredInstanceId = null;
            }
        }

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
