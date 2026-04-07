# .NET Tutorial 2: First Deploy

App Engine .NET deployments in this guide target the Flexible environment, so the first deploy should confirm container startup, health checks, and service routing in addition to the build itself.

## Workflow Overview

```mermaid
flowchart LR
A[dotnet publish or docker build context] --> B[gcloud app deploy]
B --> C[Flexible version starts on VM-backed instance]
C --> D[Inspect logs and health]
D --> E[Promote or split traffic]
```


## Deployment Baseline

A typical first deployment command is:

```bash
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

Keep the version explicit from day one so rollback remains easy and operational history stays readable.



## What Flexible Changes

Compared with a more managed runtime, Flexible introduces stronger emphasis on:

- Docker image or runtime startup behavior
- health checks and readiness timing
- VM-backed scaling profile
- container filesystem and OS packaging assumptions



## Post-Deploy Validation

- Confirm the new version reaches healthy state.
- Read startup logs for dependency, port, or config failures.
- Hit the version-specific URL or a smoke-test endpoint.
- Keep the previous stable version available.

Example inspection command:

```bash
gcloud app versions describe $VERSION_ID                 --service=$SERVICE_NAME                 --project=$PROJECT_ID
```



## Common Mistakes

- assuming a local `dotnet run` success guarantees container startup success
- promoting immediately without health evidence
- letting version IDs default to opaque values
- mixing risky infrastructure changes into the first deploy

!!! tip
    For Flexible services, the first deploy is really a startup-contract test.
    If the service cannot boot cleanly under App Engine's health and routing model, fix that before adding more platform integrations.



## First Deploy Exit Criteria

- The deployed version becomes healthy without manual intervention.
- Logs show clear startup milestones and no hidden configuration failures.
- A smoke test confirms request handling on the deployed version.
- The previous stable version remains available as a rollback target.

## See Also

- [.NET Guide Index](./index.md)
- [Local Run](./01-local-run.md)
- [Logging and Monitoring](./04-logging-monitoring.md)
- [CI/CD](./06-ci-cd.md)
- [Platform: Services and Versions](../../platform/services-and-versions.md)

## Sources

- [Deploying .NET apps to App Engine Flexible](https://cloud.google.com/dotnet/docs/getting-started/hosting-on-appengine)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Splitting traffic](https://cloud.google.com/appengine/docs/splitting-traffic)
