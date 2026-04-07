# .NET Reference App

Minimal ASP.NET Core application for Google App Engine Flexible with a custom runtime Dockerfile.

## Files

- `app.yaml` — App Engine Flexible custom runtime configuration
- `Dockerfile` — container build for App Engine Flexible
- `Program.cs` — ASP.NET Core minimal API endpoints
- `AppEngineDotnetReference.csproj` — .NET project definition

## Local Run

```bash
dotnet run
```

## Deploy

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

## Endpoints

- `/` — service metadata response
- `/healthz` — health check response
