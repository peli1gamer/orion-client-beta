# ORION Fabric adapter

The first loader adapter targets **Minecraft 1.21.11 + Fabric** only. Forge and NeoForge are intentionally out of scope.

## Requirements

- JDK 21
- Gradle 9.2.1 (Fabric Loom 1.14 requires Gradle 9.2+)
- Minecraft 1.21.11
- Fabric Loader 0.18.1 or newer
- Fabric API 0.141.7+1.21.11 or newer within the 1.21.11 line

## Build

From the repository root:

```bash
gradle -p bridge/fabric clean build
```

The remapped client mod is written to:

```text
bridge/fabric/build/libs/orion-fabric-0.1.0.jar
```

The build compiles the loader-neutral Java bridge sources and generates protocol classes from the shared protobuf contract. The gRPC runtime dependencies are nested in the mod JAR through Fabric's nested-JAR metadata.

## Development connection

The adapter uses the regular Fabric client lifecycle. It opens the local Core connection after the client starts, sends heartbeats every 15 seconds on a dedicated daemon thread, and attempts a graceful disconnect while the client stops. It does not perform network work on Minecraft's client thread.

For local development only, provide these environment variables to the Minecraft launcher process:

- `ORION_SESSION_TOKEN`: a disposable local token matching `ORION_SESSION_TOKEN` configured on the Core; at least 32 characters.
- `ORION_CORE_PORT`: optional Core port; defaults to `50051`.

If the token is absent, the adapter stays idle and logs a warning. The environment-variable handoff is temporary development plumbing, not the final launcher integration. Do not commit credentials. The Core listener must remain bound to loopback.

## Scope and known gaps

- This adapter currently establishes and maintains the authenticated local bridge session only.
- Secure per-run launcher-to-mod token handoff is not implemented.
- Production transport protection is not implemented; the current Core transport is development-only plaintext HTTP/2 on loopback.
- Reconnection after a lost connection is not implemented.
- A real Minecraft launch and in-game lifecycle test is still required; a successful Gradle build alone does not establish runtime compatibility.
