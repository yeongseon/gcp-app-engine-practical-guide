# Traffic Split Issues

Use this playbook when traffic appears to hit the wrong version, canary results are inconsistent, or users report mixed behavior after a rollout.

```mermaid
flowchart LR
    A[Traffic Split Issues] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming all users should see the same version under every split method.
- Reading project-wide logs and concluding the canary is broken without version scope.
- Confusing custom-domain or dispatch-rule behavior with traffic split behavior.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Split method misunderstood | results vary because cookie, IP, or random split behaves differently than expected | observed routing matches the configured split method |
| Wrong service or version targeted | traffic goes to an unintended service or stale version | service description and version list explain the routing |
| Canary version regression | only requests that land on the new version fail or slow down | stable version remains healthy under the same path |
| Edge caching or client state confusion | the same user appears pinned differently over time | clearing client state or testing with controlled clients explains the pattern |

## What to Check First

- Describe the service and confirm the active split method, target versions, and percentages.
- Record the current serving allocation before changing any traffic.
- Compare request behavior on the stable and canary versions with version-scoped logs.
- Validate whether observed routing matches cookie, IP, or random split behavior.


```bash
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app services set-traffic $SERVICE_NAME --splits=$VERSION_ID=1 --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- service traffic configuration
- request logs by version
- user reports with timestamps and hostnames
- release notes for the canary version
- custom domain and service routing context


| Evidence | Why it matters |
|---|---|
| traffic split method and percentages | confirms whether routing behavior matches the rollout design |
| version-level request outcomes | shows whether only the canary path fails or slows down |
| user cohort reproduction notes | distinguishes cookie or IP stickiness from true misrouting |
| traffic change timeline | aligns routing edits with the first mixed-version reports |

## Validation and Disproof by Hypothesis

- **Split method misunderstood**: validate with results vary because cookie, ip, or random split behaves differently than expected; disprove when observed routing matches the configured split method.
- **Wrong service or version targeted**: validate with traffic goes to an unintended service or stale version; disprove when service description and version list explain the routing.
- **Canary version regression**: validate with only requests that land on the new version fail or slow down; disprove when stable version remains healthy under the same path.
- **Edge caching or client state confusion**: validate with the same user appears pinned differently over time; disprove when clearing client state or testing with controlled clients explains the pattern.


## Likely Root Cause Patterns

- split method expectations do not match real routing behavior
- stale or unintended version stayed in the split
- new version regressed under a specific route or user cohort
- operators mixed service-routing and traffic-splitting concepts


## Immediate Mitigations

- Shift traffic back to the stable version if user impact is active.
- Use a simpler split method or manual verification cohort during incident response.
- Remove unintended versions from the split immediately.
- Communicate clearly which split behavior is expected before further diagnosis.


## Prevention

- Document the active split method and its operational consequences.
- Use version-aware dashboards during canaries.
- Keep the canary blast radius small enough for fast rollback.
- Pair traffic changes with explicit validation steps by route and hostname.


## See Also

- [Playbooks Index](../index.md)
- [Deploy vs Errors Query](../../cloud-logging/correlation/deploy-vs-errors.md)
- [Version Rollback](./version-rollback.md)
- [Lab Guide: Traffic Split Issues](../../lab-guides/traffic-split-issues.md)

## Sources

- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
