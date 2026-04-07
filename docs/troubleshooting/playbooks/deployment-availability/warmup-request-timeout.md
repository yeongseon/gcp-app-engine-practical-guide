# Warmup Request Timeout

Use this playbook when `/_ah/warmup` requests are slow or fail, and user-facing latency or availability worsens when new instances are introduced.

```mermaid
flowchart LR
    A[Warmup Request Timeout] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Treating warmup as optional noise even when user traffic clearly arrives before initialization settles.
- Assuming warmup timeout always means not enough instances rather than slow initialization.
- Optimizing general request handlers before looking at the warmup path itself.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Warmup path does too much work | warmup requests are slower than regular health checks | warmup latency falls after noncritical init is removed |
| Dependency initialization blocks warmup | warmup path waits on database, cache, or secret retrieval | warmup succeeds when dependency calls are deferred or fixed |
| Scaling bursts outpace warm capacity | timeouts cluster during traffic spikes or after idle | more warm capacity or gentler bursts reduce symptoms |
| Warmup behavior not aligned to runtime | the environment or app does not benefit from the current warmup design | observed logs show startup but no useful readiness improvement |

## What to Check First

- Query warmup, health, and startup logs around the timeout window.
- Confirm whether warmup failures happen only on the new version or during scale-out bursts.
- Check whether dependency initialization is running inside `/_ah/warmup`.
- Compare warmup timing against regular health-check and user-request timing.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.requestUrl:"/_ah/warmup" OR httpRequest.requestUrl:"/_ah/health" OR textPayload:"warmup")' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"starting" OR textPayload:"initializing" OR textPayload:"ready")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- `/_ah/warmup` logs and status codes
- slow request logs around the same time
- instance count and warmup frequency
- dependency timing during initialization
- recent changes to startup or caching logic


| Evidence | Why it matters |
|---|---|
| warmup request status and latency | proves whether `/_ah/warmup` is the failing gate |
| startup initialization timeline | shows which init step consumes the timeout budget |
| scale-out timing versus warmup failures | distinguishes burst pressure from deterministic handler slowness |
| dependency calls during warmup | identifies backend initialization that should be deferred |

## Validation and Disproof by Hypothesis

- **Warmup path does too much work**: validate with warmup requests are slower than regular health checks; disprove when warmup latency falls after noncritical init is removed.
- **Dependency initialization blocks warmup**: validate with warmup path waits on database, cache, or secret retrieval; disprove when warmup succeeds when dependency calls are deferred or fixed.
- **Scaling bursts outpace warm capacity**: validate with timeouts cluster during traffic spikes or after idle; disprove when more warm capacity or gentler bursts reduce symptoms.
- **Warmup behavior not aligned to runtime**: validate with the environment or app does not benefit from the current warmup design; disprove when observed logs show startup but no useful readiness improvement.


## Likely Root Cause Patterns

- warmup handler building caches or loading large models
- database or API calls in warmup path
- minimum capacity too low for burst profile
- warmup expectations copied from another platform without App Engine validation


## Immediate Mitigations

- Make warmup lightweight and move heavy preparation out of the critical path.
- Increase warm capacity or reduce rollout velocity during demand bursts.
- Use stable traffic while the warmup path is simplified.
- Add precise warmup logging so future diagnosis is fast.


## Prevention

- Treat warmup as a measured optimization, not a dumping ground for startup work.
- Benchmark warmup latency in staging under burst-like conditions.
- Keep cold-start-sensitive routes small and dependency-light.
- Review warmup effectiveness after each scaling-related change.


## See Also

- [Playbooks Index](../index.md)
- [Instance Health Query](../../cloud-logging/platform/instance-health.md)
- [Scaling vs Latency Query](../../cloud-logging/correlation/scaling-vs-latency.md)
- [Cold Start Latency](../performance/cold-start-latency.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
