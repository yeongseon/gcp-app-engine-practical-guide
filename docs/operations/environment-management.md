# Environment Management

Environment management in App Engine means controlling runtime configuration consistently across services, versions, and environments without turning `app.yaml` into an unreviewed dumping ground.

The primary assets are `app.yaml`, environment variables, and routing configuration such as `dispatch.yaml`.

## Configuration Surface

```mermaid
flowchart TB
    A[Configuration management] --> B[app.yaml]
    A --> C[Environment variables]
    A --> D[dispatch.yaml]
    A --> E[Per-service settings]
    A --> F[Secrets and service identity]
```

| Asset | Purpose |
|---|---|
| `app.yaml` | Defines runtime, scaling, handlers, env variables, service name, and platform behavior |
| Environment variables | Pass non-secret runtime configuration into the application |
| `dispatch.yaml` | Routes URL patterns to services |
| Service account settings | Determine what the workload can access |

## app.yaml as a Production Contract

Treat `app.yaml` as a reviewed production contract, not an ad hoc per-developer file.

It should express:

- runtime and environment choice
- service name
- scaling behavior
- network and inbound settings where applicable
- environment variables that are safe to expose as config

Example shape:

```yaml
service: $SERVICE_NAME
runtime: python312
entrypoint: gunicorn --bind :$PORT main:app

env_variables:
    APP_ENV: production
    FEATURE_FLAG_X: "false"

automatic_scaling:
    min_instances: 1
    max_instances: 10
```

## Environment Variables

Use environment variables for values that differ by environment or deployment target but are not secrets.

Good candidates:

- application mode
- feature flag defaults
- endpoint names or logical backend hosts
- queue or service identifiers

Avoid placing secrets directly in `app.yaml`. Prefer Secret Manager and workload identity patterns.

## Service-Specific Configuration

Not every service should inherit the same settings.

Examples of service-specific differences:

- a public API may require nonzero warm capacity
- an admin service may need tighter access rules
- a worker service may use basic scaling rather than automatic scaling
- a migration or maintenance service may have no public route at all

## dispatch.yaml and Routing Control

`dispatch.yaml` defines how incoming URL patterns map to services.

```mermaid
flowchart LR
    A[Incoming request path] --> B[dispatch.yaml rule]
    B --> C[Target service]
    C --> D[Version chosen by traffic settings]
```

This separation is useful because routing decisions live above the version level.

Use dispatch rules when:

- you want `/api/*` and `/admin/*` to go to different services
- you need a clean service boundary for ownership or scaling reasons
- you want to avoid overloading the `default` service with unrelated roles

## Promotion and Configuration Drift

Configuration drift often appears when teams modify `app.yaml` or environment values in inconsistent ways across services and environments.

Reduce drift by:

- keeping config in source control
- reviewing changes like code
- documenting why a service differs from the default baseline
- using predictable file structure for each reference app and service

## Operational Review Questions

- Which settings are common baseline versus service-specific exceptions?
- Are any secrets still stored directly as environment variables?
- Does `dispatch.yaml` still reflect the intended ownership and routing model?
- Can operators explain why each service has its current scaling and env settings?

## Common Mistakes

- copying one `app.yaml` across every service without workload-specific review
- storing secrets directly in source-controlled config
- using too many environment variables with unclear ownership
- letting `dispatch.yaml` grow without documentation or service boundaries
- combining routing changes and major version changes in one release without clear observability

!!! tip
    The most maintainable App Engine configuration is explicit, version-controlled, and intentionally different only where the workload requires it.

## Configuration Checklist

- `app.yaml` is source controlled and reviewed.
- Environment variables contain configuration, not secrets.
- Routing rules in `dispatch.yaml` reflect current service ownership.
- Service-specific exceptions are documented.
- Operators can tie runtime behavior back to configuration files quickly.

## See Also

- [Security Operations](./security-operations.md)
- [Version Management](./version-management.md)
- [Cron and Task Queues](./cron-and-task-queues.md)
- [Reference: Environment Variables](../reference/environment-variables.md)
- [Reference: gcloud CLI Cheatsheet](../reference/gcloud-cli-cheatsheet.md)

## Sources

- [App Engine app.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/app-yaml)
- [App Engine dispatch.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/dispatch-yaml)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
