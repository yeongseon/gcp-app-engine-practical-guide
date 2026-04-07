# App Engine Diagnostics

App Engine diagnostics combine control-plane checks, runtime evidence, configuration review, and version-aware observability.

The fastest diagnosis usually comes from moving in a fixed order: identify the affected service and version, inspect recent changes, gather logs and metrics, then validate configuration and dependencies.

## Diagnostic Flow

```mermaid
flowchart TD
    A[Incident or anomaly] --> B[Identify service and version]
    B --> C[Check recent deploy traffic config]
    C --> D[Check metrics and uptime]
    D --> E[Inspect logs and traces]
    E --> F[Review config and dependencies]
    F --> G[Rollback, fix, or tune]
```

## Primary Diagnostic Tools

| Tool | Best use |
|---|---|
| `gcloud app versions list` | Identify stable, canary, and rollback versions |
| `gcloud app versions describe` | Review version details and deployment metadata |
| `gcloud app logs read` | Gather runtime evidence quickly |
| Cloud Monitoring dashboards | Confirm impact and scope |
| Cloud Logging queries | Isolate errors by service or version |
| Cloud Trace | Explain slow requests and backend waits |

## Fast Command Set

List versions:

```bash
gcloud app versions list \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Describe one version:

```bash
gcloud app versions describe $VERSION_ID \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Read recent logs:

```bash
gcloud app logs read \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME \
    --version=$VERSION_ID \
    --limit=100
```

## Diagnostic Questions by Area

### Release and traffic

- Which version is receiving traffic now?
- Was traffic split changed recently?
- Is the stable rollback target still available?

### Runtime startup

- Did the version start cleanly?
- Did the entrypoint, dependency install, or port binding change?
- Are startup failures isolated to one runtime or environment?

### Scaling and capacity

- Did instance count change before latency increased?
- Are cold starts now visible to users?
- Is a backend or quota ceiling causing scale-out failures?

### Configuration and identity

- Did `app.yaml` change?
- Were environment variables added, removed, or renamed?
- Did the service account permissions change?

## Minimal Evidence Pack

```mermaid
flowchart LR
    A[Service name] --> B[Version ID]
    B --> C[Time of change]
    C --> D[Key metric screenshot]
    D --> E[Relevant logs]
    E --> F[Current config diff]
```

Collect these before deciding on rollback or deep debugging:

- affected service name
- affected version ID
- timestamp of the suspected change
- one or more representative failing requests or tasks
- logs filtered to the affected version
- current traffic allocation

## When to Roll Back First

Prefer rollback before deep root-cause work when:

- the issue began immediately after traffic moved to a new version
- error rates are rising quickly
- the previous stable version is known-good and still deployable as a traffic target
- continuing exposure adds user impact faster than investigation can conclude

## Common Diagnostic Mistakes

- investigating at project-wide scope without narrowing to service and version
- collecting logs with no time window around the change event
- overlooking `dispatch.yaml` or environment variable changes
- spending too long debugging when rollback is safe and available
- assuming a managed platform means the problem cannot be configuration-driven

!!! tip
    App Engine diagnostics are fastest when every observation is anchored to one service, one version, and one change window. That framing removes most noise.

## Diagnostic Checklist

- Affected service and version are identified.
- Recent deploy, config, or traffic changes are known.
- Metrics, logs, and traces are scoped tightly.
- Rollback path is evaluated early.
- Configuration and service identity are reviewed before closing the incident.

## See Also

- [gcloud CLI Cheatsheet](./gcloud-cli-cheatsheet.md)
- [Cloud Logging Queries](./cloud-logging-queries.md)
- [Troubleshooting](./troubleshooting.md)
- [Operations: Monitoring](../operations/monitoring.md)
- [Operations: Traffic Splitting](../operations/traffic-splitting.md)

## Sources

- [App Engine monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [gcloud app reference](https://cloud.google.com/sdk/gcloud/reference/app)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
