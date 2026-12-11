# ORION Fabric adapter

This module is a normal client-side Fabric mod for Minecraft Java Edition 1.21.11.
It owns the shared Java bridge client for the Fabric client lifecycle.

## Pinned development matrix

- Minecraft: 1.21.11
- Java: 21
- Fabric Loader: 0.18.4
- Fabric API: 0.141.7+1.21.11
- Fabric Loom: 1.14.10
- Gradle: 9.2.1

The Minecraft 1.21.11 Fabric release notes recommend Loom 1.14 and document Loader 0.18.1 as the initial stable baseline. This repository pins Loom 1.14.10 and Loader 0.18.4. The build, metadata validation and a live Minecraft-to-Core handshake/heartbeat have passed; normal in-game shutdown and broader gameplay compatibility remain to be tested.

## Local development configuration

Set ORION_SESSION_TOKEN in the environment used to launch Minecraft. It must match the development token configured for ORION Core and contain at least 32 characters. Optionally set ORION_CORE_PORT; the default is 50051.

The environment-variable handoff is a development convenience, not the final production credential-delivery design. Do not put credentials in source files, command-line arguments, logs, or committed configuration.

## Lifecycle

- Fabric's client-start event creates the runtime.
- A single daemon worker performs the gRPC handshake and heartbeats every 15 seconds.
- Failed connections are retried on the next scheduled cycle.
- Fabric's client-stopping event shuts down the worker and attempts a graceful disconnect.
- Network calls do not run on the render or tick thread.

## Build

Run gradle clean build from this directory. The resulting mod jar is in build/libs/.
