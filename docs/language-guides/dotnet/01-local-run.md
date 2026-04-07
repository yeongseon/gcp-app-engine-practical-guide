# .NET Tutorial 1: Local Run

For ASP.NET Core on App Engine Flexible, local development should look like a normal container-aware .NET workflow: build with the SDK, run with `dotnet run`, and keep platform-specific behavior separate until deployment.

## Workflow Overview

```mermaid
flowchart LR
A[ASP.NET Core code] --> B[dotnet restore and test]
B --> C[dotnet run]
C --> D[Local HTTP validation]
D --> E[Container or Flexible deploy validation]
```


## Recommended Local Loop

```bash
dotnet restore
dotnet test
dotnet run
```

This validates middleware, dependency injection, configuration binding, and request handling without introducing App Engine-specific variables too early.



## Local Configuration Strategy

Keep local and deployed configuration aligned, but not identical.

- Use `appsettings.json` for baseline defaults.
- Use `appsettings.Development.json` only for local overrides.
- Use environment variables for deployment-time settings.
- Use Secret Manager for sensitive values.



## What to Check Locally

- Startup completes without waiting on unavailable private network dependencies.
- Health endpoints return success quickly.
- Structured logging is visible in the console.
- Ports are configured through the ASP.NET Core hosting model rather than hardcoded assumptions.



## Why Local Success Is Not Enough

Flexible environment behavior adds real concerns that do not exist in local `dotnet run`:

- runtime service account identity
- VPC routing
- container startup timing
- instance health checks

!!! note
    Local run proves application behavior.
    App Engine deployment proves platform behavior.
    You need both before production traffic is safe.



## Local Run Exit Criteria

- The application starts with the same primary configuration keys you expect in production.
- A basic request path, health endpoint, and one dependency-backed path all work locally.
- Console logs are readable enough to reuse in Cloud Logging later.
- The team knows which behaviors still require a deployed validation.

## See Also

- [.NET Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Configuration](./03-configuration.md)
- [.NET Runtime Reference](./dotnet-runtime.md)
- [Platform: Standard vs Flexible](../../platform/standard-vs-flexible.md)

## Sources

- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
- [Deploying .NET apps to App Engine Flexible](https://cloud.google.com/dotnet/docs/getting-started/hosting-on-appengine)
