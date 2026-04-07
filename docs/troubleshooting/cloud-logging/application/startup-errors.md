# Startup Errors

## When to Use

Use this query when a newly deployed version fails health checks, never stabilizes, or enters a restart loop before it can serve traffic consistently.

```mermaid
flowchart LR
    A[New version unhealthy] --> B[Filter app logs to the version]
    B --> C[Search for startup exceptions, missing config, or dependency init failures]
```

## Prerequisites

- Confirm the new version ID and deployment timestamp.
- Read startup logs with the same time window as the failed deploy or health-check failure.
- Include both plain text and structured JSON fields if your application logs are mixed.

## Query

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
severity>=ERROR
(textPayload:"Traceback" OR textPayload:"Exception" OR textPayload:"failed" OR jsonPayload.message:"failed" OR jsonPayload.message:"startup")
```

## Example Output

```text
timestamp                  severity  resource.labels.version_id  textPayload
2026-04-07T01:03:22Z       ERROR     v20260407-2                 Failed to bind to port 8080
2026-04-07T01:03:24Z       ERROR     v20260407-2                 Exception during startup: missing DATABASE_URL
2026-04-07T01:03:26Z       ERROR     v20260407-2                 Health check failed before application initialized
```

## How to Read

- Messages before the first healthy request are usually configuration, dependency initialization, or entrypoint problems.
- Repeated identical startup errors across instances are stronger evidence than one isolated stack trace.
- If no application errors appear, widen the search to platform or audit logs.

## Variations

- Focus on port binding or startup command failures:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    resource.labels.version_id="$VERSION_ID"
    (textPayload:"port" OR textPayload:"bind" OR textPayload:"entrypoint")
    ```

- Focus on configuration and secret retrieval failures:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    resource.labels.version_id="$VERSION_ID"
    (textPayload:"Permission denied" OR textPayload:"secret" OR textPayload:"connection name")
    ```

## See Also

- [Application Query Library](./index.md)
- [Deploy Events](../platform/deploy-events.md)
- [Deploy Fails Playbook](../../playbooks/deployment-availability/deploy-fails.md)
- [Instance Restart Loop Playbook](../../playbooks/deployment-availability/instance-restart-loop.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
