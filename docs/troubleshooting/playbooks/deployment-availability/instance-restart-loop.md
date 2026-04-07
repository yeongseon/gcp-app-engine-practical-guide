# Instance Restart Loop

Use this playbook when instances for one version repeatedly start, fail readiness, and get replaced before they can serve consistently.

```mermaid
flowchart LR
    A[Instance Restart Loop] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming every restart means platform failure instead of intentional replacement after unhealthy startup.
- Blaming autoscaling when the real issue is deterministic startup failure.
- Ignoring dependency initialization because the app process technically starts.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Startup command or runtime failure | the process exits quickly or never binds correctly | healthy instances appear after fixing startup configuration |
| Health check mismatch | the app starts but readiness or warmup path fails repeatedly | instances stabilize once readiness behavior matches the app |
| Memory or CPU exhaustion during init | restarts cluster with heavy initialization or large allocations | restarts stop when init work is reduced or capacity is tuned |
| Backend dependency blocking startup | restarts happen while waiting on database, Redis, or API calls | local startup succeeds when dependency calls are removed or corrected |

## What to Check First

- Read startup, crash, and health-check logs for the looping version.
- Confirm whether the process exits before binding or fails after health probes begin.
- Compare restart timing with warmup, readiness, and heavy initialization paths.
- Check whether the loop is isolated to one version or affects the whole service.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"crash" OR textPayload:"exited" OR textPayload:"killed" OR textPayload:"restart")' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.requestUrl:"/_ah/health" OR httpRequest.requestUrl:"/_ah/warmup")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- startup exception messages
- health and warmup request logs
- request latency immediately before restart
- instance-lifecycle timing around deploy or burst
- version diff for startup-related config


| Evidence | Why it matters |
|---|---|
| crash and process-exit messages | distinguishes runtime termination from probe-driven replacement |
| health and warmup failure sequence | shows whether probes trigger the restart loop |
| restart cadence by version | proves whether one release introduced the instability |
| initialization step timing | identifies slow or blocking startup work before steady state |

## Validation and Disproof by Hypothesis

- **Startup command or runtime failure**: validate with the process exits quickly or never binds correctly; disprove when healthy instances appear after fixing startup configuration.
- **Health check mismatch**: validate with the app starts but readiness or warmup path fails repeatedly; disprove when instances stabilize once readiness behavior matches the app.
- **Memory or CPU exhaustion during init**: validate with restarts cluster with heavy initialization or large allocations; disprove when restarts stop when init work is reduced or capacity is tuned.
- **Backend dependency blocking startup**: validate with restarts happen while waiting on database, redis, or api calls; disprove when local startup succeeds when dependency calls are removed or corrected.


## Likely Root Cause Patterns

- slow or blocking dependency initialization in app startup
- incorrect health endpoint behavior or readiness assumptions
- resource exhaustion before the app becomes steady
- new runtime or library version changed process startup semantics


## Immediate Mitigations

- Rollback traffic if restart loops affect live users.
- Reduce startup work, defer noncritical initialization, or warm caches lazily.
- Tune health-check-sensitive behavior only after confirming application correctness.
- Temporarily raise minimum capacity or use a stable version while root cause is fixed.


## Prevention

- Keep startup paths idempotent and backend-light.
- Test warmup and readiness behavior in staging with production-like dependencies.
- Avoid synchronous cache builds or migrations during startup.
- Track restart-loop incidents by version so regressions are easy to spot.


## See Also

- [Playbooks Index](../index.md)
- [Instance Health Query](../../cloud-logging/platform/instance-health.md)
- [Startup Errors Query](../../cloud-logging/application/startup-errors.md)
- [Lab Guide: Instance Restart Loop](../../lab-guides/instance-restart-loop.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
