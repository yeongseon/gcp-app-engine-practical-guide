# Standard vs Flexible

The most important early App Engine decision is whether a workload belongs in the Standard environment or the Flexible environment.

Both use the same high-level resource model of applications, services, versions, and instances, but they differ sharply in runtime constraints, startup behavior, customization, and operational tradeoffs.

## Decision Overview

```mermaid
flowchart TD
    A[Workload requirements] --> B{Need custom OS or container behavior?}
    B -->|Yes| C[Flexible]
    B -->|No| D{Need tighter sandbox with managed runtime and fast scale characteristics?}
    D -->|Yes| E[Standard]
    D -->|Maybe| F[Evaluate request pattern, runtime support, and cost profile]
```

## Quick Comparison

| Topic | Standard environment | Flexible environment |
|---|---|---|
| Runtime model | Managed runtime with stronger platform constraints | Docker container running on Compute Engine VM |
| Best fit | Typical web APIs and apps that fit supported runtime model | Apps needing custom runtime behavior, native packages, or container control |
| Scale behavior | Designed for rapid scale response and platform efficiency | VM-backed scaling with different startup and cost behavior |
| Customization | Limited OS and filesystem assumptions | Greater customization through Docker and runtime setup |
| Cost shape | Can be efficient for bursty workloads, depending on settings | More always-on VM-oriented cost characteristics |

## Standard Environment Characteristics

Standard is the more opinionated App Engine experience.

Typical characteristics:

- tighter execution model
- supported language runtimes
- request-serving behavior aligned with platform-managed autoscaling
- less room for OS-level customization

This makes Standard attractive when you want:

- simpler operational behavior
- fewer moving parts
- strong fit with stateless web request handling
- lower operational surface area than container-managed environments

## Flexible Environment Characteristics

Flexible is for workloads that need more control than Standard offers.

Typical characteristics:

- container-based deployment model
- broader runtime customization
- Compute Engine VM-backed instances
- access to custom Docker images or custom runtimes when needed

Flexible is usually the better fit when you need:

- native libraries or packages that do not fit Standard well
- custom OS-level dependencies
- nonstandard runtime startup behavior
- container-level control over execution environment

## Sandbox and Filesystem Implications

```mermaid
flowchart LR
    A[Application code] --> B{Environment}
    B -->|Standard| C[Managed sandbox and runtime constraints]
    B -->|Flexible| D[Container on VM with broader customization]
```

Practical consequences:

- Standard requires stricter assumptions about what the runtime permits.
- Flexible gives you more room to install or package non-default components.
- Neither environment should be treated as durable local storage for application state.

## Scaling Behavior Differences

Both environments scale, but the mechanics and user-visible behavior differ.

| Concern | Standard | Flexible |
|---|---|---|
| Cold-start sensitivity | Often a bigger design topic because rapid scale events are common | Startup behavior is influenced by VM and container lifecycle |
| Min instance strategy | Common latency control for production traffic | Still useful, but cost tradeoff is often stronger |
| Operational tuning | Usually focused on request concurrency and autoscaling targets | Often includes startup cost, container health, and VM-based behavior |

Teams often underestimate this difference. Environment choice directly shapes rollout speed, latency profile, and cost posture.

## Supported Runtime and Customization Tradeoff

A good rule:

- Prefer Standard when a supported runtime fits cleanly.
- Choose Flexible when your workload has a real runtime or container requirement that Standard does not satisfy.

Avoid choosing Flexible only because it feels more familiar to VM-oriented teams. Greater familiarity can also mean greater operational responsibility.

## Pricing and Cost Thinking

You should not think about pricing only in terms of list rates. Think in terms of operational pattern.

- Standard can be appealing for bursty, request-driven traffic when the application tolerates the platform model.
- Flexible often behaves more like a continuously provisioned service footprint.
- Features such as min instances, warm capacity, and backend connectivity can change the actual cost profile significantly.

## Migration and Mixed-Environment Reality

One application can include multiple services, and different services can be designed with different concerns in mind. In practice, teams often:

- keep core web traffic in Standard
- isolate special runtime needs into Flexible
- move some workloads between environments during architecture evolution

That does not eliminate complexity, but it keeps tradeoffs explicit instead of forcing one environment to handle every case poorly.

## Selection Checklist

Choose Standard when most answers below are yes:

- The workload fits a supported runtime cleanly.
- The service is mostly stateless request handling.
- You want a more constrained and managed execution model.
- You want fast operational simplicity for common web patterns.

Choose Flexible when most answers below are yes:

- You need custom Docker or runtime packaging.
- You need OS-level customization that Standard does not support.
- Your application depends on software layout assumptions closer to VM/container operations.
- You accept a different startup and cost profile in exchange for flexibility.

!!! tip
    Select the environment based on the workload's hard requirements, not based on which environment looks more familiar.
    Unnecessary flexibility usually turns into unnecessary operational burden.

## Common Mistakes

- Picking Flexible for every service without proving Standard is insufficient.
- Picking Standard while assuming local process behavior can be tuned like a VM you own.
- Ignoring startup latency and min-instance strategy in either environment.
- Treating environment choice as irreversible instead of a design decision that may evolve per service.

## See Also

- [Platform Index](./index.md)
- [How App Engine Works](./how-app-engine-works.md)
- [Scaling](./scaling.md)
- [Best Practices: Production Baseline](../best-practices/production-baseline.md)
- [Best Practices: Common Anti-Patterns](../best-practices/common-anti-patterns.md)

## Sources

- [App Engine environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [Choosing an App Engine environment](https://cloud.google.com/appengine/docs/the-appengine-environments#choosing_an_environment)
- [App Engine Standard environment](https://cloud.google.com/appengine/docs/standard)
- [App Engine Flexible environment](https://cloud.google.com/appengine/docs/flexible)
