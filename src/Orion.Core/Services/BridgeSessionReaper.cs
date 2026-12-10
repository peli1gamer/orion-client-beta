namespace Orion.Core.Services;

/// <summary>
/// Removes bridge registrations that stopped sending heartbeats.
/// </summary>
public sealed class BridgeSessionReaper : BackgroundService
{
    public static readonly TimeSpan SessionTimeout = TimeSpan.FromSeconds(45);
    private static readonly TimeSpan SweepInterval = TimeSpan.FromSeconds(5);

    private readonly BridgeSessionRegistry _registry;
    private readonly ILogger<BridgeSessionReaper> _logger;

    public BridgeSessionReaper(
        BridgeSessionRegistry registry,
        ILogger<BridgeSessionReaper> logger)
    {
        _registry = registry;
        _logger = logger;
    }

    protected override async Task ExecuteAsync(CancellationToken stoppingToken)
    {
        while (!stoppingToken.IsCancellationRequested)
        {
            var cutoff = DateTimeOffset.UtcNow - SessionTimeout;
            var removed = _registry.RemoveExpired(cutoff);

            if (removed > 0)
                _logger.LogInformation("Removed {Count} stale ORION bridge session(s).", removed);

            await Task.Delay(SweepInterval, stoppingToken);
        }
    }
}
