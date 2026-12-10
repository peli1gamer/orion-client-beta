package dev.orion.bridge;

import java.util.List;
import java.util.Objects;

/**
 * Describes a bridge instance to the ORION control core.
 * Loader-specific modules should populate this from their supported loader APIs.
 */
public record BridgeMetadata(
        String bridgeVersion,
        String minecraftVersion,
        String loaderId,
        String loaderVersion,
        List<String> capabilities
) {
    public BridgeMetadata {
        Objects.requireNonNull(bridgeVersion, "bridgeVersion");
        Objects.requireNonNull(minecraftVersion, "minecraftVersion");
        Objects.requireNonNull(loaderId, "loaderId");
        Objects.requireNonNull(loaderVersion, "loaderVersion");
        capabilities = List.copyOf(Objects.requireNonNull(capabilities, "capabilities"));
    }
}
