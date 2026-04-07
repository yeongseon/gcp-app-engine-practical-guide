# Cost Optimization

App Engine cost optimization is mostly about shaping instance behavior, environment choice, and background execution patterns so that spend follows useful work instead of idle capacity.

The biggest levers are scaling settings, instance class or VM shape decisions, service decomposition, and keeping old versions from consuming resources unnecessarily.

## Cost Drivers

```mermaid
flowchart TB
    A[App Engine cost] --> B[Instance hours]
    A --> C[Environment choice]
    A --> D[Traffic and scaling behavior]
    A --> E[Old versions and idle capacity]
    A --> F[Related services like logging and networking]
```

| Cost area | What increases spend |
|---|---|
| Standard instance usage | Too many warm instances, oversized instance classes, inefficient request handling |
| Flexible environment | Always-on VM behavior, larger machine types, slower scale-down |
| Logging and monitoring | Excessive log volume or high-cardinality patterns |
| Network dependencies | Unnecessary cross-service chatter or inefficient backend usage |

## Standard vs Flexible Cost Shape

| Environment | Typical cost character |
|---|---|
| Standard | Can be very efficient for bursty request-serving workloads because scale behavior is tighter and runtimes are more managed |
| Flexible | Better when you need custom runtime or OS-level flexibility, but cost often resembles continuously running VM-backed capacity |

Choose Flexible for capability requirements, not because it feels more general.

## Instance Hours and Warm Capacity

The fastest way to overspend in App Engine Standard is to keep more warm capacity than the workload justifies.

Review:

- `min_instances`
- manual scaling instance count
- multiple services with nonzero warm pools
- canary versions left partially active for too long

Warm capacity is worth paying for when it clearly protects latency or availability, especially on critical routes with expensive startup.

## Scaling Tuning for Cost

```mermaid
flowchart LR
    A[Lower warm baseline] --> B[Lower idle cost]
    C[Higher utilization targets] --> D[Fewer instances]
    D --> E[Potential latency tradeoff]
```

Useful cost questions:

- Can `min_instances` be reduced without breaking latency goals?
- Is `max_instances` protecting an expensive backend from over-scaling?
- Are basic-scaling workers a better fit than always-on manual capacity?
- Is startup so slow that warm capacity is cheaper than repeated cold-start penalties?

## Version Hygiene and Cost

Old versions can cost money and always cost attention.

Delete versions that are:

- not receiving traffic
- not part of the rollback plan
- not required for investigation or audit

Retain only the versions that serve a clear operational purpose.

## Log Cost Awareness

Cloud Logging is operationally valuable, but noisy logs can become an avoidable bill.

Reduce waste by:

- logging structured events instead of repetitive verbose text
- controlling debug volume in production
- avoiding duplicate logging of the same error at many layers
- sampling high-volume noncritical informational events when appropriate

## Cost Review by Workload Type

| Workload | Cost optimization angle |
|---|---|
| Public web API | Tune warm baseline and instance concurrency behavior |
| Admin tool | Prefer scale-to-zero-capable settings where latency allows |
| Background worker | Use queue pacing and bounded capacity instead of unrestricted fan-out |
| Custom runtime on Flexible | Verify that the capability requirement justifies VM-backed spend |

## Practical Review Loop

1. Identify which service or version changed cost.
2. Correlate spend change with deployment or scaling changes.
3. Inspect instance trend and traffic trend together.
4. Reduce idle or duplicate capacity first.
5. Re-check latency and error budgets after cost tuning.

## Signals That Cost Tuning Went Too Far

- p95 latency rises after reducing warm capacity
- cold starts become user-visible on key paths
- queue backlog grows after capping worker capacity
- backend timeouts increase because fewer instances now hold more work

## Common Mistakes

- choosing Flexible when Standard would satisfy the runtime need
- setting the same nonzero `min_instances` on every service by default
- leaving canary traffic running for weeks without purpose
- forgetting that old versions and verbose logging can accumulate cost quietly
- optimizing only the App Engine bill while causing downstream database or network costs to rise

!!! tip
    The best cost optimization is usually selective, not universal. Spend money where it protects user experience or critical operations, and remove it where capacity exists only from habit.

## Cost Review Checklist

- Environment choice is capability-driven.
- Warm capacity is justified per service.
- Old versions are reviewed and deleted on schedule.
- Logging volume is intentional.
- Cost changes are correlated with rollout and scaling changes.

## See Also

- [Scaling Configuration](./scaling-configuration.md)
- [Version Management](./version-management.md)
- [Monitoring](./monitoring.md)
- [Platform: Standard vs Flexible](../platform/standard-vs-flexible.md)
- [Reference: Service Limits](../reference/service-limits.md)

## Sources

- [App Engine pricing](https://cloud.google.com/appengine/pricing)
- [App Engine Standard environment](https://cloud.google.com/appengine/docs/standard)
- [App Engine Flexible environment](https://cloud.google.com/appengine/docs/flexible)
- [Cloud Logging quotas and limits](https://cloud.google.com/logging/quotas)
