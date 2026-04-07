# Scaling

Scaling is one of the most important App Engine platform behaviors because it directly affects latency, availability, and cost.

App Engine supports multiple scaling modes so that services can match very different traffic and workload profiles.

## Scaling Modes Overview

```mermaid
flowchart TB
    A[Scaling configuration] --> B[Automatic scaling]
    A --> C[Basic scaling]
    A --> D[Manual scaling]
    B --> E[Platform adjusts instances continuously]
    C --> F[Instances start on demand and can scale to zero]
    D --> G[Fixed instance count]
```

| Mode | Best fit | Main tradeoff |
|---|---|---|
| Automatic scaling | Variable production web traffic | Requires tuning to balance latency and cost |
| Basic scaling | Intermittent work and low-duty services | Cold-start impact can be significant |
| Manual scaling | Stable always-on workloads or special operational needs | Pay for fixed capacity even when idle |

## Automatic Scaling

Automatic scaling is the default mental model many teams associate with App Engine.

The platform adjusts instance count based on traffic and utilization-oriented signals. Relevant controls can include:

- minimum instances
- maximum instances
- target throughput or utilization behavior depending on environment and runtime configuration
- pending request tolerance and instance class settings where applicable

Automatic scaling is usually the right starting point for request-serving applications because it aligns capacity with observed demand.

## Basic Scaling

Basic scaling starts instances when needed and can scale them down when idle.

This mode is useful when:

- traffic is irregular
- occasional cold starts are acceptable
- keeping always-on instances is not worth the cost

Basic scaling is often a poor choice for latency-sensitive interactive traffic unless startup cost is very small.

## Manual Scaling

Manual scaling keeps a fixed number of instances running.

Use manual scaling when you need:

- predictable always-on capacity
- explicit control over instance count
- avoidance of scale-to-zero behavior

This is not a shortcut to ignoring performance engineering. Fixed capacity still needs headroom planning and health monitoring.

## Key Tuning Controls

```mermaid
flowchart LR
    A[Traffic profile] --> B[Min instances]
    A --> C[Max instances]
    A --> D[Target utilization]
    A --> E[Idle timeout or shutdown behavior]
```

### Min instances

Min instances keep warm capacity available.

Use them when:

- cold-start latency harms user experience
- baseline traffic is steady
- the service handles critical request paths

Tradeoff: higher predictable cost.

### Max instances

Max instances cap horizontal growth.

Use them when:

- backend capacity is limited
- you need cost guardrails
- downstream systems cannot tolerate unlimited fan-out

Tradeoff: a cap that is too low turns load spikes into latency or error spikes.

### Target utilization

Target utilization controls how aggressively App Engine adds or removes capacity relative to observed demand.

Lower targets generally favor responsiveness.
Higher targets generally favor cost efficiency.

Treat this as an SLO and cost tradeoff, not as a number to copy between unrelated services.

### Idle timeout and instance retirement behavior

Some scaling modes retire idle instances after a period of inactivity. That is helpful for cost control but increases the chance of cold starts later.

The operational question is simple:

- is lower idle cost worth the later startup penalty?

## Choosing a Scaling Mode by Workload

| Workload shape | Recommended starting point |
|---|---|
| Public API with bursty traffic and user-facing latency goals | Automatic scaling with min instances tuned carefully |
| Internal tool with sporadic usage | Basic scaling or automatic scaling with low baseline |
| Admin service that must remain warm | Manual scaling or automatic scaling with nonzero minimum |
| Backend service constrained by downstream quota | Automatic scaling with explicit max instances |

## Scaling and Cold Starts

Scaling is inseparable from startup behavior.

If startup is expensive, then:

- automatic scaling becomes slower to absorb bursts
- basic scaling amplifies latency on low-frequency traffic
- manual or minimum warm capacity becomes more valuable

The right fix may be code optimization, configuration tuning, or both.

## Observability Signals for Scaling Decisions

Monitor at least these categories:

- request latency percentiles
- instance count trends
- error rates during burst traffic
- startup-related log markers
- backend saturation caused by App Engine scale-out

## Common Scaling Mistakes

- setting min instances to zero for a latency-sensitive login or API service
- omitting max instances when a fragile backend sits downstream
- copying one service's autoscaling numbers to another without workload analysis
- using manual scaling to hide slow startup instead of improving startup behavior

!!! tip
    Tune scaling only after you know the service's startup cost, steady-state latency, and downstream bottlenecks.
    Otherwise you are moving capacity numbers without understanding the system response they create.

## Scaling Review Checklist

- The chosen scaling mode matches the traffic pattern.
- Min instances are justified by latency goals.
- Max instances are justified by backend or cost constraints.
- Startup time is measured and considered in scaling decisions.
- Load tests or production observations inform tuning.

## See Also

- [Request Lifecycle](./request-lifecycle.md)
- [Standard vs Flexible](./standard-vs-flexible.md)
- [Services and Versions](./services-and-versions.md)
- [Best Practices: Scaling](../best-practices/scaling.md)
- [Best Practices: Production Baseline](../best-practices/production-baseline.md)

## Sources

- [How instances are managed](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [Configuring scaling for App Engine](https://cloud.google.com/appengine/docs)
- [App Engine Standard environment scaling](https://cloud.google.com/appengine/docs/standard)
- [App Engine Flexible environment scaling](https://cloud.google.com/appengine/docs/flexible)
