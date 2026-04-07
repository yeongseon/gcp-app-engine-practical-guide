# Production Baseline

Every production App Engine service should start from a baseline that covers scaling, health, startup behavior, logging, and resource constraints.

The goal is not maximum complexity. The goal is to avoid preventable incidents caused by missing the platform settings that matter most under real traffic.

## Baseline Overview

```mermaid
flowchart TB
    A[Production baseline] --> B[Scaling settings]
    A --> C[Health and startup]
    A --> D[Resource limits]
    A --> E[Warm capacity]
    A --> F[Structured logging]
```

## Minimum Baseline Checklist

| Area | Baseline expectation |
|---|---|
| Scaling | Choose scaling mode intentionally; set minimum and maximum bounds where appropriate |
| Health | Expose reliable health endpoints or readiness behavior appropriate to runtime |
| Startup | Keep startup deterministic and measure startup cost |
| Warm capacity | Use min instances when latency goals justify it |
| Logging | Emit structured logs with request and error context |
| Resources | Choose instance class and memory characteristics intentionally |

## Scaling Parameters

For most user-facing services, start with automatic scaling and define at least:

- whether min instances should be nonzero
- whether max instances should protect a fragile downstream system
- what latency target or utilization posture is acceptable

This prevents two common failures:

- scale-to-zero latency surprises on critical paths
- uncontrolled scale-out into a backend that cannot absorb load

## Health Checks and Readiness Signals

The platform needs useful signals to replace unhealthy capacity and route requests safely.

Your baseline should include:

- a clear success path for healthy requests
- startup that fails fast when configuration is invalid
- logging that distinguishes startup failure from runtime failure

In Flexible environment, explicit health check behavior becomes even more important because runtime health influences how VM-backed capacity is handled.

## Resource Limits and Instance Sizing

Choose instance shape and limits based on observed application behavior, not optimism.

Look for:

- peak memory use during startup
- memory growth under concurrency
- CPU demand under normal and burst traffic
- time spent establishing backend connections

Too-small instances create unstable latency and restarts.
Too-large instances hide inefficiencies and increase cost.

## Warmup Handler and Startup Optimization

```mermaid
flowchart LR
    A[Cold instance] --> B[Startup]
    B --> C[Warmup or initialization]
    C --> D[Ready to serve]
```

If your environment and runtime path support warmup requests, add a lightweight warmup handler for expensive initialization that improves first-request behavior.

Baseline warmup rules:

- initialization must be idempotent
- warmup should reduce user-facing latency, not create more startup risk
- startup work should be measurable in logs

## Structured Logging

Structured logs make App Engine far easier to operate.

Minimum production logging should include:

- severity
- request or trace correlation where available
- service and version identity
- clear application error messages
- explicit startup and shutdown markers

Without structured logs, rollouts and incidents are much harder to diagnose under traffic splitting or multi-service deployments.

## Example Deployment Baseline Command

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

The command is simple. The production baseline lives in the runtime behavior and configuration behind it.

## Baseline Review Questions

Ask these before promoting a new service:

1. Does the service need warm instances to meet latency goals?
2. What prevents unlimited scale-out from overloading the backend?
3. How will operators tell the difference between startup failure and request failure?
4. Are logs structured enough to support rollback decisions?

## Recommended Default Posture

For many production web services:

- prefer automatic scaling
- use at least some warm capacity on critical traffic paths
- externalize all state and secrets
- emit structured logs from the start
- document expected cold-start and steady-state latency

## Common Baseline Gaps

- deploying with default scaling assumptions and no latency validation
- relying on raw text logs with inconsistent fields
- skipping warmup strategy for latency-sensitive services
- omitting backend protection through max instances or related controls

!!! tip
    “It deployed successfully” is not a production baseline.
    A baseline exists only when the service has intentional settings for startup, scale, health, and observability.

## See Also

- [Platform: Scaling](../platform/scaling.md)
- [Platform: Request Lifecycle](../platform/request-lifecycle.md)
- [Best Practices: Scaling](./scaling.md)
- [Best Practices: Reliability](./reliability.md)
- [Best Practices: Security](./security.md)

## Sources

- [App Engine best practices](https://cloud.google.com/appengine/docs/standard/best-practices)
- [Warmup requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [Writing structured logs](https://cloud.google.com/logging/docs/structured-logging)
