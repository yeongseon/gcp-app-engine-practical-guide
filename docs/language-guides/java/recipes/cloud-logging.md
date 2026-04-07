# Java Recipe: Cloud Logging

This recipe focuses on turning application logs into operational evidence that survives deployments, scaling events, and cross-service investigation.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Structured log events]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `org.slf4j:slf4j-api` | Logging facade |
| Logback or equivalent backend | Console output collected by App Engine |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
logger.info("payment request accepted orderId={} version={} trace={}", orderId, versionId, traceId);
logger.warn("redis latency elevated endpoint={} durationMs={}", endpoint, durationMs);
logger.error("pubsub publish failed topic={} trace={}", topicName, traceId, ex);
```

## Operational Checklist

- Always include service and version identity in startup logs.
- Prefer key-value style logging for repeated fields.
- Do not log secret values or raw authorization headers.
- Align log naming with alerting and dashboard queries.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Logback appenders that bypass standard output or write only to local files, leaving App Engine with incomplete Cloud Logging entries.
- MDC fields such as trace ID or request ID not propagating across `@Async` executors, scheduled jobs, or task handlers.
- Log4j2 JSON layout changes that emit malformed structured fields or rename keys your log-based metrics depend on.
- Duplicate or noisy logs caused by both framework default appenders and custom structured logging appenders being active together.

## Validation Steps

1. Deploy a version with the intended Logback or Log4j2 configuration and verify startup logs appear in Cloud Logging as structured entries.
2. Send one traced HTTP request and confirm MDC-backed fields such as trace ID, request ID, and service version survive through application logs.
3. Trigger one exception path and ensure the stack trace, severity, and JSON fields remain queryable in Cloud Logging.
4. Run one asynchronous code path, such as an `@Async` method or scheduled task, and confirm correlation fields are still present or intentionally absent by design.


## Design Notes

- Choose one logging backend and one structured format strategy per service; mixed Logback and Log4j2 conventions create hard-to-debug output drift.
- Treat MDC propagation as part of request context infrastructure, especially when using executor pools or Spring async features.
- Keep JSON field names stable so log-based metrics, alerts, and dashboards survive refactors.
- Prefer console-oriented structured logging for App Engine and reserve file appenders for local development only.

## See Also

- [Java Recipes Index](./index.md)
- [Logging and Monitoring](../04-logging-monitoring.md)
- [Pub/Sub Recipe](./pub-sub.md)
- [Reference: Cloud Logging Queries](../../../reference/cloud-logging-queries.md)
- [Troubleshooting Index](../../../troubleshooting/index.md)

## Sources

- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
