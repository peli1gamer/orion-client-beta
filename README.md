# ORION

ORION is a local control application for Minecraft Java Edition, built around a supported, user-installed mod bridge.

## Project status

The .NET Core and shared Java gRPC bridge have automated tests. The Fabric 1.21.11 adapter compiles and packages as a mod JAR, and has been launched in Minecraft with a successful authenticated Core handshake and live heartbeat. Graceful in-game shutdown and broader gameplay compatibility checks remain outstanding. Forge and NeoForge adapters are not implemented yet.

## Design direction

- **Control core:** C# / .NET 8
- **Bridge:** Java 21, installed as a normal Fabric, Forge, or NeoForge mod
- **Target game:** Minecraft Java Edition 1.21.11 (compatibility must be verified per loader)
- **Transport:** Protocol Buffers over authenticated loopback gRPC
- **Operation:** One computer; no second PC or internet connection required for local use

ORION will use documented mod-loader and game APIs. It will not use process injection, hidden memory modification, or anti-cheat evasion.

## Repository layout

- `contracts/proto/orion/v1/` — versioned C# ↔ Java protocol contract
- `src/Orion.Core/` — .NET control-core starter
- `bridge/common/` — shared Java bridge contracts and gRPC client
- `bridge/fabric/` — Fabric 1.21.11 client lifecycle adapter
- `bridge/forge/` and `bridge/neoforge/` — planned loader adapters
- `docs/` — architecture and implementation roadmap

## Build status

Build the Java bridge and Fabric adapter from bridge/ with ./gradlew clean build. The pinned development matrix is Minecraft 1.21.11, Java 21, Fabric Loader 0.18.4, Fabric API 0.141.7+1.21.11, Loom 1.14.10 and Gradle 9.2.1. The mod JAR includes the shared bridge and its runtime libraries.

## Safety and compatibility

Only install bridge builds from sources you trust. The bridge should expose supported game state and lifecycle operations through loader APIs, validate every incoming message, bind its local endpoint to loopback, and shut down cleanly. Unsupported game or loader versions should be rejected gracefully.
