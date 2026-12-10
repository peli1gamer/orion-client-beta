# ORION Java bridge common module

This module contains loader-neutral Java bridge code and generates its protocol
classes from the shared contract in `contracts/proto/orion/v1/bridge.proto`.

## Requirements

- JDK 21
- Gradle 8.7 or newer

## Build

From this directory:

```sh
gradle clean test
```

The Gradle Protobuf plugin generates Java messages and gRPC stubs during the
build. Generated sources are build outputs and should not be committed.

## Connection boundary

`BridgeControlClient` connects only to `127.0.0.1`. The caller supplies the
session token; this module does not persist or log it. Do not expose this client
on a public interface or repurpose it for remote servers.

Loader-specific entry points should create and close this client using their
normal mod lifecycle callbacks. No loader adapter is included yet.
