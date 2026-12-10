# ORION implementation roadmap

## Phase 1 — Foundation
- [x] Establish repository and project scope
- [x] Define the first versioned protocol messages
- [x] Add a minimal .NET lifecycle entry point
- [x] Add a shared Java bridge metadata contract
- [x] Add .NET gRPC server scaffolding and generated C# contract integration
- [x] Add loopback-only listener and session-token validation
- [x] Add initial multi-instance registry
- [ ] Run dotnet restore/build and resolve any compile issues
- [ ] Add automated tests for handshake and health RPC

## Phase 2 — Java bridge and protocol
- [ ] Generate Java types from the shared .proto contract
- [ ] Implement Java gRPC client
- [ ] Implement bridge identity and health reporting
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

A checked item means the corresponding source scaffold exists. It does not imply a successful build or passing tests until those are run in CI.
