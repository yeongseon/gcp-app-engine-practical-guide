# Version Rollback

Use this playbook when you need to move traffic away from a bad version safely and validate that the rollback actually restored user-facing health.

```mermaid
flowchart LR
    A[Version Rollback] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Thinking rollback means deleting the new version immediately.
- Assuming a rollback is complete once traffic settings change, without validating the serving plane.
- Delaying rollback because the root cause is not yet fully explained.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| New version regression | only the newest version shows failures or latency | stable version becomes healthy after traffic returns |
| Traffic configuration error | rollback target or split percentages are wrong | service description shows the serving state clearly |
| Shared dependency outage | rollback does not improve symptoms because stable also fails | dependency evidence stays bad after rollback |
| Edge or domain issue | rollback affects appspot traffic but not custom-domain failures | domain mapping or ingress path evidence explains the remaining issue |

## What to Check First

- Identify the last known-good version and confirm it is still healthy enough to receive traffic.
- Record the exact pre-rollback split before making changes.
- Decide whether the mitigation is a full cutover or a partial traffic reduction.
- Prepare rollback validation on both the bad and target versions before executing the change.


```bash
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app services set-traffic $SERVICE_NAME --splits=$TARGET_VERSION=1 --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- current and target traffic configuration
- pre-rollback error and latency evidence
- post-rollback request health by version
- custom domain behavior after rollback
- dependency state during rollback validation


| Evidence | Why it matters |
|---|---|
| pre- and post-rollback traffic state | confirms whether traffic actually moved to the intended target |
| known-good version health after rollback | proves whether rollback restored serving behavior |
| bad-version request/error trend | shows whether the symptom stopped once traffic moved away |
| rollback execution timeline | aligns operator action with recovery or persistent failure |

## Validation and Disproof by Hypothesis

- **New version regression**: validate with only the newest version shows failures or latency; disprove when stable version becomes healthy after traffic returns.
- **Traffic configuration error**: validate with rollback target or split percentages are wrong; disprove when service description shows the serving state clearly.
- **Shared dependency outage**: validate with rollback does not improve symptoms because stable also fails; disprove when dependency evidence stays bad after rollback.
- **Edge or domain issue**: validate with rollback affects appspot traffic but not custom-domain failures; disprove when domain mapping or ingress path evidence explains the remaining issue.


## Likely Root Cause Patterns

- rollout introduced code or config regression
- rollback target was not actually known-good
- shared dependencies masked the real issue
- operators validated the wrong hostname or service after rollback


## Immediate Mitigations

- Send all traffic to the last known-good version when user impact is ongoing.
- Preserve the failed version for post-incident evidence unless cost or policy requires cleanup.
- Validate rollback on both appspot and custom-domain paths.
- Keep the rollback small and explicit instead of combining it with unrelated config changes.


## Prevention

- Track known-good versions as part of deployment operations.
- Practice rollback drills for each critical service.
- Require version-aware validation before broad promotion.
- Keep release notes detailed enough to compare stable and failed versions quickly.


## See Also

- [Playbooks Index](../index.md)
- [Deploy Events Query](../../cloud-logging/platform/deploy-events.md)
- [Deploy vs Errors Query](../../cloud-logging/correlation/deploy-vs-errors.md)
- [Operations: Version Management](../../../operations/version-management.md)

## Sources

- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
