# Memory Exhaustion

Use this playbook when instances crash, restart, or slow down because working-set growth, cache behavior, or large allocations exceed the runtime limit.

```mermaid
flowchart LR
    A[Memory Exhaustion] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Calling the issue a generic restart loop without looking for memory-specific evidence.
- Blaming only traffic volume when one route or one object pattern drives allocation spikes.
- Increasing instance count when the real issue is per-instance memory pressure.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Application memory leak or retained objects | memory-related failures worsen over instance lifetime | restarts stop after the retention pattern is fixed |
| Large request or response payloads | memory failures align with one route or upload path | route-specific tuning removes the pressure |
| Cache or preload strategy too aggressive | startup or warmup performs large in-memory loads | memory stabilizes after cache sizing changes |
| Language runtime or library regression | new version introduces different memory behavior | stable version remains healthy under comparable traffic |

## What to Check First

- Pull OOM, killed-process, and abrupt restart messages for the affected version.
- Confirm the deployed instance class or memory-related runtime settings on that version.
- Check whether memory pressure is tied to startup, one hot route, or long-lived instances.
- Compare the failing version with the last known-good version under similar load.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"OutOfMemory" OR textPayload:"OOM" OR textPayload:"Killed" OR textPayload:"memory")' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.latency>"1s" OR httpRequest.status>=500)' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- memory-related error logs
- restart timing versus request types
- version comparison under similar load
- warmup or preload behavior
- payload size or cache population clues


| Evidence | Why it matters |
|---|---|
| OOM and memory-pressure log signals | proves whether crashes or slowdowns are memory-driven rather than generic restarts |
| instance class and runtime limits | shows the memory budget available to the version |
| route or startup correlation | identifies whether one path or preload sequence drives allocation spikes |
| version-to-version memory behavior | reveals regressions introduced by code, library, or config changes |

## Validation and Disproof by Hypothesis

- **Application memory leak or retained objects**: validate with memory-related failures worsen over instance lifetime; disprove when restarts stop after the retention pattern is fixed.
- **Large request or response payloads**: validate with memory failures align with one route or upload path; disprove when route-specific tuning removes the pressure.
- **Cache or preload strategy too aggressive**: validate with startup or warmup performs large in-memory loads; disprove when memory stabilizes after cache sizing changes.
- **Language runtime or library regression**: validate with new version introduces different memory behavior; disprove when stable version remains healthy under comparable traffic.


## Likely Root Cause Patterns

- unbounded in-memory cache
- large object serialization or buffering
- image or report generation inside request handlers
- new dependency or runtime version changed memory profile


## Immediate Mitigations

- Rollback if the new version clearly changed memory behavior.
- Reduce per-request payload size or stream results when possible.
- Cap caches and avoid preloading everything at startup.
- Split heavy batch work away from latency-sensitive services.


## Prevention

- Review memory budgets during performance testing.
- Add telemetry around object-heavy paths and batch jobs.
- Keep caches bounded and explicit.
- Compare memory-sensitive services across releases before full traffic promotion.


## See Also

- [Playbooks Index](../index.md)
- [Runtime Exceptions Query](../../cloud-logging/application/runtime-exceptions.md)
- [Instance Restart Loop](../deployment-availability/instance-restart-loop.md)
- [Lab Guide: Memory Exhaustion](../../lab-guides/memory-exhaustion.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
