# ORION

ORION is a local control application for Minecraft Java Edition, built around a supported, user-installed mod bridge.

## Project status

This repository is an architecture and starter-code foundation. It is not yet a complete or tested client. Loader adapters, dependency versions, packaging, and end-to-end integration still need implementation and verification.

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
- `bridge/common/` — shared Java bridge contracts
- `bridge/fabric/`, `bridge/forge/`, `bridge/neoforge/` — loader adapter modules
- `docs/` — architecture and implementation roadmap

## Build status

The initial commit establishes the project contract and structure. Build instructions will be added once the loader and gRPC dependency versions are pinned and CI builds are in place.

## Safety and compatibility

Only install bridge builds from sources you trust. The bridge should expose supported game state and lifecycle operations through loader APIs, validate every incoming message, bind its local endpoint to loopback, and shut down cleanly. Unsupported game or loader versions should be rejected gracefully.
