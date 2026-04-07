# Platform

This section explains how App Engine works as a platform so you can make sound design and operational decisions before you tune runtime-specific details.

If you understand services, versions, instances, routing, scaling, networking, and security boundaries, the rest of App Engine becomes easier to reason about.

## What This Section Covers

```mermaid
flowchart TB
    A[Platform] --> B[How App Engine Works]
    A --> C[Standard vs Flexible]
    A --> D[Request Lifecycle]
    A --> E[Scaling]
    A --> F[Networking]
    A --> G[Services and Versions]
    A --> H[Resource Relationships]
    A --> I[Security Model]
```

| Page | Why it matters |
|---|---|
| [How App Engine Works](./how-app-engine-works.md) | Builds the core mental model of applications, services, versions, and instances |
| [Standard vs Flexible](./standard-vs-flexible.md) | Helps you choose the right execution environment |
| [Request Lifecycle](./request-lifecycle.md) | Explains what happens from incoming request to response completion |
| [Scaling](./scaling.md) | Explains autoscaling, basic scaling, manual scaling, and capacity controls |
| [Networking](./networking.md) | Covers ingress, egress, domains, TLS, and integration with private resources |
| [Services and Versions](./services-and-versions.md) | Explains release units, traffic management, and multi-service designs |
| [Resource Relationships](./resource-relationships.md) | Connects the resource model into one architecture view |
| [Security Model](./security-model.md) | Explains IAM, service identities, ingress controls, and secret handling |

## Suggested Reading Order

Use this order if you are learning App Engine from the platform angle:

1. [How App Engine Works](./how-app-engine-works.md)
2. [Standard vs Flexible](./standard-vs-flexible.md)
3. [Request Lifecycle](./request-lifecycle.md)
4. [Scaling](./scaling.md)
5. [Networking](./networking.md)
6. [Services and Versions](./services-and-versions.md)
7. [Security Model](./security-model.md)
8. [Resource Relationships](./resource-relationships.md)

## Questions This Section Answers

- What exactly is an App Engine application resource?
- When should I use Standard versus Flexible?
- How does traffic move between services and versions?
- What causes cold starts and instance creation?
- How do VPC connectors, ingress controls, and private backends fit together?
- What are the primary security boundaries for an App Engine workload?

## Design Principles to Keep in Mind

```mermaid
flowchart LR
    A[Platform choice] --> B[Deployment design]
    B --> C[Traffic management]
    C --> D[Scaling behavior]
    D --> E[Networking and security]
```

1. Choose the environment based on workload requirements, not habit.
2. Treat versions as release artifacts with explicit promotion and rollback.
3. Treat scaling settings as latency and cost controls, not background details.
4. Design networking and IAM early so later production hardening is incremental, not disruptive.

## Common Outcomes After Reading This Section

After working through these pages, you should be able to:

- Explain App Engine's application, service, version, and instance model.
- Select an environment that fits your runtime and operational needs.
- Predict how requests, cold starts, and scaling interact.
- Design safer rollout, networking, and security baselines.

!!! tip
    Read this section before copying production settings into `app.yaml`.
    Most configuration values only make sense after you understand the platform behavior they are shaping.

## See Also

- [Start Here: Overview](../start-here/overview.md)
- [How App Engine Works](./how-app-engine-works.md)
- [Scaling](./scaling.md)
- [Security Model](./security-model.md)
- [Best Practices Index](../best-practices/index.md)

## Sources

- [App Engine documentation](https://cloud.google.com/appengine/docs)
- [App Engine architecture and key concepts](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [App Engine environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
