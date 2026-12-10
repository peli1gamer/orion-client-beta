using System.Collections.Concurrent;

namespace Orion.Core.Services;

public sealed record BridgeInstance(
    string InstanceId,
    string MinecraftVersion,
    string LoaderId,
    string LoaderVersion,
    DateTimeOffset ConnectedAt,
    DateTimeOffset LastSeenAt);

public sealed class BridgeSessionRegistry
{
    private readonly ConcurrentDictionary<string, BridgeInstance> _instances = new();

    public bool TryRegister(BridgeInstance instance) =>
        _instances.TryAdd(instance.InstanceId, instance);

    public bool TryHeartbeat(string instanceId, DateTimeOffset now, out BridgeInstance? updated)
    {
        while (_instances.TryGetValue(instanceId, out var current))
        {
            var next = current with { LastSeenAt = now };
            if (_instances.TryUpdate(instanceId, next, current))
            {
                updated = next;
                return true;
            }
        }

        updated = null;
        return false;
    }

    public bool TryGet(string instanceId, out BridgeInstance? instance) =>
        _instances.TryGetValue(instanceId, out instance);

    public IReadOnlyCollection<BridgeInstance> GetAll() =>
        _instances.Values.ToArray();

    public bool Remove(string instanceId) =>
        _instances.TryRemove(instanceId, out _);

    public int RemoveExpired(DateTimeOffset lastSeenBefore)
    {
        var removed = 0;
        var collection = (ICollection<KeyValuePair<string, BridgeInstance>>)_instances;

        foreach (var entry in _instances)
        {
            if (entry.Value.LastSeenAt < lastSeenBefore && collection.Remove(entry))
                removed++;
        }

        return removed;
    }
}
