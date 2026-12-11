# Building ORION

## Requirements

- .NET 8 SDK
- JDK 21
- Gradle 8.10.2 for the common bridge; Gradle 9.2.1 for Fabric Loom
- Network access for the first NuGet and Maven dependency restore

## Build and test the .NET Core

From the repository root:

```bash
dotnet restore tests/Orion.Core.Tests/Orion.Core.Tests.csproj
dotnet build tests/Orion.Core.Tests/Orion.Core.Tests.csproj --configuration Release --no-restore
dotnet test tests/Orion.Core.Tests/Orion.Core.Tests.csproj --configuration Release --no-build
```

The build generates C# gRPC types from contracts/proto/orion/v1/bridge.proto.

## Build and test the Java bridge

```bash
cd bridge/common
gradle clean test --warning-mode all
```

The Gradle build generates Java protobuf messages and gRPC stubs from the same shared contract.

## Optional Java-to-.NET interoperability test

Start ORION Core with a disposable development token:

```bash
export ORION_SESSION_TOKEN="$(openssl rand -hex 32)"
dotnet run --project src/Orion.Core/Orion.Core.csproj
```

In another terminal, run:

```bash
cd bridge/common
gradle test --tests dev.orion.bridge.DotnetCoreInteropTest \
  -Dorion.integration=true \
  -Dorion.token="$ORION_SESSION_TOKEN"
```

This opt-in test exercises the real Java client against the running .NET service. The test token is passed to the test process and must never be committed or logged.

## Run the Core

ORION Core requires ORION_SESSION_TOKEN with a random value of at least 32 characters. PowerShell example:

```powershell
$env:ORION_SESSION_TOKEN = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
dotnet run --project src/Orion.Core/Orion.Core.csproj
```

The development gRPC endpoint binds to loopback at 127.0.0.1:50051. The current plaintext HTTP/2 transport is development-only; production requires TLS or an appropriately protected local IPC transport.

## Build the Fabric 1.21.11 adapter

The project currently targets Fabric only. Forge and NeoForge are not planned.

```bash
gradle -p bridge/fabric clean build --warning-mode all
```

The remapped mod JAR is written to `bridge/fabric/build/libs/orion-fabric-0.1.0.jar`. This subproject uses Fabric Loom 1.14 and Gradle 9.2.1. See `bridge/fabric/README.md` for the development-only environment variables and adapter scope.

## Current limitations

- The Fabric adapter has compiled and produced a remapped JAR, and the development Minecraft 1.21.11 client confirmed that the mod initializes. An in-game authenticated Core session has not yet been verified.
- The development adapter reads a local test token from `ORION_SESSION_TOKEN`; secure launcher-to-bridge handoff remains future work.
- Reconnection after a lost bridge connection is not implemented.
- The Core's plaintext HTTP/2 transport is development-only; production requires TLS or appropriately protected local IPC.
