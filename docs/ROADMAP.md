# ORION implementation roadmap

## Phase 1 — Foundation
- [x] Establish repository and project scope
- [x] Define the first versioned protocol messages
- [x] Add a minimal .NET lifecycle entry point
- [x] Add a shared Java bridge metadata contract
- [x] Add .NET gRPC server scaffolding and generated C# contract integration
- [x] Add loopback-only listener and session-token validation
- [x] Add initial multi-instance registry
- [x] Verify .NET restore and build in GitHub Actions
- [ ] Add automated tests for handshake and health RPC

## Phase 2 — Java bridge and protocol
- [x] Add Gradle module configuration for shared protocol generation
- [x] Add Java loopback gRPC client source
- [x] Add unit tests for metadata immutability and client argument validation
- [x] Pin Gradle 8.10.2 in Java CI for reproducible tool setup
- [ ] Verify Java bridge compilation and tests in CI
- [ ] Implement bridge identity and health reporting in a loader lifecycle
- [ ] Add graceful connection lifecycle and reconnect
- [ ] Define safe session-token handoff to the user-installed bridge

## Phase 3 — Loader integrations
- [ ] Verify exact Fabric, Forge, and NeoForge versions for Minecraft 1.21.11
- [ ] Implement Fabric adapter using supported APIs
- [ ] Implement Forge adapter using supported APIs
- [ ] Implement NeoForge adapter using supported APIs
- [ ] Verify compatibility against the exact game/loader matrix

## Phase 4 — Product features
- [ ] Module lifecycle and capability registry
- [ ] Supported game-state access
- [ ] HUD/render coordination through loader APIs
- [ ] Settings and profiles
- [ ] Diagnostics and recovery UX

## Phase 5 — Quality
- [ ] Automated protocol tests
- [ ] Loader compatibility tests
- [ ] Clean shutdown and disconnect tests
- [ ] CI builds and reproducible packaging
- [ ] User-facing installation and troubleshooting docs

A checked item means the corresponding source scaffold exists. Build items are checked only after CI confirms them; loader integration items require testing inside the exact supported game and loader versions.
