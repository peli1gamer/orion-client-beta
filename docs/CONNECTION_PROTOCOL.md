# ORION local bridge protocol v1

## Endpoint

- Transport: gRPC over HTTP/2
- Address: loopback only (127.0.0.1)
- Development port: 50051
- Protocol version: 1

The endpoint is intended for a local control application and a user-installed mod on the same computer. It is not a remote-control endpoint.

## Authentication

Every RPC must include the per-session credential in the ASCII gRPC metadata header x-orion-session-token. The server validates it before handling the request, including health, heartbeat, and disconnect calls. The credential is not part of any protobuf message.

The Java client attaches the header to its stub so it is sent on each call. The caller remains responsible for obtaining and storing the credential securely; this module does not persist it.

## Handshake and session lifecycle

1. Bridge sends protocol version, instance ID, Minecraft version, loader ID, and loader version.
2. Core validates authentication, protocol version, and required metadata.
3. Core registers the instance and records connection and last-seen timestamps.
4. Bridge sends a heartbeat periodically. The initial lease timeout is 45 seconds; the sweep interval is 5 seconds.
5. On graceful shutdown, bridge sends Disconnect.
6. If the bridge crashes or disappears without disconnecting, the core reaper removes the stale session after its heartbeat lease expires.

The Java client requires a successful handshake before sending heartbeat requests and attempts an explicit disconnect during close. The loader lifecycle owner must schedule regular heartbeat calls; a 15-second interval is the initial recommendation.

## Health

The health RPC requires authenticated metadata and reports core readiness. It is not a substitute for an instance heartbeat.

## Current limitations

- The development transport uses plaintext HTTP/2 on loopback. Do not expose this listener to a network interface or treat loopback as protection against other local processes running as the same user. Production transport needs TLS or a suitably protected local IPC transport.
- Session tokens are provided to the Java bridge by its caller; a secure per-run token handoff from the launcher is still required.
- The current .NET host uses one development token from ORION_SESSION_TOKEN; per-instance credentials and rotation remain future work.
- The reaper currently uses a fixed 45-second lease and a 5-second sweep interval.
- The Java gRPC client has not yet been owned by a Fabric, Forge, or NeoForge lifecycle adapter.

## Compatibility

Both sides generate message types from contracts/proto/orion/v1/bridge.proto. Field number 2 in HandshakeRequest is reserved because the former in-body credential field was removed. Keep field numbers stable. Add new fields with new numbers; do not reuse removed field numbers. Increment or negotiate the protocol version when behavior changes incompatibly.
