# Health Check Failure

Use this playbook when App Engine considers instances unhealthy or repeatedly fails health-related requests even though the application may partially start.

```mermaid
flowchart LR
    A[Health Check Failure] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Treating health check failures as mere noise because some manual curls succeed.
- Assuming a healthy appspot URL means all readiness conditions are satisfied.
- Changing multiple health or scaling settings before reading the actual failing probe path.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| App not ready when health request arrives | health or warmup requests fail early in startup | probe path succeeds consistently after startup changes |
| Health endpoint depends on slow backends | probe path blocks on database, cache, or API checks | shallow readiness path becomes healthy when backend dependency is decoupled |
| Traffic sent too early to a cold version | health instability begins right after promotion | delayed promotion or warmer capacity removes the failures |
| Request path mismatch | the configured or assumed probe path does not reflect what the app serves | health responses become stable after handler correction |

## What to Check First

- Inspect health-related requests for the failing version and confirm the exact failing probe path.
- Verify whether startup, readiness, or warmup handlers block on optional dependencies.
- Compare health behavior before and after promotion to the affected version.
- Test whether the probe path returns quickly and consistently once the app is warm.


```bash
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.requestUrl:"/_ah/health" OR httpRequest.requestUrl:"/_ah/start" OR httpRequest.requestUrl:"/_ah/warmup")' --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID" AND (httpRequest.status>=500 OR textPayload:"health")' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- status codes on health-related requests
- startup timing before first healthy response
- dependency call timing inside health handlers
- traffic promotion timestamp
- version-specific readiness behavior


| Evidence | Why it matters |
|---|---|
| probe path status codes and latency | proves whether health requests fail before user traffic does |
| startup-to-ready timeline | shows whether the app ever becomes ready within the probe budget |
| dependency work inside health handlers | exposes deep readiness checks that should be shallow |
| promotion timestamp versus first health failure | distinguishes rollout timing issues from steady-state probe problems |

## Validation and Disproof by Hypothesis

- **App not ready when health request arrives**: validate with health or warmup requests fail early in startup; disprove when probe path succeeds consistently after startup changes.
- **Health endpoint depends on slow backends**: validate with probe path blocks on database, cache, or api checks; disprove when shallow readiness path becomes healthy when backend dependency is decoupled.
- **Traffic sent too early to a cold version**: validate with health instability begins right after promotion; disprove when delayed promotion or warmer capacity removes the failures.
- **Request path mismatch**: validate with the configured or assumed probe path does not reflect what the app serves; disprove when health responses become stable after handler correction.


## Likely Root Cause Patterns

- heavy readiness endpoint design
- slow secret or database access in readiness path
- promotion before the version reaches stable warm capacity
- handler routing or runtime mismatch for health requests


## Immediate Mitigations

- Rollback to stable traffic if health failures impact user requests.
- Make health handlers shallow and deterministic.
- Delay promotion or keep more warm capacity during rollout.
- Remove optional dependency checks from readiness-critical paths.


## Prevention

- Document what a healthy probe must prove and what it should avoid.
- Practice staged rollouts with health verification before broad promotion.
- Keep health handlers fast enough to survive cold-start conditions.
- Review health behavior whenever startup or dependency initialization changes.


## See Also

- [Playbooks Index](../index.md)
- [Instance Health Query](../../cloud-logging/platform/instance-health.md)
- [Warmup Request Timeout](./warmup-request-timeout.md)
- [Lab Guide: Health Check Failure](../../lab-guides/health-check-failure.md)

## Sources

- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
