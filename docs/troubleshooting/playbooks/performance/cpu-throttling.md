# CPU Throttling

Use this playbook when the service stays up but latency grows because handlers are compute-heavy, concurrency is mismatched, or CPU time is the dominant bottleneck.

```mermaid
flowchart LR
    A[CPU Throttling] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming all latency issues are backend-related.
- Blaming autoscaling first when one CPU-heavy route is saturating instances.
- Treating occasional slow requests as proof of CPU throttling without workload correlation.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| CPU-heavy request path | one route or method dominates slow traces and logs | latency drops after optimizing or isolating the compute path |
| Concurrency mismatch | too much work is packed into each instance at peak | tuning concurrency or instance shape reduces queueing |
| Background work inside request handlers | CPU time includes report generation, compression, or image processing | moving heavy work to async jobs removes the spike |
| Version-specific inefficiency | only the new version is slow on the same route | stable version remains faster under the same load |

## What to Check First

- Identify the routes with the highest latency and lowest external wait time.
- Confirm the instance class and per-version runtime configuration before blaming autoscaling.
- Compare route performance between the stable and suspect versions.
- Look for synchronous compute work, serialization, or compression on user-facing paths.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND httpRequest.latency>"1s"' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (textPayload:"CPU" OR textPayload:"throttl" OR textPayload:"busy")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- slow-request route distribution
- trace waterfalls with little external wait time
- code or config change introducing heavier computation
- traffic profile during CPU-bound windows
- version comparison under comparable load


| Evidence | Why it matters |
|---|---|
| CPU-heavy route distribution | shows which handlers dominate slow time on the service |
| instance class and concurrency context | determines whether per-instance CPU budget matches the workload |
| traces with little downstream wait | supports CPU-bound diagnosis instead of backend-blame |
| version-to-version compute behavior | reveals regressions from new code paths or libraries |

## Validation and Disproof by Hypothesis

- **CPU-heavy request path**: validate with one route or method dominates slow traces and logs; disprove when latency drops after optimizing or isolating the compute path.
- **Concurrency mismatch**: validate with too much work is packed into each instance at peak; disprove when tuning concurrency or instance shape reduces queueing.
- **Background work inside request handlers**: validate with cpu time includes report generation, compression, or image processing; disprove when moving heavy work to async jobs removes the spike.
- **Version-specific inefficiency**: validate with only the new version is slow on the same route; disprove when stable version remains faster under the same load.


## Likely Root Cause Patterns

- report generation or image transformation inside request handlers
- large JSON serialization or template rendering
- compression or encryption work done synchronously
- new code path added expensive computation to a hot route


## Immediate Mitigations

- Rollback version-specific CPU regressions quickly.
- Move heavy work to asynchronous pipelines.
- Reduce per-request compute or precompute results when safe.
- Tune scaling and concurrency only after the CPU-bound path is proven.


## Prevention

- Profile hot routes before release.
- Separate user-facing paths from heavy compute paths.
- Track route latency with version labels.
- Make CPU-intensive features measurable in canary rollouts.


## See Also

- [Playbooks Index](../index.md)
- [Slowest Requests Query](../../cloud-logging/http/slowest-requests.md)
- [High Latency](./high-latency.md)
- [Scaling Bottleneck](./scaling-bottleneck.md)

## Sources

- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
