# High Latency

Use this playbook when users still receive responses but the service is slower than normal and the latency regression needs to be tied to version, scaling, or backend behavior.

```mermaid
flowchart LR
    A[High Latency] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Treating average latency as representative when only p95 or p99 regressed.
- Assuming high latency means the app is CPU-bound before checking backend timing.
- Looking only at one route when many routes slowed down at the same time.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Backend dependency slowdown | trace or logs show long waits on database, cache, or API calls | latency falls when backend health recovers or routing changes |
| Cold start or scale lag | slow requests cluster with warmup or after idle periods | more warm capacity reduces the long-tail spike |
| CPU-bound application path | latency rises with compute-heavy handlers and CPU pressure | optimizing or isolating the hot path lowers latency |
| Version-specific regression | only the canary version shows the slowdown | stable version latency stays normal under comparable load |

## What to Check First

- Pull slow-request logs for the affected service and version instead of relying on averages.
- Determine whether the regression is route-specific, version-specific, or global.
- Compare latency spikes with rollout timing and instance churn.
- Use traces or span-rich logs to separate app time from dependency wait time.


```bash
gcloud app instances list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND protoPayload.latency>"5s"' --project=$PROJECT_ID --limit=20
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND httpRequest.latency>"1s"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- slow request logs with route and version
- trace spans for the slowest paths
- deployment and traffic timeline
- CPU or memory trend where available
- warmup and instance churn evidence


| Evidence | Why it matters |
|---|---|
| p50, p95, and p99 latency trend | shows whether the regression is broad or concentrated in the tail |
| slow-request and trace samples | identifies the slowest routes and whether time is spent in-app or downstream |
| cold-start or instance-churn correlation | distinguishes scale lag from steady-state slowness |
| dependency latency comparison | reveals whether backend slowdown, not App Engine itself, dominates end-to-end time |

## Validation and Disproof by Hypothesis

- **Backend dependency slowdown**: validate with trace or logs show long waits on database, cache, or api calls; disprove when latency falls when backend health recovers or routing changes.
- **Cold start or scale lag**: validate with slow requests cluster with warmup or after idle periods; disprove when more warm capacity reduces the long-tail spike.
- **CPU-bound application path**: validate with latency rises with compute-heavy handlers and cpu pressure; disprove when optimizing or isolating the hot path lowers latency.
- **Version-specific regression**: validate with only the canary version shows the slowdown; disprove when stable version latency stays normal under comparable load.


## Likely Root Cause Patterns

- new dependency call inserted into a hot path
- cache miss amplification after deploy
- insufficient minimum instances for burst profile
- CPU-heavy serialization or template rendering


## Immediate Mitigations

- Rollback if the regression is clearly version-specific and user-facing.
- Reduce expensive work on the hot path or add asynchronous handling.
- Increase warm capacity temporarily during known bursts.
- Limit diagnostic changes to one variable at a time so comparison stays valid.


## Prevention

- Track route-level latency percentiles by version.
- Review dependency budgets for the hottest routes.
- Load-test with cold-start and burst scenarios.
- Treat canary latency validation as a release gate.


## See Also

- [Playbooks Index](../index.md)
- [Latency Analysis Query](../../cloud-logging/http/latency-analysis.md)
- [Slowest Requests Query](../../cloud-logging/http/slowest-requests.md)
- [Lab Guide: High Latency](../../lab-guides/high-latency.md)

## Sources

- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
