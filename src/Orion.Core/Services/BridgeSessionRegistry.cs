using System.Collections.Concurrent;

namespace Orion.Core.Services;

public sealed record BridgeInstance(
    string InstanceId,
    string MinecraftVersion,
    string LoaderId,
    string LoaderVersion,
    DateTimeOffset ConnectedAt);

public sealed class BridgeSessionRegistry
{
    private readonly ConcurrentDictionary<string, BridgeInstance> _instances = new();

    public bool TryRegister(BridgeInstance instance) =>
        _instances.TryAdd(instance.InstanceId, instance);

    public IReadOnlyCollection<BridgeInstance> GetAll() =>
        _instances.Values.ToArray();

    public bool Remove(string instanceId) =>
        _instances.TryRemove(instanceId, out _);
}
