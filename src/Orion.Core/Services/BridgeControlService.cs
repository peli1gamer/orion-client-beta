using Grpc.Core;
using Orion.Contracts.V1;

namespace Orion.Core.Services;

public sealed class BridgeControlService : BridgeControl.BridgeControlBase
{
    private const string SupportedProtocolVersion = "1";
    private const string TokenHeader = "x-orion-session-token";
    private readonly SessionAuthenticator _authenticator;
    private readonly BridgeSessionRegistry _registry;
    private readonly ILogger<BridgeControlService> _logger;

    public BridgeControlService(
        SessionAuthenticator authenticator,
        BridgeSessionRegistry registry,
        ILogger<BridgeControlService> logger)
    {
        _authenticator = authenticator;
        _registry = registry;
        _logger = logger;
    }

    public override Task<HandshakeResponse> Handshake(
        HandshakeRequest request,
        ServerCallContext context)
    {
        EnsureAuthenticated(context);

        if (request.ProtocolVersion != SupportedProtocolVersion)
        {
            return Task.FromResult(new HandshakeResponse
            {
                Accepted = false,
                RejectionReason = $"Unsupported protocol version. Expected {SupportedProtocolVersion}."
            });
        }

        if (string.IsNullOrWhiteSpace(request.ClientInstanceId) ||
            string.IsNullOrWhiteSpace(request.MinecraftVersion) ||
            string.IsNullOrWhiteSpace(request.LoaderId) ||
            string.IsNullOrWhiteSpace(request.LoaderVersion))
        {
            return Task.FromResult(new HandshakeResponse
            {
                Accepted = false,
                RejectionReason = "Required instance metadata is missing."
            });
        }

        var now = DateTimeOffset.UtcNow;
        var instance = new BridgeInstance(
            request.ClientInstanceId,
            request.MinecraftVersion,
            request.LoaderId,
            request.LoaderVersion,
            now,
            now);

        if (!_registry.TryRegister(instance))
        {
            return Task.FromResult(new HandshakeResponse
            {
                Accepted = false,
                RejectionReason = "An instance with this ID is already connected."
            });
        }

        _logger.LogInformation(
            "Bridge connected: instance {InstanceId}, Minecraft {MinecraftVersion}, loader {LoaderId} {LoaderVersion}",
            instance.InstanceId, instance.MinecraftVersion, instance.LoaderId, instance.LoaderVersion);

        var response = new HandshakeResponse
        {
            Accepted = true,
            BridgeVersion = "0.1.0",
            MinecraftVersion = instance.MinecraftVersion,
            LoaderId = instance.LoaderId,
            LoaderVersion = instance.LoaderVersion
        };
        response.Capabilities.Add("health.v1");
        response.Capabilities.Add("instance-metadata.v1");
        response.Capabilities.Add("heartbeat.v1");
        response.Capabilities.Add("disconnect.v1");
        return Task.FromResult(response);
    }

    public override Task<HeartbeatResponse> Heartbeat(
        HeartbeatRequest request,
        ServerCallContext context)
    {
        EnsureAuthenticated(context);

        if (string.IsNullOrWhiteSpace(request.ClientInstanceId))
            return Task.FromResult(new HeartbeatResponse
            {
                Accepted = false,
                RejectionReason = "Instance ID is required."
            });

        var now = DateTimeOffset.UtcNow;
        if (!_registry.TryHeartbeat(request.ClientInstanceId, now, out _))
            return Task.FromResult(new HeartbeatResponse
            {
                Accepted = false,
                RejectionReason = "Instance is not registered. Perform a handshake first."
            });

        return Task.FromResult(new HeartbeatResponse
        {
            Accepted = true,
            ServerTimeUnixMs = now.ToUnixTimeMilliseconds()
        });
    }

    public override Task<DisconnectResponse> Disconnect(
        DisconnectRequest request,
        ServerCallContext context)
    {
        EnsureAuthenticated(context);

        if (string.IsNullOrWhiteSpace(request.ClientInstanceId))
            return Task.FromResult(new DisconnectResponse { Removed = false });

        var removed = _registry.Remove(request.ClientInstanceId);
        if (removed)
            _logger.LogInformation("Bridge disconnected: instance {InstanceId}", request.ClientInstanceId);

        return Task.FromResult(new DisconnectResponse { Removed = removed });
    }

    public override Task<HealthResponse> GetHealth(
        HealthRequest request,
        ServerCallContext context)
    {
        EnsureAuthenticated(context);
        return Task.FromResult(new HealthResponse
        {
            State = HealthResponse.Types.State.Ready,
            DiagnosticMessage = "ORION Core is accepting authenticated local bridge requests."
        });
    }

    private void EnsureAuthenticated(ServerCallContext context)
    {
        var token = context.RequestHeaders.GetValue(TokenHeader);
        if (!_authenticator.IsValid(token ?? string.Empty))
            throw new RpcException(new Status(StatusCode.Unauthenticated, "Invalid local session credential."));
    }
}
