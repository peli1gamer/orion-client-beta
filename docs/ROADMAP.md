# ORION implementation roadmap

## Phase 1 — Core and protocol foundation
- [x] Establish repository and project scope
- [x] Define the versioned Protocol Buffers contract
- [x] Add .NET gRPC host with loopback-only listener
- [x] Add gRPC metadata authentication for every RPC
- [x] Add instance registration and duplicate-ID rejection
- [x] Add heartbeat lease updates
- [x] Add explicit disconnect handling
- [x] Add automatic stale-session cleanup (45-second lease, 5-second sweep)
- [x] Add .NET unit and HTTP/2 gRPC integration tests
- [x] Verify .NET Release build and all 18 .NET tests in ParallelPreview

## Phase 2 — Java bridge foundation
- [x] Generate Java types from the shared proto contract
- [x] Implement loopback Java gRPC client
- [x] Add heartbeat and graceful disconnect to Java client
- [x] Add Java unit tests for metadata, input validation, and local gRPC lifecycle
- [x] Add opt-in real Java-to-.NET interoperability test
- [x] Verify Java Gradle build and test suite in ParallelPreview
- [x] Verify Java-to-.NET handshake, heartbeat, health, and disconnect in ParallelPreview
- [ ] Define secure per-run token handoff from launcher to bridge
- [ ] Add production TLS or protected local IPC transport
- [ ] Add reconnect policy and lifecycle owner that schedules regular heartbeats

## Phase 3 — Fabric integration (Minecraft 1.21.11)
- [x] Verify Fabric 1.21.11 toolchain versions against Fabric metadata
- [x] Implement the Fabric client lifecycle adapter using supported Fabric API events
- [x] Build a remapped Fabric mod JAR with nested gRPC runtime dependencies
- [x] Launch Minecraft 1.21.11 and verify Fabric adapter initialization
- [ ] Verify authenticated connection and heartbeat in a real Fabric game session
- [ ] Implement reconnect and secure launcher-to-mod token handoff

Forge and NeoForge are out of scope for this project.

## Phase 4 — Product features
- [ ] Module lifecycle and capability registry
- [ ] Supported game-state access
- [ ] HUD and rendering coordination through loader APIs
- [ ] Settings and profiles
- [ ] Diagnostics and recovery user experience

## Phase 5 — Quality and release
- [ ] Automated compatibility matrix
- [ ] Loader integration tests
- [ ] Clean shutdown and disconnect tests in-game
- [ ] CI builds and reproducible packaging
- [ ] User-facing installation and troubleshooting docs

A checked item means source exists and its listed automated check passed in the isolated ParallelPreview environment. The Fabric adapter builds and initializes in a development Minecraft client, but authenticated Core communication in a real game session remains outstanding.
