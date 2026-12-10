# ORION implementation roadmap

## Phase 1 — Foundation
- [x] Establish repository and project scope
- [x] Define the first versioned protocol messages
- [x] Add a minimal .NET lifecycle entry point
- [x] Add a shared Java bridge metadata contract
- [ ] Pin dependency and loader versions

## Phase 2 — Protocol and local transport
- [ ] Generate C# and Java types from the .proto contract
- [ ] Implement authenticated loopback-only gRPC
- [ ] Add protocol negotiation, timeouts, size limits, and health checks
- [ ] Add multi-instance identity and graceful reconnect

## Phase 3 — Loader integrations
- [ ] Implement Fabric adapter using supported APIs
- [ ] Implement Forge adapter using supported APIs
- [ ] Implement NeoForge adapter using supported APIs
- [ ] Verify compatibility against the exact supported game/loader matrix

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

A checked item means only that the corresponding repository artifact exists; it does not imply a complete integration or passing build.
