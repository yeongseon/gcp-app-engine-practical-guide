var builder = WebApplication.CreateBuilder(args);
var app = builder.Build();

Dictionary<string, string> Metadata() => new()
{
    ["project"] = Environment.GetEnvironmentVariable("GOOGLE_CLOUD_PROJECT") ?? "unknown",
    ["service"] = Environment.GetEnvironmentVariable("GAE_SERVICE") ?? "default",
    ["version"] = Environment.GetEnvironmentVariable("GAE_VERSION") ?? "unknown",
    ["instance"] = Environment.GetEnvironmentVariable("GAE_INSTANCE") ?? "unknown",
    ["environment"] = Environment.GetEnvironmentVariable("APP_ENV") ?? "development"
};

app.MapGet("/", () =>
{
    var response = Metadata();
    response["message"] = "Hello from the App Engine .NET reference app.";
    return Results.Json(response);
});

app.MapGet("/healthz", () =>
{
    var response = Metadata();
    response["status"] = "ok";
    return Results.Json(response);
});

app.Run();
