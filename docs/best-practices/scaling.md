# Scaling Best Practices

Scaling settings should be treated as product decisions with cost and latency consequences, not as background infrastructure defaults.

The right scaling configuration keeps the service responsive under burst traffic without overpaying for idle capacity or overwhelming downstream systems.

## Scaling Tradeoff Model

```mermaid
flowchart LR
    A[Lower latency] --> B[More warm capacity]
    B --> C[Higher steady cost]
    D[Lower steady cost] --> E[Less warm capacity]
    E --> F[Higher cold-start risk]
```

## Start with Workload Classification

Before tuning numbers, classify the service:

- latency-sensitive or tolerant?
- bursty or steady?
- user-facing or batch-like?
- backed by elastic or fragile downstream systems?

Without this classification, scaling values are guesses.

## Use Min Instances for Critical Paths

If a service handles login, checkout, API gateway traffic, or another user-facing critical path, nonzero min instances are often justified.

Benefits:

- reduced cold-start exposure
- steadier latency during small bursts
- more predictable response for first requests after idle periods

Tradeoff:

- higher always-on cost

## Cap Max Instances When Backends Need Protection

App Engine can scale faster than some downstream systems can absorb.

Use max instance limits when:

- database connection pools are limited
- rate-limited third-party APIs are downstream
- legacy services cannot tolerate sudden fan-out

This is not purely a cost control. It is also a reliability control.

## Tune for Target Utilization, Not Wishful Thinking

Lower utilization targets usually buy responsiveness at higher cost.
Higher utilization targets usually buy cost efficiency at higher risk of queueing or latency.

Measure:

- p95 and p99 latency
- startup duration
- backend saturation
- error rate during bursts

Then tune from observed behavior.

## Separate Scaling by Service

```mermaid
flowchart TB
    A[App Engine application] --> B[Public API service: warm and responsive]
    A --> C[Admin service: small steady footprint]
    A --> D[Internal tool: lower-cost profile]
```

One scaling profile rarely fits every workload. Separate services so that scaling policies match workload shape.

## Treat Cold Starts as a System Problem

Cold starts are influenced by:

- environment choice
- startup code path
- dependency initialization
- min instance strategy
- warmup handling where applicable

If cold starts hurt user experience, fix both code and configuration.

## Cost Versus Performance Review

For each service, document:

- acceptable latency budget
- acceptable baseline cost
- expected burst pattern
- downstream bottlenecks

This makes scaling changes easier to justify and review.

## Common Scaling Mistakes

- zero min instances on a latency-sensitive service
- no max instance limit in front of a fragile backend
- scaling one monolith service instead of splitting unlike workloads
- tuning solely for average latency instead of tail latency

## Practical Tuning Cycle

1. deploy with an intentionally conservative starting point
2. observe real traffic and startup behavior
3. adjust min and max instances
4. validate against latency and cost goals
5. repeat only when new evidence justifies it

!!! note
    Scaling numbers copied from another team or another service are not best practices.
    Evidence-backed scaling choices are.

## See Also

- [Platform: Scaling](../platform/scaling.md)
- [Platform: Request Lifecycle](../platform/request-lifecycle.md)
- [Best Practices: Production Baseline](./production-baseline.md)
- [Best Practices: Reliability](./reliability.md)
- [Best Practices: Common Anti-Patterns](./common-anti-patterns.md)

## Sources

- [App Engine best practices](https://cloud.google.com/appengine/docs/standard/best-practices)
- [Managing instances and scaling](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [App Engine Standard environment scaling](https://cloud.google.com/appengine/docs/standard)
