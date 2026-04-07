# .NET Runtime Reference

Use this page when you need to choose between .NET 6 and .NET 8, decide whether to rely on a runtime image or custom Dockerfile, and understand what App Engine Flexible expects from the application process.

## Workflow Overview

```mermaid
flowchart TD
A[Need ASP.NET Core on App Engine] --> B[Flexible environment]
B --> C{Runtime packaging choice}
C -->|Managed base image path| D[Standardized startup contract]
C -->|Custom Dockerfile| E[More control, more responsibility]
D --> F[Deploy and validate health]
E --> F
```


## Supported Runtime Direction

| Version | Guidance |
|---|---|
| .NET 6 | Common legacy baseline; evaluate support timelines carefully |
| .NET 8 | Recommended current direction for new services when your dependencies support it |

Keep the runtime version aligned with your base image, SDK version in CI, and local developer tooling.



## Dockerfile Considerations

A Dockerfile becomes part of the runtime contract in Flexible.

Good baseline pattern:

```dockerfile
FROM mcr.microsoft.com/dotnet/aspnet:8.0
WORKDIR /app
COPY out/ ./
ENTRYPOINT ["dotnet", "MyService.dll"]
```

Keep the image minimal and deterministic.



## Startup and Health Expectations

- The app must bind the expected port.
- Startup should not block indefinitely on unavailable dependencies.
- Health probes should return quickly and consistently.
- Logging should make startup phase failures obvious.



## When to Choose a Custom Dockerfile

Use a custom Dockerfile when you need:

- native OS packages
- non-default startup commands
- tighter control of runtime image composition
- additional tooling in the container for a justified operational reason

!!! tip
    Choose the simplest runtime path that satisfies the workload.
    Every extra container customization increases your startup and troubleshooting surface area.


## See Also

- [.NET Guide Index](./index.md)
- [Configuration](./03-configuration.md)
- [Docker Flexible Recipe](./recipes/docker-flexible.md)
- [Platform: Standard vs Flexible](../../platform/standard-vs-flexible.md)
- [Best Practices: Reliability](../../best-practices/reliability.md)

## Sources

- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
