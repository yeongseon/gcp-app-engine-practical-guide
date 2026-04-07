# Deploy vs Errors

## When to Use

Use this page when a team asks whether the latest deployment actually caused the error spike. The goal is to compare deploy timestamps, traffic changes, and error onset instead of assuming the answer from chronology alone.

```mermaid
flowchart LR
    A[Deploy or traffic change] --> B[Audit log timestamp]
    B --> C[Version-scoped errors]
    C --> D[Support or disprove rollout hypothesis]
```

## Prerequisites

- Identify the suspected version and the exact deployment window.
- Keep two queries open: one for audit events and one for request or application errors.
- Compare stable and canary evidence when traffic was split.

## Query

```text
log_id("cloudaudit.googleapis.com/activity")
resource.type="gae_app"
(protoPayload.methodName="google.appengine.v1.Versions.CreateVersion" OR protoPayload.methodName="google.appengine.v1.Services.PatchService")

# Pair with:
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
severity>=ERROR
```

## Example Output

```text
timestamp                  signal
2026-04-07T01:00:04Z       Version v20260407-2 created
2026-04-07T01:05:20Z       Traffic patch applied to default service
2026-04-07T01:06:11Z       First 503 from v20260407-2
2026-04-07T01:06:24Z       Startup exception logged by v20260407-2
```

## How to Read

- If errors begin immediately after the traffic patch and only affect the new version, the rollout hypothesis is strong.
- If errors started before the deploy, the deploy may be coincidence.
- If both old and new versions fail after the same time, look for shared dependency or edge changes.

## Variations

- Replace version-scoped errors with request failures only:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    resource.labels.version_id="$VERSION_ID"
    httpRequest.status>=500
    ```

- Compare stable and canary versions together:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    (resource.labels.version_id="stable-version" OR resource.labels.version_id="$VERSION_ID")
    severity>=ERROR
    ```

## See Also

- [Correlation Query Library](./index.md)
- [Deploy Events](../platform/deploy-events.md)
- [5xx Trends](../http/5xx-trends.md)
- [Version Rollback Playbook](../../playbooks/deployment-availability/version-rollback.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
