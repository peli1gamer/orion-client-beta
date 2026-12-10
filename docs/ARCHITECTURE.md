# ORION architecture

## Scope

ORION is a local C# control application paired with a Java mod bridge installed by the user through a supported Minecraft mod loader. The bridge is the integration boundary: it uses documented loader and game APIs and does not attach to or modify the Minecraft process externally.

## Components

1. **Orion.Core (.NET 8):** owns application lifecycle, configuration, instance registry, connection management, and diagnostics.
2. **Java bridge:** runs inside the game as an ordinary installed mod and exposes a narrow, versioned API.
3. **Loader adapters:** Fabric, Forge, and NeoForge implementations behind common bridge interfaces.
4. **Protocol contract:** Protocol Buffers messages shared by both sides.
5. **Transport:** gRPC on loopback only, with per-session authentication, bounded message sizes, deadlines, and protocol negotiation.

## Connection lifecycle

1. Core starts and creates a per-session random credential.
2. Bridge starts through the mod loader and advertises its metadata through the local handshake.
3. Core validates protocol version, game version, loader identity, and session credential.
4. Core registers the connection under a unique instance ID.
5. Health checks and explicit lifecycle messages monitor the session.
6. On disconnect, either side releases resources and reports a recoverable state.

The bridge must not listen on a public network interface. Authentication material must not be logged or persisted in plaintext.

## Compatibility

Treat Minecraft version and loader version as explicit compatibility inputs. Reject unknown combinations with a clear diagnostic instead of guessing. Pin exact loader and library versions before claiming a build is reproducible.

## Non-goals

- Process injection or remote-thread execution
- Hidden or unauthorized game-memory access
- Anti-cheat evasion
- Bypassing Minecraft or server security controls

## Open implementation decisions

- Pin exact Fabric, Forge, and NeoForge versions for Minecraft 1.21.11.
- Select and pin the Java gRPC transport implementation.
- Generate C# and Java protocol classes from the shared .proto contract.
- Define capability negotiation and supported game-state APIs.
- Add CI builds and compatibility tests for each loader.
