using Orion.Core.Services;

var builder = WebApplication.CreateBuilder(args);

var sessionToken = Environment.GetEnvironmentVariable("ORION_SESSION_TOKEN");
if (string.IsNullOrWhiteSpace(sessionToken) || sessionToken.Length < 32)
{
    throw new InvalidOperationException(
        "Set ORION_SESSION_TOKEN to a random secret of at least 32 characters before starting ORION.");
}

builder.WebHost.ConfigureKestrel(options =>
{
    options.ListenLocalhost(50051, listen =>
    {
        listen.Protocols = Microsoft.AspNetCore.Server.Kestrel.Core.HttpProtocols.Http2;
    });
});

builder.Services.AddGrpc(options =>
{
    options.MaxReceiveMessageSize = 1024 * 1024;
    options.MaxSendMessageSize = 1024 * 1024;
});

builder.Services.AddSingleton(new BridgeSessionRegistry());
builder.Services.AddSingleton(new SessionAuthenticator(sessionToken));
builder.Services.AddSingleton<BridgeControlService>();
builder.Services.AddSingleton(sp => sp.GetRequiredService<BridgeControlService>());

var app = builder.Build();
app.MapGrpcService<BridgeControlService>();
app.MapGet("/", () => Results.Text("ORION Core is running. gRPC endpoint: localhost:50051"));

app.Lifetime.ApplicationStarted.Register(() =>
    app.Logger.LogInformation("ORION Core listening on 127.0.0.1:50051"));

await app.RunAsync();
