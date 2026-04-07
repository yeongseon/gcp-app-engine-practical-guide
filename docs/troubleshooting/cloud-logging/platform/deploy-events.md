# Deploy Events

## When to Use

Use this query when you need to anchor an incident to version creation, deployment activity, or traffic-changing operations recorded in Cloud Audit Logs.

```mermaid
flowchart TD
    A[Incident timeline] --> B[Audit log for version create or service update]
    B --> C[Compare error start against deployment minute]
```

## Prerequisites

- Know the approximate deployment window and target service.
- Use Cloud Audit Logs in Logs Explorer or `gcloud logging read`.
- Pair the results with request or startup logs from the same time window.

## Query

```text
log_id("cloudaudit.googleapis.com/activity")
resource.type="gae_app"
(protoPayload.methodName="google.appengine.v1.Versions.CreateVersion" OR protoPayload.methodName="google.appengine.v1.Services.PatchService" OR protoPayload.methodName="google.appengine.v1.Services.UpdateService")
```

## Example Output

```text
timestamp                  protoPayload.methodName                           protoPayload.authenticationInfo.principalEmail
2026-04-07T01:00:04Z       google.appengine.v1.Versions.CreateVersion         <service-account>@<project-id>.iam.gserviceaccount.com
2026-04-07T01:05:20Z       google.appengine.v1.Services.PatchService          <service-account>@<project-id>.iam.gserviceaccount.com
```

## How to Read

- `CreateVersion` tells you a new release was registered.
- `PatchService` or `UpdateService` often marks traffic or service configuration changes.
- The change timestamp is useful only when you correlate it with request errors, health instability, or traffic-split behavior.

## Variations

- Filter to one principal when CI or human operators both deploy:

    ```text
    log_id("cloudaudit.googleapis.com/activity")
    resource.type="gae_app"
    protoPayload.authenticationInfo.principalEmail:"@<project-id>.iam.gserviceaccount.com"
    ```

- Focus only on service updates after a version was already created:

    ```text
    log_id("cloudaudit.googleapis.com/activity")
    resource.type="gae_app"
    (protoPayload.methodName="google.appengine.v1.Services.PatchService" OR protoPayload.methodName="google.appengine.v1.Services.UpdateService")
    ```

## See Also

- [Platform Query Library](./index.md)
- [Deploy vs Errors](../correlation/deploy-vs-errors.md)
- [Deploy Fails Playbook](../../playbooks/deployment-availability/deploy-fails.md)
- [Version Rollback Playbook](../../playbooks/deployment-availability/version-rollback.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
