namespace Orion.Core;

internal static class Program
{
    private static async Task<int> Main(string[] args)
    {
        Console.WriteLine("ORION control core — foundation build");
        Console.WriteLine("Bridge transport is not wired up yet.");

        using var shutdown = new CancellationTokenSource();
        Console.CancelKeyPress += (_, eventArgs) =>
        {
            eventArgs.Cancel = true;
            shutdown.Cancel();
        };

        try
        {
            await RunAsync(shutdown.Token);
            return 0;
        }
        catch (OperationCanceledException)
        {
            Console.WriteLine("Shutdown requested.");
            return 0;
        }
    }

    private static async Task RunAsync(CancellationToken cancellationToken)
    {
        Console.WriteLine("Core initialized. Press Ctrl+C to exit.");
        await Task.Delay(Timeout.InfiniteTimeSpan, cancellationToken);
    }
}
