package dev.orion.fabric;

import dev.orion.bridge.BridgeMetadata;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.SharedConstants;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.List;
import java.util.Optional;

public final class OrionFabricClient implements ClientModInitializer {
    public static final String MOD_ID = "orion";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);
    private FabricBridgeRuntime runtime;

    @Override
    public void onInitializeClient() {
        ClientLifecycleEvents.CLIENT_STARTED.register(client -> startBridge());
        ClientLifecycleEvents.CLIENT_STOPPING.register(client -> stopBridge());
        LOGGER.info("ORION Fabric adapter loaded for Minecraft {}.",
                SharedConstants.getCurrentVersion().name());
    }

    private void startBridge() {
        if (runtime != null) return;

        Optional<String> token = Optional.ofNullable(System.getenv("ORION_SESSION_TOKEN"))
                .filter(value -> !value.isBlank());
        if (token.isEmpty()) {
            LOGGER.warn("ORION_SESSION_TOKEN is not set; the local bridge will remain disconnected.");
            return;
        }

        int port;
        try {
            port = Integer.parseInt(System.getenv().getOrDefault("ORION_CORE_PORT", "50051"));
            if (port < 1 || port > 65535) throw new NumberFormatException("port out of range");
        } catch (NumberFormatException exception) {
            LOGGER.error("ORION_CORE_PORT must be a valid TCP port; bridge startup was skipped.");
            return;
        }

        String loaderVersion = FabricLoader.getInstance()
                .getModContainer("fabricloader")
                .map(container -> container.getMetadata().getVersion().getFriendlyString())
                .orElse("unknown");

        var metadata = new BridgeMetadata(
                "0.1.0",
                SharedConstants.getCurrentVersion().name(),
                "fabric",
                loaderVersion,
                List.of("health.v1", "instance-metadata.v1", "heartbeat.v1", "disconnect.v1")
        );
        runtime = new FabricBridgeRuntime(port, token.get(), metadata);
        runtime.start();
    }

    private void stopBridge() {
        if (runtime == null) return;
        runtime.close();
        runtime = null;
    }
}
