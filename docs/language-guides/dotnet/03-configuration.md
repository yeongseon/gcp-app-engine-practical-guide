# .NET Tutorial 3: Configuration

Configuration for App Engine Flexible should make three boundaries obvious: what the container needs to start, what the ASP.NET Core app needs to run, and what the environment is allowed to access.

## Workflow Overview

```mermaid
flowchart TD
A[app.yaml Flexible settings] --> B[Environment variables]
B --> C[ASP.NET Core configuration binding]
C --> D[Secrets and external services]
D --> E[Startup validation]
```


## `app.yaml` in Flexible

`app.yaml` is the deployment contract for the Flexible environment.

Typical concerns:

- `runtime: custom` or runtime family selection depending on the chosen deployment path
- service name
- environment variables
- instance class and scaling settings
- VPC connector or network-related settings



## Aligning with ASP.NET Core Configuration

Use App Engine to provide environment-level values, then let the normal ASP.NET Core configuration pipeline consume them.

Good split of responsibility:

| Layer | Responsibility |
|---|---|
| `appsettings.json` | baseline application defaults |
| environment variables | deployment-specific values |
| Secret Manager | sensitive values |
| `app.yaml` | App Engine runtime metadata |



## Example Shape

```yaml
env: flex
service: $SERVICE_NAME
runtime: custom
env_variables:
  ASPNETCORE_ENVIRONMENT: Production
  GOOGLE_CLOUD_PROJECT: $PROJECT_ID
```

Keep secrets out of this file unless you are referencing them indirectly through a safer runtime mechanism.



## Review Checklist

- Container startup command matches the published artifact.
- The application binds the port expected by the environment.
- Scaling settings are intentional.
- Private dependencies have matching VPC and firewall design.

!!! note
    A clean configuration model is what makes rollback practical.
    If operators cannot tell whether a failure belongs to Docker, ASP.NET Core, or App Engine settings, incident response slows down immediately.


## See Also

- [.NET Guide Index](./index.md)
- [Local Run](./01-local-run.md)
- [.NET Runtime Reference](./dotnet-runtime.md)
- [Secret Manager Recipe](./recipes/secret-manager.md)
- [Platform: Networking](../../platform/networking.md)

## Sources

- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
