# Overview

Google App Engine is a managed application platform for running web services without managing virtual machines directly.

You package an application, define runtime behavior in `app.yaml`, deploy a version, and let Google Cloud handle request routing, instance management, health-driven replacement, and much of the operational plumbing around scale-out web workloads.

## What App Engine Is Good At

App Engine fits teams that want a platform abstraction instead of building directly on Compute Engine, GKE, or a custom VM fleet.

```mermaid
flowchart TB
    A[Source code and app.yaml] --> B[gcloud app deploy]
    B --> C[App Engine application]
    C --> D[Service]
    D --> E[Version]
    E --> F[Managed instances]
    F --> G[Google Front End and load balancing]
    G --> H[Users]
```

Core strengths:

- Managed deployment workflow with service and version concepts built in.
- Built-in traffic management for gradual rollout and rollback.
- Automatic scaling options for variable web traffic.
- Tight integration with Cloud Logging, Cloud Monitoring, IAM, Secret Manager, and Serverless VPC Access.
- Language-specific runtimes in Standard environment and container-based flexibility in Flexible environment.

## Who This Guide Is For

This guide is written for practitioners who need to understand App Engine as an operating platform, not just a single deployment command.

| Audience | What you likely need | Where to start |
|---|---|---|
| New to App Engine | Basic concepts, deployment shape, terminology | [Learning Paths](./learning-paths.md) |
| Developer moving from another PaaS | Environment differences, scaling, request behavior | [How App Engine Works](../platform/how-app-engine-works.md) |
| Platform or SRE engineer | Security model, networking, rollout strategy, troubleshooting | [Platform Index](../platform/index.md) |
| Team standardizing production patterns | Baselines, anti-patterns, reliability guidance | [Best Practices Index](../best-practices/index.md) |

## What This Guide Covers

The repository is organized around the questions teams ask as they move from first deployment to production operations.

```mermaid
flowchart LR
    A[Start Here] --> B[Platform]
    B --> C[Best Practices]
    C --> D[Language Guides]
    D --> E[Operations]
    E --> F[Troubleshooting]
    F --> G[Reference]
```

- **Start Here** explains what App Engine is, how to study the material, and how the repository is organized.
- **Platform** explains the control plane, services, versions, scaling behavior, networking, and security boundaries.
- **Best Practices** turns product mechanics into production guidance.
- **Language Guides** show runtime-specific implementation patterns.
- **Operations** focuses on day-2 work such as traffic splitting, monitoring, and version management.
- **Troubleshooting** provides incident-oriented workflows.
- **Reference** provides quick lookup material for commands, limits, variables, and diagnostics.

## Mental Model: App Engine as an Application Control Plane

The simplest way to reason about App Engine is to separate what Google Cloud manages from what your team owns.

| Layer | Managed by Google Cloud | Owned by your team |
|---|---|---|
| Control plane | Application resource, service/version registry, traffic routing, deployment orchestration | Deployment workflow choices, IAM policy, release process |
| Runtime platform | Instance creation, scaling, health management, front-end routing | `app.yaml`, runtime selection, resource settings, VPC connector usage |
| Application | Runtime execution environment | Code, dependencies, startup behavior, request handling, secret usage |

This mental model helps prevent common mistakes:

- Treating App Engine like a raw VM platform.
- Assuming every file written locally survives instance replacement.
- Confusing a **service** boundary with a **version** boundary.
- Expecting autoscaling to fix inefficient request handling automatically.

## Standard and Flexible at a Glance

App Engine has two primary execution environments.

| Environment | Best fit | Operational tradeoff |
|---|---|---|
| Standard | Fast scale-out, managed runtimes, simpler operational model | More runtime and sandbox constraints |
| Flexible | Custom runtimes, broader OS and container flexibility | More VM-oriented behavior, slower scale events, different cost shape |

You do not need to choose globally for the whole guide. Many teams run most request-serving workloads on Standard and use Flexible only where runtime or OS-level customization is required.

## What Success Looks Like

For most teams, a healthy App Engine adoption looks like this:

1. One project-level App Engine application per environment or governance boundary.
2. Clear service decomposition where the `default` service is not overloaded with every concern.
3. Explicit version promotion and rollback process.
4. Structured logging and health-aware deployment checks.
5. Networking and IAM choices documented as part of the platform baseline.

## Recommended Reading Order

If you are completely new, read in this order:

1. This page.
2. [Learning Paths](./learning-paths.md).
3. [Platform Index](../platform/index.md).
4. [How App Engine Works](../platform/how-app-engine-works.md).
5. [Standard vs Flexible](../platform/standard-vs-flexible.md).

If you already operate production services, jump straight from this page to [Best Practices](../best-practices/index.md) and the platform deep dives that shape deployment, scaling, networking, and security choices.

!!! tip
    Treat App Engine as a platform with explicit deployment, security, and traffic-management primitives.
    Teams get the most value when they adopt those primitives deliberately instead of treating App Engine as a single-command hosting target.

## Quick Orientation Checklist

- You know whether you are targeting Standard or Flexible.
- You understand that applications contain services, services contain versions, and versions run on instances.
- You know where traffic splitting and rollback fit into release management.
- You know which pages cover networking, scaling, and security before production rollout.

## See Also

- [Learning Paths](./learning-paths.md)
- [Repository Map](./repository-map.md)
- [Platform Index](../platform/index.md)
- [How App Engine Works](../platform/how-app-engine-works.md)
- [Best Practices Index](../best-practices/index.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
- [App Engine Overview](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [App Engine Services, versions, and instances](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
