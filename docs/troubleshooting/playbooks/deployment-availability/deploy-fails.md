# Deploy Fails

Use this playbook when a deployment does not finish cleanly or the new version is created but never reaches a stable serving state.

```mermaid
flowchart LR
    A[Deploy Fails] --> B[Scope service and version]
    B --> C[Test leading hypotheses]
    C --> D[Mitigate or rollback]
```

## Summary

- Scope the incident to one `$SERVICE_NAME`, one `$VERSION_ID`, and one UTC time window before changing configuration.
- Preserve evidence that explains whether the problem is control plane, runtime startup, active serving, or backend access.
- Prefer the smallest reversible mitigation that reduces user impact.

## Common Misreadings

- Assuming the deploy failed because `gcloud` returned an error, when the real failure happened after version creation.
- Retrying deployment before checking whether the failing version already exists and is consuming resources.
- Treating health instability as a control-plane failure instead of a runtime startup problem.


## Competing Hypotheses

| Hypothesis | Supporting signal | Disproof pattern |
|---|---|---|
| Invalid configuration or entrypoint | startup logs mention bind, port, or missing config | stable version serves normally and new version logs are deterministic |
| Dependency initialization failure | startup reaches backend initialization then times out or throws | the app starts cleanly when backend access is removed or fixed |
| Traffic or promotion confusion | version exists and is healthy but not serving as expected | service traffic config explains the behavior |
| Permission or artifact issue | deploy output or app logs mention denied access or missing assets | permissions or artifact path correction removes the failure |

## What to Check First

- Confirm whether the deploy failed before version creation, during build, or during startup stabilization.
- Inspect recent Cloud Build activity before rerunning the deployment.
- Read startup logs for the new version if the version object already exists.
- Check whether the failed deploy also changed traffic or promotion state.


```bash
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud builds list --project=$PROJECT_ID --limit=5
gcloud builds log $BUILD_ID --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID"' --project=$PROJECT_ID --limit=50
```

## Evidence to Collect

- deployment command output with UTC timestamp
- version list and serving status
- startup logs scoped to the new version
- audit log entries for `CreateVersion` and `PatchService`
- traffic split state for the service


| Evidence | Why it matters |
|---|---|
| build logs and build status | separates packaging failures from runtime startup failures |
| version creation and serving status | shows whether the deploy produced a runnable App Engine version |
| startup error messages | identifies entrypoint, port-binding, or dependency-init failures |
| deployment and promotion timeline | reveals whether traffic moved before the new version stabilized |

## Validation and Disproof by Hypothesis

- **Invalid configuration or entrypoint**: validate with startup logs mention bind, port, or missing config; disprove when stable version serves normally and new version logs are deterministic.
- **Dependency initialization failure**: validate with startup reaches backend initialization then times out or throws; disprove when the app starts cleanly when backend access is removed or fixed.
- **Traffic or promotion confusion**: validate with version exists and is healthy but not serving as expected; disprove when service traffic config explains the behavior.
- **Permission or artifact issue**: validate with deploy output or app logs mention denied access or missing assets; disprove when permissions or artifact path correction removes the failure.


## Likely Root Cause Patterns

- `app.yaml` references wrong entrypoint or runtime assumptions
- startup path performs slow dependency initialization before health checks pass
- new secret, service account, or backend connection setting is invalid
- traffic was promoted to a version that should have stayed dark


## Immediate Mitigations

- Stop promotion to the failing version or redirect traffic back to the last known-good version.
- Fix the smallest deterministic startup issue first, such as missing config or wrong port binding.
- Delete or ignore bad versions only after preserving evidence and confirming a healthy rollback target.
- Use manual promotion on the next attempt if startup health is still uncertain.


## Prevention

- Keep startup deterministic and light enough for health-check expectations.
- Validate required environment variables and secret access in pre-deploy checks.
- Use explicit version IDs and controlled traffic promotion during risky rollouts.
- Record rollback-ready stable versions for every service.


## See Also

- [Playbooks Index](../index.md)
- [Deploy Events Query](../../cloud-logging/platform/deploy-events.md)
- [Startup Errors Query](../../cloud-logging/application/startup-errors.md)
- [Deployment Failures: First 10 Minutes](../../first-10-minutes/deployment-failures.md)

## Sources

- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
