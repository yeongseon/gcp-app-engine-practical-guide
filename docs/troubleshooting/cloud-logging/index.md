# Cloud Logging Query Library

This query library provides App Engine-specific Cloud Logging filters for HTTP symptoms, startup failures, deploy correlation, and scaling analysis. Each page starts with a narrowly scoped filter and explains how to interpret the results.

```mermaid
flowchart LR
    A[Symptom] --> B[Choose query family]
    B --> C[Add service and version scope]
    C --> D[Adjust time window and severity]
    D --> E[Correlate with deployment or scaling signals]
```

## Query Families

| Family | Use for | Pages |
|---|---|---|
| HTTP | request failures and latency | [HTTP Index](./http/index.md) |
| Application | startup and runtime exceptions | [Application Index](./application/index.md) |
| Platform | deploy and instance-lifecycle events | [Platform Index](./platform/index.md) |
| Correlation | change-event analysis | [Correlation Index](./correlation/index.md) |

## Query Design Rules

- Start with `resource.type="gae_app"`.
- Add `resource.labels.module_id="$SERVICE_NAME"` as early as possible.
- Add `resource.labels.version_id="$VERSION_ID"` during rollout analysis.
- Prefer a short time window around the incident start.
- Copy a working query and change one clause at a time.

## Common Fields

| Field | Meaning |
|---|---|
| `resource.labels.module_id` | App Engine service name |
| `resource.labels.version_id` | App Engine version identifier |
| `httpRequest.status` | response status for request logs |
| `httpRequest.latency` | request latency duration |
| `severity` | log severity level |
| `textPayload` / `jsonPayload` | application log message body |

## Useful gcloud Pattern

```bash
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=20 --format='table(timestamp,severity,resource.labels.version_id,textPayload)'
```

## How to Combine Query Pages

1. Use a platform query to anchor the deployment or instance event.
2. Use an HTTP or application query to isolate user-facing failure.
3. Use a correlation query to line up cause and effect.
4. Escalate to a playbook once the failure domain is clear.

## See Also

- [Troubleshooting Hub](../index.md)
- [Evidence Map](../evidence-map.md)
- [HTTP Queries](./http/index.md)
- [Application Queries](./application/index.md)
- [Platform Queries](./platform/index.md)
- [Correlation Queries](./correlation/index.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
