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

## Phase 3 — Minecraft loader integration
- [ ] Verify exact Fabric, Forge, and NeoForge versions for Minecraft 1.21.11
- [ ] Implement Fabric adapter using supported APIs
- [ ] Implement Forge adapter using supported APIs
- [ ] Implement NeoForge adapter using supported APIs
- [ ] Verify compatibility in real Minecraft instances for each loader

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

A checked item means source exists and its listed automated check passed in the isolated ParallelPreview environment. It does not imply the Minecraft loader adapters are implemented or that a real game has been tested.
