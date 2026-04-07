# Scaling Configuration

Scaling configuration is where App Engine performance, resilience, and cost become explicit operational choices.

The main job is to match scaling mode and tuning parameters to traffic shape, startup cost, and downstream capacity rather than copying settings from another service.

## Scaling Modes at an Operational Level

```mermaid
flowchart TB
    A[Traffic profile] --> B[Automatic scaling]
    A --> C[Basic scaling]
    A --> D[Manual scaling]
    B --> E[Latency and utilization tuning]
    C --> F[Cold-start and idle-cost tradeoff]
    D --> G[Fixed-capacity planning]
```

| Mode | Best fit | Main controls |
|---|---|---|
| Automatic | User-facing services with variable traffic | minimum instances, maximum instances, target CPU, target throughput |
| Basic | Intermittent traffic and asynchronous workers | max instances, idle timeout |
| Manual | Stable always-on capacity | instance count |

## Automatic Scaling Controls

Automatic scaling is the standard starting point for web traffic because App Engine continuously adjusts instance count based on demand-oriented signals.

Important controls include:

- `min_instances`
- `max_instances`
- target CPU utilization
- target throughput utilization
- pending latency thresholds where supported

Example shape:

```yaml
automatic_scaling:
    min_instances: 1
    max_instances: 20
    target_cpu_utilization: 0.65
```

## Basic Scaling Controls

Basic scaling starts instances on demand and can scale down to zero after idle time.

Example shape:

```yaml
basic_scaling:
    max_instances: 5
    idle_timeout: 10m
```

This is often appropriate for:

- low-duty admin tools
- bursty background processors
- endpoints where cold-start latency is acceptable

## Manual Scaling Controls

Manual scaling keeps a fixed number of instances running.

Example shape:

```yaml
manual_scaling:
    instances: 3
```

Use manual scaling when:

- the service must remain warm
- traffic is predictable
- operators explicitly want fixed capacity

It is not a substitute for measuring startup cost or inefficient code paths.

## Tuning Tradeoffs

```mermaid
flowchart LR
    A[Lower targets or higher warm capacity] --> B[Better latency]
    A --> C[Higher cost]
    D[Higher targets or scale-to-zero] --> E[Lower idle cost]
    D --> F[More cold starts or queueing]
```

| Setting | Push lower / smaller when | Push higher / larger when |
|---|---|---|
| Min instances | idle spend matters more than cold-start reduction | latency-sensitive traffic needs warm capacity |
| Max instances | downstream systems need protection | service must absorb large burst traffic |
| CPU target | cost matters more than headroom | latency or burst absorption needs more headroom |
| Throughput target | requests are lightweight | requests are expensive or variable |

## How to Choose a Starting Point

1. Measure startup time.
2. Identify whether user traffic is bursty, steady, or sporadic.
3. Check whether downstream databases or APIs impose connection or quota ceilings.
4. Pick the simplest scaling mode that fits that reality.
5. Tune based on latency percentiles, error rate, and instance behavior.

## Workload Patterns

| Workload | Recommended starting point |
|---|---|
| Public API with bursty usage | Automatic scaling with nonzero `min_instances` |
| Internal tool used a few times per hour | Basic scaling or automatic scaling with very low warm baseline |
| Session-heavy admin app with predictable business-hour load | Automatic scaling with tuned warm pool or manual scaling |
| Queue worker with explicit concurrency constraints | Basic or manual scaling with tight max capacity |

## Downstream Protection

Max instances are not only a cost control. They are often a safety control for Cloud SQL, Memorystore, third-party APIs, and legacy backends.

If App Engine can scale faster than the dependency can absorb connections, the right answer may be:

- lower `max_instances`
- add queue buffering
- reduce per-instance concurrency
- optimize downstream connection reuse

## Operational Signals to Watch

- p50, p95, and p99 request latency
- instance count trend by version
- pending request growth or queueing symptoms
- cold-start frequency and startup duration
- backend connection saturation and quota errors
- cost change after scaling updates

## Example Review Flow

```mermaid
flowchart TD
    A[Latency or cost issue] --> B[Check current scaling mode]
    B --> C[Check startup time and instance trend]
    C --> D[Check backend saturation]
    D --> E[Adjust one scaling variable]
    E --> F[Observe before next change]
```

## Common Mistakes

- setting `min_instances: 0` on a latency-sensitive login or API path
- omitting `max_instances` when a backend cannot tolerate unbounded fan-out
- switching to manual scaling to hide slow startup instead of fixing startup
- changing several scaling parameters at once and losing attribution
- tuning from average latency only instead of looking at percentiles

!!! tip
    Make one scaling change at a time, then observe. Scaling problems are often a mix of startup cost, traffic pattern, and backend limits, so unstructured tuning creates noise instead of understanding.

## Quick Scaling Audit

- Scaling mode matches the workload shape.
- Warm capacity is justified by user-facing latency goals.
- Max capacity protects downstream systems.
- Startup time has been measured.
- Dashboards show instance count and latency by version.

## See Also

- [Monitoring](./monitoring.md)
- [Cost Optimization](./cost-optimization.md)
- [Traffic Splitting](./traffic-splitting.md)
- [Platform: Scaling](../platform/scaling.md)
- [Best Practices: Scaling](../best-practices/scaling.md)

## Sources

- [How instances are managed in App Engine Standard](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [App Engine Flexible scaling](https://cloud.google.com/appengine/docs/flexible/how-instances-are-managed)
- [App Engine configuration files](https://cloud.google.com/appengine/docs/standard/reference/app-yaml)
