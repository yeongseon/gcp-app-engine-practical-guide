# Scaling Bottleneck

Use this playbook when the service cannot add healthy capacity fast enough for demand, causing long-tail latency, request failures, or unstable behavior during spikes.

```mermaid
flowchart LR
    A[Scaling Bottleneck] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming App Engine scaling is infinite and instant for every workload shape.
- Changing autoscaling numbers before proving whether startup, warmup, or backend capacity is the true bottleneck.
- Calling the issue cold start only, even when backends also saturate during scale-out.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Startup or warmup is too slow for burst rate | new instances appear but user latency still spikes | lighter startup and better warm capacity reduce the gap |
| Minimum capacity too low | after idle or predictable peaks, requests wait for new instances | raising floor capacity improves tail latency |
| Backend capacity bottleneck | more App Engine instances only create more failing or slow backend calls | backend fixes improve scaling behavior |
| Version-specific scaling regression | only one version scales poorly under the same load | stable version handles burst better |

## What to Check First

- Inspect scaling settings and version-level serving status before changing autoscaling knobs.
- Correlate slow requests with new-instance creation, warmup, and traffic bursts.
- Check whether instance count rose fast enough to match demand.
- Verify whether the backend saturates as App Engine scales out.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app instances list --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND (httpRequest.latency>"1s" OR textPayload:"warmup" OR textPayload:"instance")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- slow-request timeline
- warmup and health logs
- instance-count trend
- backend timeout or saturation logs
- deployment and scaling config change history


| Evidence | Why it matters |
|---|---|
| autoscaling configuration and min-instance floor | shows whether the service was allowed to keep enough warm capacity |
| instance-count growth during the spike | proves whether App Engine added capacity quickly enough |
| burst latency versus warmup timing | reveals if startup overhead is the true scaling bottleneck |
| backend saturation during scale-out | distinguishes app-scaling limits from downstream capacity exhaustion |

## Validation and Disproof by Hypothesis

- **Startup or warmup is too slow for burst rate**: validate with new instances appear but user latency still spikes; disprove when lighter startup and better warm capacity reduce the gap.
- **Minimum capacity too low**: validate with after idle or predictable peaks, requests wait for new instances; disprove when raising floor capacity improves tail latency.
- **Backend capacity bottleneck**: validate with more app engine instances only create more failing or slow backend calls; disprove when backend fixes improve scaling behavior.
- **Version-specific scaling regression**: validate with only one version scales poorly under the same load; disprove when stable version handles burst better.


## Likely Root Cause Patterns

- autoscaling assumptions copied without workload validation
- burst profile outpaces startup time
- backend pools or quotas cannot absorb scaled traffic
- new version increased per-request startup or compute cost


## Immediate Mitigations

- Raise warm capacity or reduce rollout pace during active incidents.
- Throttle noncritical traffic or batch work if the backend is the bottleneck.
- Rollback versions that scale worse than stable.
- Tune one scaling control at a time and validate with logs and metrics.


## Prevention

- Load-test against burst and recovery scenarios.
- Track burst latency separately from average latency.
- Document backend limits alongside App Engine scaling settings.
- Revalidate scaling after major dependency or framework changes.


## See Also

- [Playbooks Index](../index.md)
- [Scaling vs Latency Query](../../cloud-logging/correlation/scaling-vs-latency.md)
- [Scaling Issues: First 10 Minutes](../../first-10-minutes/scaling-issues.md)
- [Lab Guide: High Latency](../../lab-guides/high-latency.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
