using Orion.Core.Services;
using Xunit;

namespace Orion.Core.Tests;

public sealed class BridgeSessionRegistryTests
{
    [Fact]
    public void RegisterRejectsDuplicateInstanceIds()
    {
        var registry = new BridgeSessionRegistry();
        var now = DateTimeOffset.UtcNow;

        Assert.True(registry.TryRegister(CreateInstance("one", now)));
        Assert.False(registry.TryRegister(CreateInstance("one", now.AddSeconds(1))));
        Assert.Single(registry.GetAll());
    }

    [Fact]
    public void HeartbeatUpdatesLastSeenForRegisteredInstance()
    {
        var registry = new BridgeSessionRegistry();
        var connectedAt = DateTimeOffset.UtcNow;
        var heartbeatAt = connectedAt.AddSeconds(10);
        registry.TryRegister(CreateInstance("one", connectedAt));

        Assert.True(registry.TryHeartbeat("one", heartbeatAt, out var updated));
        Assert.NotNull(updated);
        Assert.Equal(connectedAt, updated!.ConnectedAt);
        Assert.Equal(heartbeatAt, updated.LastSeenAt);
    }

    [Fact]
    public void HeartbeatRejectsUnknownInstance()
    {
        var registry = new BridgeSessionRegistry();

        Assert.False(registry.TryHeartbeat("missing", DateTimeOffset.UtcNow, out var updated));
        Assert.Null(updated);
    }

    [Fact]
    public void ExpiryRemovesOnlySessionsOlderThanCutoff()
    {
        var registry = new BridgeSessionRegistry();
        var now = DateTimeOffset.UtcNow;
        registry.TryRegister(CreateInstance("stale", now.AddMinutes(-2)));
        registry.TryRegister(CreateInstance("active", now));

        var removed = registry.RemoveExpired(now.AddMinutes(-1));

        Assert.Equal(1, removed);
        Assert.Single(registry.GetAll());
        Assert.Equal("active", registry.GetAll().Single().InstanceId);
    }

    [Fact]
    public void HeartbeatPreventsSessionExpiry()
    {
        var registry = new BridgeSessionRegistry();
        var now = DateTimeOffset.UtcNow;
        registry.TryRegister(CreateInstance("active", now.AddMinutes(-2)));
        registry.TryHeartbeat("active", now, out _);

        Assert.Equal(0, registry.RemoveExpired(now.AddMinutes(-1)));
        Assert.Single(registry.GetAll());
    }

    [Fact]
    public void DisconnectRemovesInstance()
    {
        var registry = new BridgeSessionRegistry();
        registry.TryRegister(CreateInstance("one", DateTimeOffset.UtcNow));

        Assert.True(registry.Remove("one"));
        Assert.False(registry.Remove("one"));
        Assert.Empty(registry.GetAll());
    }

    private static BridgeInstance CreateInstance(string id, DateTimeOffset timestamp) =>
        new(id, "1.21.11", "fabric", "test", timestamp, timestamp);
}
