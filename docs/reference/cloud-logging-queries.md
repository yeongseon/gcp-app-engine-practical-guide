# Cloud Logging Queries

This page provides reusable Cloud Logging query patterns for App Engine services. Adapt them by service, version, severity, route, or text fragment during investigations.

Use these queries as starting points, not as fixed commands.

## Query Strategy

```mermaid
flowchart LR
    A[Incident question] --> B[Filter by resource type]
    B --> C[Add service or version]
    C --> D[Add severity or text match]
    D --> E[Correlate with deploy time]
```

## Base Filter

Start most App Engine investigations with the resource type:

```text
resource.type="gae_app"
```

Then add scope such as service or version.

## Query: One Service Only

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
```

Use this to reduce noise when many services share the project.

## Query: One Version Only

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
```

This is the core query for canary investigations.

## Query: Errors for a Service

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
severity>=ERROR
```

## Query: Startup Failures Around Deploy Time

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
(textPayload:"Traceback" OR textPayload:"Exception" OR textPayload:"failed" OR jsonPayload.message:"failed")
```

Use with a time window around deployment.

## Query: Request Latency Investigation

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
(httpRequest.requestMethod:* OR jsonPayload.httpRequest.requestMethod:*)
```

Pair this with Cloud Trace when logs show slow requests but not the dependency path.

## Query: 5xx Responses

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
httpRequest.status>=500
```

## Query: Task Handler Errors

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
severity>=ERROR
(httpRequest.requestUrl:"/tasks/" OR textPayload:"task" OR jsonPayload.path:"/tasks/")
```

Adapt the route fragment to match your worker endpoints.

## Query: Cron Handler Activity

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
(httpRequest.requestUrl:"/internal/cron/" OR textPayload:"cron")
```

## Query: Permission Denied or Auth Errors

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
(textPayload:"Permission denied" OR textPayload:"403" OR jsonPayload.message:"Permission denied")
```

Useful when a rollout changed service account behavior or backend access.

## Query: Compare Stable and Canary Versions

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
(resource.labels.version_id="stable" OR resource.labels.version_id="$VERSION_ID")
severity>=WARNING
```

Replace `stable` with the real stable version ID during production analysis.

## Operational Query Tips

- always start with service scope
- add version scope during rollout analysis
- prefer a narrow time range around the change event
- combine text filters with severity only after basic scoping is correct
- copy a working query and refine one clause at a time

!!! tip
    Most noisy log searches improve immediately when you add both `resource.labels.module_id` and `resource.labels.version_id`. App Engine investigations are rarely effective at project-wide scope.

## See Also

- [Operations: Monitoring](../operations/monitoring.md)
- [Operations: Version Management](../operations/version-management.md)
- [Troubleshooting](./troubleshooting.md)
- [App Engine Diagnostics](./app-engine-diagnostics.md)
- [Environment Variables](./environment-variables.md)

## Sources

- [Cloud Logging query language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [App Engine monitoring and logging](https://cloud.google.com/appengine/docs/monitoring)
- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
