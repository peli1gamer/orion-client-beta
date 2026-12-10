# ORION local bridge protocol v1

## Endpoint

- Transport: gRPC over HTTP/2
- Address: loopback only (127.0.0.1)
- Development port: 50051
- Protocol version: 1

The endpoint is intended for a local control application and a user-installed mod on the same computer. It is not a remote-control endpoint.

## Authentication

Every RPC must include the per-session credential in the ASCII gRPC metadata header `x-orion-session-token`. The server validates it before handling the request, including health checks. The credential is not part of any protobuf message.

The Java client attaches the header to its stub so it is sent on each call. The caller remains responsible for obtaining and storing the credential securely; this module does not persist it.

## Handshake

The bridge sends the protocol version, unique client instance ID, Minecraft version, loader ID, and loader version. The core validates the credential, protocol version, and required metadata before registering the instance. Duplicate instance IDs are rejected.

## Health

The health RPC requires the same authenticated metadata as the handshake. It reports core readiness; it is not proof that a particular bridge instance remains connected.

## Current limitations

- Session expiration, disconnect-driven deregistration, and reconnect semantics remain to be implemented.
- The Java client has no loader lifecycle owner yet.
- Loopback binding limits network exposure but does not replace OS-level local-user isolation.
- The development transport uses plaintext HTTP/2 on loopback. Do not expose this listener to a network interface or treat loopback as protection against other local processes running as the same user.

## Compatibility

Both sides generate message types from contracts/proto/orion/v1/bridge.proto. Field number 2 in HandshakeRequest is reserved because the former in-body credential field was removed. Keep field numbers stable. Add new fields with new numbers; do not reuse removed field numbers. Increment or negotiate the protocol version when behavior changes incompatibly.
