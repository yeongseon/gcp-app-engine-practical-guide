# .NET Language Guide

Use this track to move from a local developer workflow to a production-ready App Engine deployment for .NET.

This guide is intentionally opinionated: it favors deployment workflows, configuration boundaries, and operational patterns that match App Engine's service and version model.

## Guide Map

```mermaid
flowchart LR
A[Local development] --> B[Deploy first version]
B --> C[Runtime and config tuning]
C --> D[Observability]
D --> E[Automation and delivery]
E --> F[Production domain and SSL]
F --> G[Recipes for platform integrations]
```

## What This Guide Assumes

- You already created an App Engine application in `$REGION`.
- You deploy each service with explicit `--project=$PROJECT_ID` and, when needed, `--version=$VERSION_ID`.
- You keep secrets, storage, and asynchronous work in managed Google Cloud services rather than local disk or in-process background loops.
- You want examples that fit real production handoff, not only hello-world deployment.

## Environment and Runtime Notes

| Topic | Guidance |
|---|---|
| Runtime scope | .NET on App Engine means ASP.NET Core running in the Flexible environment, typically on .NET 6 or .NET 8. |
| Environment scope | Flexible only. There is no App Engine Standard runtime track for modern ASP.NET Core services in this guide. |
| Deployment artifact | Prefer repeatable build output plus `app.yaml`. |
| Operational model | Treat App Engine versions as release units and traffic shifting as a separate decision. |

## Recommended Study Order

1. [Start with local run](01-local-run.md)
2. [Start with first deploy](02-first-deploy.md)
3. [Configuration](03-configuration.md)
4. [Logging and monitoring](04-logging-monitoring.md)
5. [Infrastructure as code](05-infrastructure-as-code.md)
6. [CI/CD](06-ci-cd.md)
7. [Custom domain and SSL](07-custom-domain-ssl.md)
8. [Runtime reference](dotnet-runtime.md)
9. [Recipes index](recipes/index.md)

## Tutorial Outcomes

By the end of this guide you should be able to:

- package and run the service locally
- deploy intentionally with named versions
- separate application configuration from build-time defaults
- emit useful logs and traces to Google Cloud observability tools
- automate delivery with Terraform, Cloud Build, or GitHub Actions
- integrate the service with core managed products such as Cloud SQL, Cloud Storage, Pub/Sub, and Secret Manager

## Recipes in This Track

| Recipe | Focus |
|---|---|
| [Cloud SQL](recipes/cloud-sql.md) | Npgsql connectivity and connection pooling |
| [Cloud Storage](recipes/cloud-storage.md) | Object upload and download from ASP.NET Core |
| [Secret Manager](recipes/secret-manager.md) | Configuration provider pattern for secrets |
| [Cloud Tasks](recipes/cloud-tasks.md) | Background HTTP task dispatch |
| [Pub/Sub](recipes/pub-sub.md) | Topic publishing and subscriber integration |
| [Memorystore for Redis](recipes/memorystore-redis.md) | Distributed caching with StackExchange.Redis |
| [Firestore](recipes/firestore.md) | Repository-style document access |
| [Cloud Logging](recipes/cloud-logging.md) | Structured logs via Microsoft.Extensions.Logging |
| [VPC Connector](recipes/vpc-connector.md) | Private egress from Flexible environment instances |
| [Docker Flexible](recipes/docker-flexible.md) | Custom Dockerfile deployment for Flexible environment |

## Production Checklist

- Store mutable data outside the instance filesystem.
- Use service-specific version IDs instead of anonymous deploys.
- Validate startup behavior before routing full traffic.
- Keep service account permissions narrow and workload-specific.
- Document which dependencies require private egress through a VPC connector.

!!! tip
    Read the runtime reference before changing startup commands or Docker settings.
    Most App Engine deployment issues come from confusing runtime build behavior with serving-time behavior.

## See Also

- [Language Guides Index](../index.md)
- [Platform: Standard vs Flexible](../../platform/standard-vs-flexible.md)
- [Platform: Services and Versions](../../platform/services-and-versions.md)
- [Best Practices: Deployment](../../best-practices/deployment.md)
- [Best Practices: Reliability](../../best-practices/reliability.md)

## Sources

- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
- [Deploying .NET apps to App Engine Flexible](https://cloud.google.com/dotnet/docs/getting-started/hosting-on-appengine)
- [Build custom runtimes for the Flexible environment](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
