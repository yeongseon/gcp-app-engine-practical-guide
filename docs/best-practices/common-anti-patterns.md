# Common Anti-Patterns

App Engine incidents are often caused less by exotic platform bugs than by a small set of repeatable design mistakes.

This page collects the anti-patterns that most often create avoidable latency, deployment, scaling, and reliability problems.

## Anti-Pattern Overview

```mermaid
flowchart TB
    A[Anti-patterns] --> B[Local filesystem reliance]
    A --> C[Long-running synchronous requests]
    A --> D[Ignoring warmup and startup cost]
    A --> E[Over-provisioning]
    A --> F[Security shortcuts]
```

## Relying on Local File System State

Treating the local file system as durable application state is one of the most common App Engine design errors.

Why it fails:

- instances are replaceable
- instances do not provide durable shared state
- scaling and redeployments break assumptions about local persistence

Better patterns:

- Cloud Storage for objects
- Cloud SQL or other databases for durable records
- Memorystore or other managed caches for externalized transient state where appropriate

## Long-Running Requests

```mermaid
flowchart LR
    A[User request] --> B[Heavy synchronous work]
    B --> C[Deadline pressure]
    C --> D[Timeouts, retries, and cascading load]
```

App Engine is best used for bounded request work.

Long-running synchronous requests cause:

- timeout risk
- worse user experience
- retry amplification
- poor autoscaling behavior under load

Move long or asynchronous work to more appropriate services and keep request handlers focused.

## Ignoring Warmup and Startup Costs

Some teams deploy successfully and only then discover that startup is too slow for real traffic.

Symptoms:

- acceptable average latency but bad first-request latency
- rollout regressions under traffic bursts
- autoscaling that appears too slow

Better pattern:

- measure startup explicitly
- reduce initialization on the request path
- keep warm capacity where justified
- use warmup support intentionally when available

## Over-Provisioning to Hide Application Problems

Using large instances or too many warm instances can hide real inefficiencies.

It may reduce symptoms temporarily, but it often creates:

- unnecessary steady-state cost
- slower detection of startup inefficiency
- brittle dependency patterns that only work with excess capacity

The goal is not minimum capacity at all costs, but justified capacity.

## Security Shortcuts

Common examples:

- one broad service account for every service
- secrets stored in code or flat config files
- internal admin surfaces exposed publicly “for now”

These shortcuts often survive longer than expected and become hard-to-remove production debt.

## Monolithic Service Thinking

Putting every workload into one service often creates conflicting operational needs:

- one scaling profile for unlike traffic
- one exposure model for public and private paths
- one release cadence for unrelated changes

Use separate services when workload behavior or risk profile genuinely differs.

## Anti-Pattern Review Table

| Anti-pattern | Why it hurts | Better pattern |
|---|---|---|
| Local disk for durable state | Breaks on replacement and scale events | Externalize state to managed services |
| Long synchronous requests | Creates deadline and retry risk | Keep requests bounded; offload background work |
| Ignoring cold starts | Causes burst latency and poor first-request experience | Tune startup, warmup, and min instances |
| Over-provisioning blindly | Increases cost and hides inefficiency | Measure and justify scaling choices |
| Broad security shortcuts | Increases blast radius | Use least privilege, IAP, and Secret Manager |

## How to Use This Page

Review these anti-patterns when:

- designing a new service
- investigating latency under burst traffic
- planning a migration from another PaaS
- reviewing production readiness

!!! warning
    Anti-patterns are dangerous because they often work at low traffic and fail only when production pressure arrives.
    That delayed feedback makes them look safe until they are expensive.

## See Also

- [Best Practices Index](./index.md)
- [Best Practices: Production Baseline](./production-baseline.md)
- [Best Practices: Scaling](./scaling.md)
- [Best Practices: Reliability](./reliability.md)
- [Platform: Standard vs Flexible](../platform/standard-vs-flexible.md)

## Sources

- [App Engine best practices](https://cloud.google.com/appengine/docs/standard/best-practices)
- [Warmup requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [App Engine overview](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
