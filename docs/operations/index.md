# Operations

This section focuses on day-2 App Engine work: controlled rollout, version hygiene, scaling tuning, monitoring, security enforcement, and platform change management.

Production App Engine operations are mostly about making explicit decisions around services, versions, traffic, configuration, and observability rather than treating `gcloud app deploy` as the entire operating model.

## What This Section Covers

```mermaid
flowchart TB
    A[Operations] --> B[Traffic Splitting]
    A --> C[Version Management]
    A --> D[Scaling Configuration]
    A --> E[Monitoring]
    A --> F[Cost Optimization]
    A --> G[Environment Management]
    A --> H[Security Operations]
    A --> I[Updates and Migration]
    A --> J[Cron and Task Queues]
```

| Page | Why it matters |
|---|---|
| [Traffic Splitting](./traffic-splitting.md) | Controls canary rollout, rollback, and progressive exposure |
| [Version Management](./version-management.md) | Keeps release inventory understandable and recoverable |
| [Scaling Configuration](./scaling-configuration.md) | Balances latency, resilience, and spend |
| [Monitoring](./monitoring.md) | Connects metrics, logs, traces, and checks into one feedback loop |
| [Cost Optimization](./cost-optimization.md) | Prevents idle waste and cost surprises |
| [Environment Management](./environment-management.md) | Standardizes `app.yaml`, environment variables, and routing rules |
| [Security Operations](./security-operations.md) | Turns IAM, IAP, and network controls into recurring checks |
| [Updates and Migration](./updates-and-migration.md) | Plans runtime upgrades and environment moves without chaos |
| [Cron and Task Queues](./cron-and-task-queues.md) | Operates scheduled and asynchronous workloads safely |

## Suggested Reading Order

```mermaid
flowchart LR
    A[Version model] --> B[Traffic control]
    B --> C[Scaling]
    C --> D[Monitoring]
    D --> E[Cost and security]
    E --> F[Updates and async work]
```

Recommended order:

1. [Version Management](./version-management.md)
2. [Traffic Splitting](./traffic-splitting.md)
3. [Scaling Configuration](./scaling-configuration.md)
4. [Monitoring](./monitoring.md)
5. [Cost Optimization](./cost-optimization.md)
6. [Environment Management](./environment-management.md)
7. [Security Operations](./security-operations.md)
8. [Updates and Migration](./updates-and-migration.md)
9. [Cron and Task Queues](./cron-and-task-queues.md)

## Operating Questions This Section Answers

- How should a new version be introduced without sending all users to it immediately?
- When is a version safe to delete, and when must it remain available for rollback?
- Which scaling knobs should be tuned first when latency rises or cost drifts?
- What should operators watch in Cloud Monitoring, Cloud Logging, and Cloud Trace every day?
- How should scheduled and background work be separated from request-serving paths?

## Core Operational Principles

1. Separate deployment from promotion.
2. Keep at least one known-good rollback target during the confidence window.
3. Tune scaling using observed latency and backend saturation, not intuition.
4. Treat `app.yaml`, `dispatch.yaml`, `cron.yaml`, and queue configuration as reviewed production assets.
5. Use logging and metrics to validate changes before and after rollout.

## Typical Production Loop

| Phase | Primary action | Main evidence |
|---|---|---|
| Prepare | Build, configure, deploy a new version | Deployment logs, startup logs |
| Expose | Shift limited traffic | Error rate, latency, trace shape |
| Stabilize | Tune scaling and env settings | Instance count, queue depth, backend health |
| Protect | Review access and service identities | IAM policy, IAP status, firewall policy |
| Evolve | Upgrade runtimes and migrate patterns | Test results, version parity checks |

!!! tip
    The strongest App Engine operational habit is to treat versions, traffic, and configuration as separate levers.
    That separation is what makes canary rollout, fast rollback, and low-risk change management possible.

## See Also

- [Start Here: Overview](../start-here/overview.md)
- [Platform: Services and Versions](../platform/services-and-versions.md)
- [Platform: Scaling](../platform/scaling.md)
- [Best Practices: Deployment](../best-practices/deployment.md)
- [Best Practices: Reliability](../best-practices/reliability.md)

## Sources

- [App Engine managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [App Engine splitting traffic](https://cloud.google.com/appengine/docs/splitting-traffic)
- [App Engine scaling](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [App Engine observability overview](https://cloud.google.com/appengine/docs/monitoring)
