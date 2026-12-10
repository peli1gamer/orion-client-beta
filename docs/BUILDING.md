# Building ORION Core

## Requirements

- .NET 8 SDK
- Network access for the first NuGet restore

## Build

From the repository root:

```bash
dotnet restore src/Orion.Core/Orion.Core.csproj
dotnet build src/Orion.Core/Orion.Core.csproj --configuration Release
```

The build generates C# gRPC service types from `contracts/proto/orion/v1/bridge.proto`.

## Run

ORION Core currently requires a per-run session credential supplied through the environment variable `ORION_SESSION_TOKEN`. Use a securely generated random value of at least 32 characters. Do not commit it, paste it into source files, or include it in logs.

PowerShell example:

```powershell
$env:ORION_SESSION_TOKEN = [Convert]::ToBase64String([Security.Cryptography.RandomNumberGenerator]::GetBytes(32))
dotnet run --project src/Orion.Core/Orion.Core.csproj
```

The gRPC endpoint binds to loopback at `127.0.0.1:50051`. This is a development endpoint; production packaging still needs an authenticated token handoff, connection/session expiry, and an end-to-end Java client.

## Current limitations

- The Java gRPC client is not implemented yet.
- The handshake currently registers instance metadata, but disconnect-driven deregistration is not yet implemented.
- The health RPC is a development diagnostic endpoint and does not yet prove an authenticated live bridge session.
- The Fabric, Forge, and NeoForge adapters are placeholders.
- CI is configured to compile the .NET core; a green CI run is required before calling this milestone build-verified.
