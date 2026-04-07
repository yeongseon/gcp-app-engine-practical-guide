# .NET Recipe: Docker Flexible

Use a custom Dockerfile when the ASP.NET Core service needs full control over the runtime image, native packages, or startup command in the Flexible environment.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Custom Docker image]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| File | Purpose |
|---|---|
| `Dockerfile` | Defines image and entrypoint |
| `app.yaml` | App Engine Flexible metadata |
| published output directory | Artifact copied into the runtime image |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```dockerfile
FROM mcr.microsoft.com/dotnet/aspnet:8.0
WORKDIR /app
COPY out/ ./
ENTRYPOINT ["dotnet", "MyService.dll"]
```

## Operational Checklist

- Keep images small and deterministic.
- Separate build and runtime stages if you need a multi-stage Docker build.
- Do not hide environment-specific configuration inside the image.
- Verify container health and startup logs before promotion.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- `dotnet publish --configuration Release` output can be missing or stale when the Docker build copies the wrong publish directory into the runtime image.
- Choosing an incompatible runtime image can fail only in production when native dependencies, ASP.NET Core version, or architecture do not match the published app.
- Kestrel can start but remain unreachable if the container ignores the App Engine port and does not bind to `$PORT` on `0.0.0.0`.
- Startup commands hidden in the image can drift from local development and make troubleshooting harder after a deployment rollback.

## Validation Steps

- Build the image from a clean publish step and confirm the runtime container contains the expected `.dll` output from `dotnet publish --configuration Release`.
- Deploy a fresh `$VERSION_ID` and verify container startup logs show Kestrel listening on the injected `$PORT` value.
- Hit the health or root endpoint after deployment and confirm the custom image serves traffic without `502` or crash loop behavior.
- Review the final image tag and base image version so the deployed container matches the targeted .NET runtime exactly.


## Design Notes

- Separate build and runtime responsibilities clearly so the Dockerfile consumes published artifacts rather than rebuilding hidden state inside the final image.
- Pin the runtime image family intentionally and update it alongside the application's target framework instead of relying on an implicit latest tag.
- Make Kestrel port binding explicit in code or configuration so App Engine networking requirements are obvious during reviews.
- Keep container startup logs minimal but specific about framework version, bound port, and content root so image issues are diagnosable quickly.

## See Also

- [.NET Recipes Index](./index.md)
- [.NET Runtime Reference](../dotnet-runtime.md)
- [First Deploy](../02-first-deploy.md)
- [Platform: Standard vs Flexible](../../../platform/standard-vs-flexible.md)
- [Best Practices: Deployment](../../../best-practices/deployment.md)

## Sources

- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
