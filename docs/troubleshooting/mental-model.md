# Mental Model

A good App Engine mental model prevents wasted investigation by separating deployment state, routing state, runtime state, and dependency state.

```mermaid
flowchart TB
    A[Deployment state] --> B[Routing state]
    B --> C[Runtime state]
    C --> D[Dependency state]
    D --> E[User experience]
```

## Four-State Model

| State | Core question | Typical evidence |
|---|---|---|
| Deployment | did Google Cloud accept and create the version? | deploy output, audit logs, version list |
| Routing | which version is actually receiving traffic? | traffic split, service URL, domain mapping |
| Runtime | can the selected instances start and stay healthy? | startup logs, health checks, warmup logs |
| Dependency | can the app complete its backend calls? | trace spans, timeout logs, connector status |

## Why This Matters

Operators often jump from user-visible symptoms straight to code changes. App Engine rewards a more layered approach:

- deployment success does not guarantee healthy serving
- healthy instances do not guarantee healthy dependencies
- a healthy default URL does not guarantee healthy custom domains
- project-wide errors do not prove service-wide impact

## How to Think About Versions

```mermaid
flowchart LR
    A[Old stable version] --> B[Traffic split decision]
    C[New version] --> B
    B --> D[Observed user behavior]
```

A version is a release unit, not a permanent environment. Treat versions as evidence boundaries:

- compare the failing version against the last known-good version
- isolate logs and metrics per version during rollout analysis
- prefer traffic rollback before editing the version under pressure

## How to Think About Instances

Instances are disposable capacity, not durable system state.

That means:

- local filesystem assumptions are fragile
- startup work should be minimal and deterministic
- instance replacement is a normal platform action, not always an incident by itself
- repeated instance replacement is evidence only when tied to user impact, health instability, or resource exhaustion

## Failure Translation Model

| User symptom | Possible translation |
|---|---|
| 502 or 503 | unhealthy startup, edge routing problem, backend saturation, or traffic pointed at bad version |
| intermittent slow requests | cold starts, insufficient minimum capacity, backend latency, or connector bottleneck |
| only canary users fail | version-specific code or configuration regression |
| only custom domain fails | DNS, certificate, or front-door mapping issue |
| deploy command passes but traffic fails | serving-plane problem after version creation |

## Investigation Loop

```mermaid
sequenceDiagram
    participant O as Operator
    participant E as Evidence
    participant H as Hypothesis
    O->>E: Collect narrow, version-aware evidence
    E-->>O: Signals that support or weaken one cause
    O->>H: Test one hypothesis at a time
    H-->>O: Mitigate, rollback, or continue
```

## Default Assumptions That Save Time

1. The newest version is suspicious only if the timeline supports it.
2. Traffic configuration is part of the incident surface.
3. Backend dependencies can make App Engine look broken.
4. Timeouts and 5xx errors are often downstream symptoms, not root causes.
5. Rollback is an operational control, not an admission of failed diagnosis.

## Common Mental Traps

- reading logs without first fixing the service and version scope
- blaming scaling before measuring dependency latency
- assuming the problem is global because the first dashboard is project-wide
- changing several variables at once during the first 15 minutes

!!! note
    The key mental shift is to think in boundaries: service boundary, version boundary, request boundary, and backend boundary. Boundaries produce evidence. Evidence produces fast diagnosis.

## See Also

- [Troubleshooting Hub](./index.md)
- [Architecture Overview](./architecture-overview.md)
- [Evidence Map](./evidence-map.md)
- [Troubleshooting Method](./methodology/troubleshooting-method.md)
- [Log Sources Map](./methodology/log-sources-map.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
