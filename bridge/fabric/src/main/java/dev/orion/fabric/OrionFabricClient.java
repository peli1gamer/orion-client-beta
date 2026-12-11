package dev.orion.fabric;

import dev.orion.bridge.BridgeControlClient;
import dev.orion.bridge.BridgeMetadata;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

/** Fabric client entrypoint. All bridge I/O runs away from Minecraft's client thread. */
public final class OrionFabricClient implements ClientModInitializer {
    private static final Logger LOGGER = LoggerFactory.getLogger("ORION/Fabric");
    private static final int DEFAULT_CORE_PORT = 50051;
    private static final long HEARTBEAT_SECONDS = 15;

    private final AtomicBoolean stopping = new AtomicBoolean(false);
    private ScheduledExecutorService io;
    private BridgeControlClient bridge;

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> connect());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> disconnect());
        LOGGER.info("ORION Fabric adapter loaded for Minecraft 1.21.11.");
    }

    private void connect() {
        String token = System.getenv("ORION_SESSION_TOKEN");
        if (token == null || token.length() < 32) {
            LOGGER.warn("ORION bridge is idle: ORION_SESSION_TOKEN is not configured. No connection was attempted.");
            return;
        }

        int port = parsePort(System.getenv("ORION_CORE_PORT"));
        String instanceId = UUID.randomUUID().toString();
        String loaderVersion = FabricLoader.getInstance()
                .getModContainer("fabricloader")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");
        String modVersion = FabricLoader.getInstance()
                .getModContainer("orion_fabric")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("0.1.0");

        io = Executors.newSingleThreadScheduledExecutor(runnable -> {
            Thread thread = new Thread(runnable, "ORION-Fabric-Bridge");
            thread.setDaemon(true);
            return thread;
        });

        io.execute(() -> {
            if (stopping.get()) return;
            try {
                bridge = new BridgeControlClient(port, token);
                BridgeMetadata metadata = new BridgeMetadata(
                        modVersion,
                        "1.21.11",
                        "fabric",
                        loaderVersion,
                        List.of("health.v1", "instance-metadata.v1", "heartbeat.v1", "disconnect.v1")
                );
                var response = bridge.handshake(instanceId, metadata);
                LOGGER.info("Connected to ORION Core. Instance={}, Core={}, Minecraft={}",
                        instanceId, response.getBridgeVersion(), response.getMinecraftVersion());

                io.scheduleAtFixedRate(() -> {
                    if (stopping.get() || bridge == null) return;
                    try {
                        bridge.heartbeat();
                    } catch (RuntimeException exception) {
                        LOGGER.warn("ORION heartbeat failed; bridge will be closed.", exception);
                        closeBridge();
                    }
                }, HEARTBEAT_SECONDS, HEARTBEAT_SECONDS, TimeUnit.SECONDS);
            } catch (RuntimeException exception) {
                LOGGER.warn("Could not connect to the local ORION Core on 127.0.0.1:{}.", port, exception);
                closeBridge();
            }
        });
    }

    private void disconnect() {
        if (!stopping.compareAndSet(false, true)) return;
        ScheduledExecutorService executor = io;
        if (executor == null) return;
        executor.execute(this::closeBridge);
        executor.shutdown();
    }

    private void closeBridge() {
        BridgeControlClient current = bridge;
        bridge = null;
        if (current != null) current.close();
    }

    private static int parsePort(String configuredPort) {
        if (configuredPort == null || configuredPort.isBlank()) return DEFAULT_CORE_PORT;
        try {
            int port = Integer.parseInt(configuredPort);
            if (port < 1 || port > 65535) throw new NumberFormatException("out of range");
            return port;
        } catch (NumberFormatException exception) {
            LOGGER.warn("Invalid ORION_CORE_PORT; using {}.", DEFAULT_CORE_PORT);
            return DEFAULT_CORE_PORT;
        }
    }
}
