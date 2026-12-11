package dev.orion.fabric;

import dev.orion.bridge.BridgeControlClient;
import dev.orion.bridge.BridgeMetadata;

import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

/** Owns the local bridge connection for one Minecraft client lifecycle. */
final class FabricBridgeRuntime implements AutoCloseable {
    private static final long HEARTBEAT_INTERVAL_SECONDS = 15;
    private final int port;
    private final String token;
    private final BridgeMetadata metadata;
    private final String instanceId = UUID.randomUUID().toString();
    private final ScheduledExecutorService worker;
    private BridgeControlClient client;
    private boolean closed;

    FabricBridgeRuntime(int port, String token, BridgeMetadata metadata) {
        this.port = port;
        this.token = token;
        this.metadata = metadata;
        this.worker = Executors.newSingleThreadScheduledExecutor(task -> {
            Thread thread = new Thread(task, "ORION-bridge-lifecycle");
            thread.setDaemon(true);
            return thread;
        });
    }

    void start() {
        worker.scheduleWithFixedDelay(this::maintainConnection, 0,
                HEARTBEAT_INTERVAL_SECONDS, TimeUnit.SECONDS);
        OrionFabricClient.LOGGER.info("ORION bridge lifecycle worker started.");
    }

    private synchronized void maintainConnection() {
        if (closed) return;
        try {
            if (client == null) {
                var candidate = new BridgeControlClient(port, token);
                try {
                    var response = candidate.handshake(instanceId, metadata);
                    OrionFabricClient.LOGGER.info(
                            "Connected to ORION Core {} using Fabric {}.",
                            response.getBridgeVersion(), metadata.loaderVersion());
                    client = candidate;
                } catch (RuntimeException exception) {
                    candidate.close();
                    throw exception;
                }
                return;
            }
            var heartbeat = client.heartbeat();
            if (!heartbeat.getAccepted()) {
                throw new IllegalStateException("ORION Core did not accept the bridge heartbeat.");
            }
        } catch (RuntimeException exception) {
            OrionFabricClient.LOGGER.warn(
                    "ORION bridge connection is unavailable; retrying in {} seconds: {}",
                    HEARTBEAT_INTERVAL_SECONDS, exception.getMessage());
            closeClient();
        }
    }

    @Override
    public void close() {
        synchronized (this) {
            if (closed) return;
            closed = true;
        }
        worker.shutdown();
        try {
            if (!worker.awaitTermination(4, TimeUnit.SECONDS)) worker.shutdownNow();
        } catch (InterruptedException exception) {
            worker.shutdownNow();
            Thread.currentThread().interrupt();
        }
        synchronized (this) {
            closeClient();
        }
        OrionFabricClient.LOGGER.info("ORION bridge lifecycle worker stopped.");
    }

    private void closeClient() {
        if (client == null) return;
        try {
            client.close();
        } catch (RuntimeException exception) {
            OrionFabricClient.LOGGER.debug("ORION bridge close completed with a recoverable error.", exception);
        } finally {
            client = null;
        }
    }
}
