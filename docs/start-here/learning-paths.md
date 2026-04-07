# Learning Paths

Use this page to choose a study order based on your experience level and your immediate goal.

App Engine is simple to deploy to, but production fluency depends on understanding traffic management, scaling, request behavior, networking boundaries, and security controls.

## Three Suggested Paths

```mermaid
flowchart TB
    A[Start] --> B{Experience level}
    B -->|Beginner| C[Beginner path]
    B -->|Intermediate| D[Intermediate path]
    B -->|Advanced| E[Advanced path]
    C --> F[First deploy and fundamentals]
    D --> G[Architecture and production patterns]
    E --> H[Operations, reliability, and troubleshooting]
```

| Path | Best for | Main outcome |
|---|---|---|
| Beginner | First exposure to App Engine or first serverless web platform | Understand core concepts and deploy safely |
| Intermediate | Developers migrating an existing app or comparing App Engine with another PaaS | Make sound environment, scaling, and networking decisions |
| Advanced | Platform engineers, SREs, and tech leads | Standardize secure production baselines and incident workflows |

## Beginner Path

Start here if terms such as **service**, **version**, **warmup**, **automatic scaling**, or **Serverless VPC Access** are still unfamiliar.

Recommended sequence:

1. [Overview](./overview.md)
2. [Platform Index](../platform/index.md)
3. [How App Engine Works](../platform/how-app-engine-works.md)
4. [Standard vs Flexible](../platform/standard-vs-flexible.md)
5. One language guide under `docs/language-guides/`
6. [Production Baseline](../best-practices/production-baseline.md)

What to focus on:

- The difference between an application, service, version, and instance.
- Why App Engine Standard and Flexible are not interchangeable.
- Why local disk should not be treated as durable storage.
- How `gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID` fits into deployment lifecycle.

Exit criteria for this path:

- You can explain where traffic enters App Engine.
- You know which environment your workload needs.
- You can read an `app.yaml` file and identify major operational settings.

## Intermediate Path

Use this if you already know web platform basics and need architecture guidance for real workloads.

```mermaid
flowchart LR
    A[Platform model] --> B[Request lifecycle]
    B --> C[Scaling]
    C --> D[Networking]
    D --> E[Services and versions]
    E --> F[Security model]
    F --> G[Deployment patterns]
```

Recommended sequence:

1. [How App Engine Works](../platform/how-app-engine-works.md)
2. [Request Lifecycle](../platform/request-lifecycle.md)
3. [Scaling](../platform/scaling.md)
4. [Networking](../platform/networking.md)
5. [Services and Versions](../platform/services-and-versions.md)
6. [Security Model](../platform/security-model.md)
7. [Deployment Best Practices](../best-practices/deployment.md)
8. [Scaling Best Practices](../best-practices/scaling.md)

What to focus on:

- Splitting a system into services rather than overusing one monolith service.
- Matching scaling configuration to latency and cost goals.
- Deciding when private egress through a VPC connector is necessary.
- Designing rollouts with traffic splitting and fast rollback.

Exit criteria for this path:

- You can explain the effect of min instances, max instances, and target utilization.
- You know how version promotion changes serving traffic.
- You understand the tradeoff between lower cold-start latency and higher always-on cost.

## Advanced Path

Use this if your primary goal is platform consistency, operational resilience, and governance.

Recommended sequence:

1. [Resource Relationships](../platform/resource-relationships.md)
2. [Security Model](../platform/security-model.md)
3. [Best Practices Index](../best-practices/index.md)
4. [Networking Best Practices](../best-practices/networking.md)
5. [Security Best Practices](../best-practices/security.md)
6. [Reliability Best Practices](../best-practices/reliability.md)
7. [Common Anti-Patterns](../best-practices/common-anti-patterns.md)
8. `docs/operations/` and `docs/troubleshooting/` as they are filled out

What to focus on:

- Project-level application placement and service ownership boundaries.
- IAM and service account minimization.
- Version lifecycle policy and rollback safety.
- Health signals, warmup behavior, and incident response assumptions.

Exit criteria for this path:

- You can define a production baseline for every service.
- You can review an App Engine deployment plan for risk.
- You can identify the most common design mistakes before they cause incidents.

## Goal-Oriented Shortcuts

Sometimes experience level matters less than the problem in front of you.

| If your goal is... | Read these pages first |
|---|---|
| First deployment | [Overview](./overview.md), [How App Engine Works](../platform/how-app-engine-works.md), one language guide |
| Reduce latency | [Request Lifecycle](../platform/request-lifecycle.md), [Scaling](../platform/scaling.md), [Best Practices: Scaling](../best-practices/scaling.md) |
| Secure internal apps | [Networking](../platform/networking.md), [Security Model](../platform/security-model.md), [Best Practices: Security](../best-practices/security.md) |
| Build rollout process | [Services and Versions](../platform/services-and-versions.md), [Best Practices: Deployment](../best-practices/deployment.md) |
| Review architecture | [Resource Relationships](../platform/resource-relationships.md), [Best Practices Index](../best-practices/index.md) |

## Suggested Milestones

- **Milestone 1**: Understand platform vocabulary.
- **Milestone 2**: Deploy one service intentionally, not just successfully.
- **Milestone 3**: Add baseline logging, health, and security controls.
- **Milestone 4**: Practice traffic splitting and rollback before production.
- **Milestone 5**: Document scaling and networking decisions per service.

!!! note
    Do not treat the language guides as a substitute for the platform pages.
    Runtime-specific deployment steps make more sense after you understand how App Engine routes traffic, creates instances, and manages versions.

## Fast Self-Assessment

You are ready to move beyond the beginner path when you can answer yes to most of these:

- I know whether my workload needs Standard or Flexible.
- I understand why App Engine versions are deployable release units.
- I know what happens when a new version is deployed but not promoted.
- I know how to reason about cold starts, warmup, and autoscaling.
- I know when to use a VPC connector and when not to.

## See Also

- [Overview](./overview.md)
- [Repository Map](./repository-map.md)
- [Platform Index](../platform/index.md)
- [Best Practices Index](../best-practices/index.md)
- [Platform: How App Engine Works](../platform/how-app-engine-works.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
- [How applications are structured](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [Choosing an App Engine environment](https://cloud.google.com/appengine/docs/the-appengine-environments)
