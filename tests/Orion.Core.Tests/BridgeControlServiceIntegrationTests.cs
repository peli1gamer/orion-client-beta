using System.Net;
using Grpc.Core;
using Grpc.Net.Client;
using Microsoft.AspNetCore.Builder;
using Microsoft.AspNetCore.Hosting;
using Microsoft.AspNetCore.Hosting.Server;
using Microsoft.AspNetCore.Hosting.Server.Features;
using Microsoft.AspNetCore.Server.Kestrel.Core;
using Microsoft.Extensions.DependencyInjection;
using Orion.Contracts.V1;
using Orion.Core.Services;
using Xunit;

namespace Orion.Core.Tests;

public sealed class BridgeControlServiceIntegrationTests : IAsyncLifetime
{
    private const string Token = "integration-test-token-0123456789abcdef";
    private const string TokenHeader = "x-orion-session-token";

    private readonly BridgeSessionRegistry _registry = new();
    private WebApplication? _app;
    private GrpcChannel? _channel;
    private BridgeControl.BridgeControlClient _client = null!;

    public async Task InitializeAsync()
    {
        AppContext.SetSwitch("System.Net.Http.SocketsHttpHandler.Http2UnencryptedSupport", true);

        var builder = WebApplication.CreateBuilder();
        builder.WebHost.ConfigureKestrel(options =>
            options.Listen(IPAddress.Loopback, 0, listen =>
                listen.Protocols = HttpProtocols.Http2));

        builder.Services.AddGrpc();
        builder.Services.AddSingleton(_registry);
        builder.Services.AddSingleton(new SessionAuthenticator(Token));
        builder.Services.AddSingleton<BridgeControlService>();

        _app = builder.Build();
        _app.MapGrpcService<BridgeControlService>();
        await _app.StartAsync();

        var server = _app.Services.GetRequiredService<IServer>();
        var address = server.Features.Get<IServerAddressesFeature>()!.Addresses.Single();
        _channel = GrpcChannel.ForAddress(address);
        _client = new BridgeControl.BridgeControlClient(_channel);
    }

    public async Task DisposeAsync()
    {
        _channel?.Dispose();
        if (_app is not null)
        {
            await _app.StopAsync();
            await _app.DisposeAsync();
        }
    }

    [Fact]
    public async Task AuthenticatedHandshakeRegistersInstanceAndHeartbeatRenewsIt()
    {
        var response = await _client.HandshakeAsync(
            CreateHandshake("instance-1"), AuthenticatedCall());

        Assert.True(response.Accepted);
        Assert.True(_registry.TryGet("instance-1", out var beforeHeartbeat));
        Assert.NotNull(beforeHeartbeat);

        var heartbeat = await _client.HeartbeatAsync(
            new HeartbeatRequest { ClientInstanceId = "instance-1" },
            AuthenticatedCall());

        Assert.True(heartbeat.Accepted);
        Assert.True(_registry.TryGet("instance-1", out var afterHeartbeat));
        Assert.NotNull(afterHeartbeat);
        Assert.True(afterHeartbeat!.LastSeenAt >= beforeHeartbeat!.LastSeenAt);
    }

    [Fact]
    public async Task InvalidCredentialIsRejected()
    {
        var exception = await Assert.ThrowsAsync<RpcException>(async () =>
            await _client.HandshakeAsync(
                CreateHandshake("instance-unauthorized"),
                AuthenticatedCall("wrong-token")));

        Assert.Equal(StatusCode.Unauthenticated, exception.StatusCode);
        Assert.Empty(_registry.GetAll());
    }

    [Fact]
    public async Task DuplicateInstanceIdIsRejected()
    {
        Assert.True((await _client.HandshakeAsync(
            CreateHandshake("duplicate"), AuthenticatedCall())).Accepted);

        var second = await _client.HandshakeAsync(
            CreateHandshake("duplicate"), AuthenticatedCall());

        Assert.False(second.Accepted);
        Assert.Contains("already connected", second.RejectionReason);
        Assert.Single(_registry.GetAll());
    }

    [Fact]
    public async Task UnsupportedProtocolIsRejectedWithoutRegistering()
    {
        var request = CreateHandshake("wrong-protocol");
        request.ProtocolVersion = "999";

        var response = await _client.HandshakeAsync(request, AuthenticatedCall());

        Assert.False(response.Accepted);
        Assert.Empty(_registry.GetAll());
    }

    [Fact]
    public async Task HeartbeatRequiresRegisteredInstance()
    {
        var response = await _client.HeartbeatAsync(
            new HeartbeatRequest { ClientInstanceId = "not-registered" },
            AuthenticatedCall());

        Assert.False(response.Accepted);
    }

    [Fact]
    public async Task DisconnectRemovesRegisteredInstance()
    {
        await _client.HandshakeAsync(CreateHandshake("disconnect-me"), AuthenticatedCall());

        var response = await _client.DisconnectAsync(
            new DisconnectRequest { ClientInstanceId = "disconnect-me" },
            AuthenticatedCall());

        Assert.True(response.Removed);
        Assert.Empty(_registry.GetAll());
    }

    [Fact]
    public async Task HealthRequiresAuthentication()
    {
        var exception = await Assert.ThrowsAsync<RpcException>(async () =>
            await _client.GetHealthAsync(new HealthRequest()));

        Assert.Equal(StatusCode.Unauthenticated, exception.StatusCode);
    }

    private static HandshakeRequest CreateHandshake(string instanceId) => new()
    {
        ProtocolVersion = "1",
        ClientInstanceId = instanceId,
        MinecraftVersion = "1.21.11",
        LoaderId = "fabric",
        LoaderVersion = "test-loader"
    };

    private static CallOptions AuthenticatedCall(string token = Token)
    {
        var headers = new Metadata { { TokenHeader, token } };
        return new CallOptions(headers: headers);
    }
}
