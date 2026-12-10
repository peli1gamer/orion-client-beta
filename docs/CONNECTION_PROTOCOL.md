# ORION local bridge protocol v1

## Endpoint

- Transport: gRPC over HTTP/2
- Address: loopback only (127.0.0.1)
- Development port: 50051
- Protocol version: 1

The endpoint is intended for a local control application and a user-installed mod on the same computer. It is not a remote-control endpoint.

## Handshake

The bridge sends the protocol version, per-session credential, unique client instance ID, Minecraft version, loader ID, and loader version.

The core validates the credential, protocol version, and required metadata before registering the instance. Duplicate instance IDs are rejected.

## Health

The initial health RPC reports core readiness. It is currently a development diagnostic and is not proof that a particular bridge instance remains connected.

## Current limitations

- The credential is currently carried in the handshake protobuf body. Before a production release, move it to per-call gRPC metadata or an equivalent authenticated channel mechanism, and ensure health and future RPCs are authenticated too.
- Session expiration, disconnect-driven deregistration, and reconnect semantics remain to be implemented.
- The Java client has no loader lifecycle owner yet.
- Loopback binding limits network exposure but does not replace OS-level local-user isolation.

## Compatibility

Both sides generate message types from contracts/proto/orion/v1/bridge.proto. Keep field numbers stable. Add new fields with new numbers; do not reuse removed field numbers. Increment or negotiate the protocol version when behavior changes incompatibly.
