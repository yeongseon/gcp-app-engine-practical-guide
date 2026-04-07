# Services and Versions

Services and versions are the core App Engine deployment model.

They define how you split application responsibilities, release new code safely, and direct traffic without rebuilding the entire application surface for every change.

## Resource Structure

```mermaid
flowchart TB
    A[App Engine application] --> B[Service: default]
    A --> C[Service: api]
    A --> D[Service: admin]
    B --> E[Version: v20260407]
    B --> F[Version: v20260408]
    C --> G[Version: v20260407]
    D --> H[Version: v20260407]
```

## What a Service Represents

A service is a logical workload boundary inside one App Engine application.

Use separate services when you need differences in:

- scaling configuration
- traffic exposure
- deployment cadence
- ownership boundaries
- operational risk profile

Good service boundaries are usually based on workload behavior, not on arbitrary naming convenience.

## What a Version Represents

A version is a deployed release of one service.

Each new deployment typically creates a new version ID, for example:

```bash
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

This gives you a stable release unit that can be:

- tested before promotion
- assigned a portion of traffic
- rolled back by shifting traffic away
- retired after it is no longer needed

## Version Lifecycle

```mermaid
flowchart LR
    A[Deploy version] --> B[Version exists]
    B --> C{Promote traffic?}
    C -->|Yes| D[Serve production traffic]
    C -->|No| E[Keep for testing or staging]
    D --> F[Retain or migrate away]
    E --> F
    F --> G[Stop or delete old version]
```

The lifecycle matters because App Engine does not automatically make every operational decision for you. Unused versions can still create cost and cognitive clutter if you do not manage them intentionally.

## Traffic Splitting

Traffic splitting lets multiple versions of the same service receive requests at the same time.

This enables:

- canary rollout
- gradual promotion
- controlled experiments
- low-risk rollback

Typical command shape:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits $VERSION_ID=0.1,stable=0.9
```

Exact rollout strategy should be driven by observability and rollback readiness, not just by the availability of the feature.

## Service Isolation Benefits

Splitting the application into multiple services can improve operational clarity.

Examples:

- public web service with conservative scaling and custom domain
- internal admin service with restricted ingress and IAP
- API service with separate autoscaling and backend connectivity

Benefits include:

- safer deployments
- clearer latency and scaling profiles
- separate security postures
- easier troubleshooting by service

## Risks of Over-Splitting and Under-Splitting

Under-splitting creates monolith operational problems:

- one deployment cadence for unrelated workloads
- one scaling shape for incompatible request patterns
- larger blast radius

Over-splitting creates coordination overhead:

- too many services to reason about
- excessive cross-service routing complexity
- unnecessary operational fragmentation

Aim for meaningful isolation, not maximum decomposition.

## Promotion and Rollback Strategy

Promotion means making a version receive production traffic.

Rollback in App Engine is often simpler than in many platforms because it can be a traffic-management action rather than a rebuild action.

That only works well when:

- old versions remain available long enough
- monitoring clearly identifies regressions
- version IDs map to a release record

## Operational Hygiene for Versions

Recommended habits:

- use predictable version naming tied to build identity
- deploy without immediate promotion when risk is higher
- clean up stale versions regularly
- document which services are user-facing versus internal

## Multi-Service Architecture Pattern

```mermaid
flowchart LR
    A[Custom domain] --> B[default service]
    A --> C[api service]
    D[Admin hostname] --> E[admin service]
    B --> F[v1 and v2 traffic split]
    C --> G[v3 only]
    E --> H[v7 only]
```

This pattern gives each service its own lifecycle while keeping them under one App Engine application umbrella.

## Review Checklist

- Each service has a clear purpose.
- Version IDs are predictable and traceable.
- Traffic splitting is part of release design for high-risk changes.
- Old versions are cleaned up intentionally.
- Internal and public services are separated where risk justifies it.

!!! tip
    If a team cannot explain why a service boundary exists, the boundary may be accidental rather than useful.
    App Engine service decomposition should reduce risk or improve clarity, not just multiply folders.

## See Also

- [How App Engine Works](./how-app-engine-works.md)
- [Resource Relationships](./resource-relationships.md)
- [Request Lifecycle](./request-lifecycle.md)
- [Best Practices: Deployment](../best-practices/deployment.md)
- [Best Practices: Reliability](../best-practices/reliability.md)

## Sources

- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Traffic splitting](https://cloud.google.com/appengine/docs/splitting-traffic)
- [App Engine overview](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
