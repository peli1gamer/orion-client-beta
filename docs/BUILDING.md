# Building ORION

## Requirements

- .NET 8 SDK
- JDK 21
- Gradle 9.2.1 for the Fabric 1.21.11 build
- Network access for the first NuGet, Maven, Fabric and Mojang dependency restore

## Build and test the .NET Core

From the repository root:

```bash
dotnet restore tests/Orion.Core.Tests/Orion.Core.Tests.csproj
dotnet build tests/Orion.Core.Tests/Orion.Core.Tests.csproj --configuration Release --no-restore
dotnet test tests/Orion.Core.Tests/Orion.Core.Tests.csproj --configuration Release --no-build
```

The build generates C# gRPC types from contracts/proto/orion/v1/bridge.proto.

## Build and test the Java bridge and Fabric adapter

From the repository root:

```bash
cd bridge
./gradlew clean build --warning-mode all
```

This builds the shared Java protocol client, runs its JUnit tests, compiles the Fabric 1.21.11 adapter, verifies its mod metadata and packages the runtime libraries as nested JARs.

Pinned Fabric development matrix:

- Minecraft 1.21.11
- Java 21
- Fabric Loader 0.18.4
- Fabric API 0.141.7+1.21.11
- Fabric Loom 1.14.10
- Gradle 9.2.1

The resulting remapped mod JAR is in bridge/fabric/build/libs/.

## Optional Java-to-.NET interoperability test

Start ORION Core with a disposable development token:

```bash
export ORION_SESSION_TOKEN="$(openssl rand -hex 32)"
dotnet run --project src/Orion.Core/Orion.Core.csproj
```

In another terminal:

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

## Launch Minecraft with the Fabric bridge

Set ORION_SESSION_TOKEN in the environment inherited by the Minecraft launcher. The value must match the development Core token and contain at least 32 characters. ORION_CORE_PORT is optional and defaults to 50051.

The environment-variable handoff is a development convenience, not the final production credential-delivery design. Do not put credentials in source files, command-line arguments, logs or committed configuration.

## Current limitations

- The Fabric adapter has been launched in Minecraft 1.21.11 and completed an authenticated handshake plus live heartbeat against ORION Core; normal in-game shutdown still needs verification.
- Forge and NeoForge adapters are not implemented.
- The Java client has no persistent reconnect/backoff policy beyond its 15-second lifecycle retry cycle.
- Secure launcher-to-bridge token handoff is future work.
- Production TLS or protected local IPC transport is future work.
