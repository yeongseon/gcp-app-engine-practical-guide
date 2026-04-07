# Request Lifecycle

Understanding the request lifecycle is essential for latency tuning, rollout safety, and troubleshooting.

In App Engine, a request is not just code entering a process. It moves through Google-managed front ends, service and version routing logic, instance selection, autoscaling decisions, and environment-specific timeout behavior before the response returns to the caller.

## End-to-End Request Path

```mermaid
sequenceDiagram
    participant U as User or client
    participant F as Google front end
    participant R as App Engine router
    participant S as Service and version policy
    participant I as Instance
    U->>F: HTTPS request
    F->>R: Forward request
    R->>S: Resolve service, dispatch rule, and traffic split
    S->>I: Send to available instance or trigger capacity creation
    I-->>U: Response
```

## Routing Stages

Every request normally passes through these decisions:

1. **Ingress acceptance** based on domain, load-balancing path, and ingress settings.
2. **Service selection** through hostname patterns, default service behavior, or dispatch rules.
3. **Version selection** based on traffic configuration.
4. **Instance selection** based on current available capacity and scaling mode.
5. **Execution and response** inside the target runtime.

If you understand where a request is in that chain, most production symptoms become easier to diagnose.

## Warm and Cold Paths

The request lifecycle differs depending on whether an instance is already ready.

```mermaid
flowchart TD
    A[Incoming request] --> B{Warm instance available?}
    B -->|Yes| C[Route immediately]
    B -->|No| D[Create or activate capacity]
    D --> E[Startup and initialization]
    E --> F[Optional warmup path if configured and supported]
    F --> G[Serve request]
```

Warm path behavior usually produces the lowest latency. Cold path behavior adds startup work such as runtime initialization, dependency loading, connection setup, or cache priming.

## Warmup Requests

Warmup requests exist to help applications prepare instances before they receive user traffic when the platform and configuration path support that behavior.

Warmup handlers are useful for tasks such as:

- loading expensive in-memory configuration
- preparing caches
- establishing outbound client objects lazily but predictably
- reducing user-visible cold-start penalties

Warmup handlers should still follow strict rules:

- keep them idempotent
- keep them fast
- avoid doing heavy work that can block startup excessively
- do not assume every instance will always receive warmup in every scenario

## Instance Spin-Up Behavior

When no suitable warm instance exists, App Engine may start new capacity according to the configured scaling mode.

Factors that influence spin-up impact:

- environment choice
- runtime startup time
- dependency load cost
- whether min instances are configured
- request burst profile

This is why cold-start mitigation is partly a code problem and partly a platform configuration problem.

## Load Balancing and Front-End Role

App Engine sits behind Google-managed front ends and integrates with Google Cloud load-balancing features. From the application's point of view, request distribution is handled upstream, and the service normally sees a routed request rather than direct client-to-instance affinity.

Practical consequences:

- design for stateless request handling
- avoid assuming sticky session behavior unless an external design explicitly provides it
- externalize state needed across requests

## Request Timeout Behavior

Request deadlines and timeout behavior vary by environment, service configuration, and runtime constraints.

The safe platform-level rule is:

- design for short, bounded request work
- offload long-running or asynchronous tasks to appropriate background services
- do not rely on indefinitely running HTTP requests

Symptoms of timeout mismatch include:

- clients receiving deadline-related failures
- incomplete writes or partial work
- retries amplifying load during incidents

## Graceful Handling During Scale and Deploy Events

Requests can arrive while new instances are starting, while versions are being promoted, or while unhealthy instances are being replaced.

Your application should therefore:

- initialize quickly
- handle repeated requests safely when clients retry
- avoid slow startup dependencies on the hot path
- return clear health signals

## Request Lifecycle Failure Points

```mermaid
flowchart LR
    A[Ingress blocked] --> E[Request failure]
    B[Routing misconfiguration] --> E
    C[No warm capacity or slow startup] --> E
    D[Request exceeds timeout budget] --> E
```

Common failure zones:

- ingress settings or firewall rules block access
- dispatch or domain mapping sends traffic unexpectedly
- cold-start behavior causes high first-request latency
- backend dependencies delay response beyond deadline

## Operational Guidance

Use these levers when request behavior is inconsistent:

- verify service and traffic routing first
- use min instances when latency SLOs justify warm capacity
- add warmup handling where supported and appropriate
- move long-running work out of synchronous request paths
- measure startup time explicitly in logs

## Request Lifecycle Checklist

- You know how a request selects a service and version.
- You know what happens when no instance is immediately available.
- You know whether your workload is sensitive to cold starts.
- You know the request deadline assumptions for your environment.
- You know which work belongs off the request path.

!!! warning
    Long-running requests, heavyweight startup work, and implicit dependency initialization are some of the fastest ways to turn an apparently healthy App Engine deployment into a latency problem under burst traffic.

## See Also

- [How App Engine Works](./how-app-engine-works.md)
- [Scaling](./scaling.md)
- [Networking](./networking.md)
- [Best Practices: Reliability](../best-practices/reliability.md)
- [Best Practices: Scaling](../best-practices/scaling.md)

## Sources

- [Handling requests](https://cloud.google.com/appengine/docs)
- [How instances are managed](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [Warmup requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [App Engine quotas and limits](https://cloud.google.com/appengine/docs/standard/quotas)
