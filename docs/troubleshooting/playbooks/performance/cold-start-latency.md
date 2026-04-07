# Cold Start Latency

Use this playbook when the service is mostly healthy but user-visible latency spikes after idle periods, sudden bursts, or low minimum capacity settings.

```mermaid
flowchart LR
    A[Cold Start Latency] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Calling every slow request a cold start without looking for warmup or idle patterns.
- Assuming more instances always fix the issue even when startup itself is too slow.
- Ignoring version-specific startup growth after a code or dependency change.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Slow application startup | first requests after instance creation are much slower than steady-state requests | startup simplification reduces the latency spike |
| Insufficient warm capacity | latency spikes happen after idle or burst because no ready instances exist | higher minimum capacity reduces user-visible cold starts |
| Warmup path ineffective | warmup exists but users still experience startup delay | better warmup design improves readiness |
| Version-specific startup regression | cold starts became worse only after the latest release | stable version cold starts remain acceptable |

## What to Check First

- Correlate slow requests with new-instance startup, warmup, and idle-to-active transitions.
- Check the version configuration for minimum instances and startup-sensitive settings.
- Compare first-request latency between the current and last known-good versions.
- Verify whether health and warmup complete before user traffic is promoted.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.requestUrl:"/_ah/warmup" OR textPayload:"starting" OR textPayload:"loading")' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND httpRequest.latency>"1s"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- slow-request logs around idle-to-active transitions
- warmup request timing
- startup log duration
- traffic burst pattern
- version comparison of first-request latency


| Evidence | Why it matters |
|---|---|
| first-request versus steady-state latency | proves whether only cold paths are slow |
| minimum-instance and warmup configuration | shows whether enough ready capacity exists to hide startup cost |
| startup log duration and sequence | identifies which initialization step stretches cold starts |
| cold-start ratio during bursts or idle recoveries | distinguishes sporadic startup pain from global latency regression |

## Validation and Disproof by Hypothesis

- **Slow application startup**: validate with first requests after instance creation are much slower than steady-state requests; disprove when startup simplification reduces the latency spike.
- **Insufficient warm capacity**: validate with latency spikes happen after idle or burst because no ready instances exist; disprove when higher minimum capacity reduces user-visible cold starts.
- **Warmup path ineffective**: validate with warmup exists but users still experience startup delay; disprove when better warmup design improves readiness.
- **Version-specific startup regression**: validate with cold starts became worse only after the latest release; disprove when stable version cold starts remain acceptable.


## Likely Root Cause Patterns

- heavy imports, framework initialization, or model loading
- cold cache and dependency initialization on first request
- minimum instances too low for request arrival pattern
- warmup handler not aligned with actual hot path


## Immediate Mitigations

- Increase warm capacity temporarily for critical user paths.
- Reduce startup work and defer noncritical initialization.
- Use stable traffic while investigating major cold-start regressions.
- Benchmark changes against first-request latency, not just steady-state latency.


## Prevention

- Track cold-start latency separately from general latency.
- Practice burst testing after idle periods.
- Keep first-request paths dependency-light.
- Review every rollout for startup-cost growth.


## See Also

- [Playbooks Index](../index.md)
- [Scaling vs Latency Query](../../cloud-logging/correlation/scaling-vs-latency.md)
- [Warmup Request Timeout](../deployment-availability/warmup-request-timeout.md)
- [Lab Guide: Cold Start Latency](../../lab-guides/cold-start-latency.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
