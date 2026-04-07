# Service Limits

App Engine limits and quotas are design constraints. They shape architecture, scaling policy, request handling, and migration planning long before they show up in incident tickets.

This page is a practical reference for the categories teams usually need to review during design or troubleshooting.

## Limit Categories

```mermaid
flowchart TB
    A[Service limits] --> B[Project and application quotas]
    A --> C[Request and response limits]
    A --> D[Instance and scaling limits]
    A --> E[Deployment and version limits]
    A --> F[Related product quotas]
```

## What to Review First

| Category | Why it matters |
|---|---|
| Request handling limits | Affects upload size, response behavior, and synchronous API design |
| Instance and scaling limits | Affects burst handling and backend protection |
| Version and service inventory | Affects release hygiene and lifecycle practices |
| Project quotas | Affects multi-service and high-volume production architectures |

## Practical Limit Areas

### Request and response shape

Review official App Engine request and response constraints when designing:

- large upload flows
- long-running synchronous handlers
- oversized payloads between services
- browser routes that should be moved to object storage or background processing

### Scaling and instance capacity

Review limits and quotas when:

- a service is expected to burst quickly
- Cloud SQL or another backend has connection ceilings
- you want to cap scale-out intentionally for cost or safety
- a worker pool may overwhelm downstream APIs

### Services and versions

Inventory growth becomes a practical limit when teams create versions frequently but never clean them up.

Operationally relevant questions:

- how many services does the application really need?
- how many active versions per service can operators manage clearly?
- are old versions consuming resources or creating confusion?

### Related product quotas

Many App Engine incidents are quota-adjacent rather than App Engine-only.

Common dependencies to review alongside App Engine:

- Cloud Tasks queue quotas
- Cloud Logging ingestion and retention behavior
- Secret Manager access rate limits
- Cloud SQL connection limits
- Serverless VPC Access throughput constraints

## Limit-Aware Design Patterns

```mermaid
flowchart LR
    A[Potential limit] --> B[Adjust architecture]
    B --> C[Use queueing or storage offload]
    B --> D[Cap scaling]
    B --> E[Split services]
    B --> F[Increase observability]
```

Good patterns include:

- using Cloud Storage for large object handling instead of oversized request bodies
- using Cloud Tasks for retryable background work instead of long synchronous requests
- setting `max_instances` when downstream quota is the true bottleneck
- separating services when scaling or routing behavior should differ

## Review Triggers

Check limits and quotas whenever you see:

- repeated 5xx errors during burst traffic
- deployment blocked by inventory sprawl
- tasks backing up or retrying excessively
- latency rising after capacity caps are reached
- costs climbing because architecture is fighting platform constraints

## Common Mistakes

- discovering a request-size or timeout limit only in production
- assuming App Engine can scale infinitely just because it is managed
- ignoring downstream product quotas while tuning App Engine alone
- using aggregate load tests that never exercise the real bottleneck

!!! tip
    The right way to read limits is as architecture guidance. If the platform limit makes a design feel fragile, the architecture usually needs adjustment before production traffic proves it.

## Quick Review Checklist

- Request size and duration assumptions match official guidance.
- Scaling policy considers backend and quota ceilings.
- Version inventory is cleaned up routinely.
- Dependent product quotas are reviewed with App Engine changes.
- Large or slow work is offloaded appropriately.

## See Also

- [Operations: Scaling Configuration](../operations/scaling-configuration.md)
- [Operations: Cost Optimization](../operations/cost-optimization.md)
- [Operations: Cron and Task Queues](../operations/cron-and-task-queues.md)
- [Troubleshooting](./troubleshooting.md)
- [App Engine Diagnostics](./app-engine-diagnostics.md)

## Sources

- [App Engine quotas and limits](https://cloud.google.com/appengine/docs/quotas)
- [App Engine Standard environment overview](https://cloud.google.com/appengine/docs/standard)
- [App Engine Flexible environment overview](https://cloud.google.com/appengine/docs/flexible)
- [Cloud Tasks quotas](https://cloud.google.com/tasks/docs/quotas)
