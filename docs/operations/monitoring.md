# Monitoring

Monitoring App Engine well means correlating service health across metrics, logs, traces, and synthetic checks instead of treating each tool as a separate island.

Cloud Monitoring shows fleet behavior, Cloud Logging shows event detail, Cloud Trace shows request path timing, and uptime checks validate user-facing availability from outside the platform.

## Observability Stack

```mermaid
flowchart TB
    A[App Engine service] --> B[Cloud Monitoring metrics]
    A --> C[Cloud Logging entries]
    A --> D[Cloud Trace spans]
    E[External uptime checks] --> F[Availability signal]
    B --> G[Dashboards and alerts]
    C --> G
    D --> G
    F --> G
```

## What to Monitor Every Day

| Layer | Primary question | Typical signal |
|---|---|---|
| Availability | Are users getting responses? | Uptime check, request success rate |
| Latency | Is the service slower than normal? | p95 and p99 latency |
| Errors | Are failures increasing? | HTTP 5xx, exception logs |
| Capacity | Is scaling behaving normally? | instance count, CPU, memory |
| Dependency health | Is a backend causing trouble? | trace spans, timeout logs, quota errors |

## Cloud Monitoring Metrics

Build dashboards that slice by service and version so rollout analysis is possible.

Recommended dashboard groups:

- request count and response code distribution
- p50, p95, p99 latency
- instance count and scaling trend
- CPU and memory where available
- version-level comparison during canaries

Alerting examples:

- sustained increase in HTTP 5xx
- p95 latency beyond SLO threshold
- instance growth without traffic growth
- uptime check failures from multiple regions

## Cloud Logging

Cloud Logging is where operators confirm what actually happened.

Use logs to answer:

- did the new version start correctly?
- are exceptions tied to one version only?
- did a secret, database, or external API call begin failing?
- are task handlers and cron handlers behaving differently from normal requests?

Strong logging habits:

- include severity accurately
- structure logs with fields like service, version, route, request ID
- avoid burying errors inside plain-text info logs
- keep deployment and startup logs easy to recognize

## Cloud Trace

Trace is most valuable when latency has increased but metrics alone do not show why.

Use Trace to inspect:

- slow request spans
- time spent in application code versus backend calls
- latency differences between stable and canary versions
- whether queue or cron handlers spend most of their time waiting on a dependency

## Uptime Checks

```mermaid
flowchart LR
    A[User path or health endpoint] --> B[Uptime check]
    B --> C[Alert policy]
    C --> D[Operator response]
```

Uptime checks are most useful when they test something close to a real user path, not just a shallow “process is alive” endpoint.

Good targets include:

- `/healthz` if it validates required dependencies
- a lightweight public route for primary user experience
- a service-specific endpoint for high-value services

## Version-Aware Monitoring During Rollouts

During traffic splitting, operators need side-by-side evidence.

Compare stable and canary versions for:

- request volume
- 4xx and 5xx distribution
- latency percentiles
- startup and warmup logs
- trace profiles

If dashboards are not version-aware, canary analysis becomes guesswork.

## Suggested Incident Triage Flow

```mermaid
flowchart TD
    A[Alert fires] --> B[Check uptime and global metrics]
    B --> C[Check service and version dashboards]
    C --> D[Inspect logs for errors or startup changes]
    D --> E[Use Trace for slow requests]
    E --> F[Decide rollback tuning or dependency fix]
```

## Minimal Dashboard Set

1. Service overview dashboard.
2. Version comparison dashboard.
3. Scaling and instance behavior dashboard.
4. Dependency error dashboard.
5. Cron and Cloud Tasks dashboard for asynchronous work.

## Common Mistakes

- monitoring only aggregate application metrics with no service or version breakdown
- alerting on averages instead of latency percentiles
- using logs only after incidents instead of as part of rollout validation
- ignoring trace data when latency changes are dependency-driven
- configuring uptime checks that prove little about user-facing behavior

!!! tip
    Good App Engine monitoring answers both “is the service healthy?” and “which service version configuration caused the change?” The second question is what turns alerts into fast recovery.

## Monitoring Checklist

- Dashboards can filter by service and version.
- Alerts cover availability, latency, and errors.
- Logging is structured enough to isolate rollout failures.
- Trace is enabled and reviewed for slow paths.
- Uptime checks cover meaningful user or service paths.

## See Also

- [Traffic Splitting](./traffic-splitting.md)
- [Scaling Configuration](./scaling-configuration.md)
- [Security Operations](./security-operations.md)
- [Reference: Cloud Logging Queries](../reference/cloud-logging-queries.md)
- [Reference: App Engine Diagnostics](../reference/app-engine-diagnostics.md)

## Sources

- [App Engine monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [Cloud Monitoring documentation](https://cloud.google.com/monitoring/docs)
- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
- [Uptime checks](https://cloud.google.com/monitoring/uptime-checks)
