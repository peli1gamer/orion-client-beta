# Building ORION

## Requirements

- .NET 8 SDK
- JDK 21
- Gradle 8.10.2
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

## Current limitations

- The Java client has not yet been wired into a loader lifecycle.
- The caller must provide the session credential; secure launcher-to-bridge handoff is future work.
- Fabric, Forge, and NeoForge adapters are not implemented.
- Minecraft 1.21.11 compatibility has not been verified in a launched game instance.
