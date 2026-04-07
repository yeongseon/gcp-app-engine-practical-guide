# Logging and Monitoring for Python on App Engine

Observability on App Engine starts with application logs, but useful operations require structured logging, version-aware filtering, traces, and error grouping.
This page covers the Python path to Cloud Logging, Cloud Trace context propagation, and Error Reporting-friendly exceptions.

## Observability Flow

```mermaid
flowchart LR
A[Flask app] --> B[Structured logs]
A --> C[Unhandled exceptions]
B --> D[Cloud Logging]
C --> E[Error Reporting]
B --> F[Trace correlation]
F --> G[Cloud Trace]
```

## Emit Structured Logs

Use JSON-like structured payloads so logs can be filtered by field instead of plain text matching.

```python
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def log_checkout(user_id: str, request_id: str) -> None:
    logger.info(
        "checkout_started",
        extra={
            "json_fields": {
                "event": "checkout_started",
                "user_id": user_id,
                "request_id": request_id,
            }
        },
    )
```

Useful fields include:

- event name
- service and version context already supplied by App Engine metadata
- request identifier or business correlation key
- latency bucket or operation name

## Query Logs by Service and Version

```bash
gcloud app logs tail --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=20
```

This helps confirm which version is serving traffic and whether a problem is isolated to one deployment.

## Trace Correlation

App Engine integrates with request tracing, and request metadata can be used to correlate logs and traces.
For Python applications, preserve request context and include trace-aware fields when your logging library supports them.

```mermaid
sequenceDiagram
participant User as Client
participant App as Flask App
participant Log as Cloud Logging
participant Trace as Cloud Trace

User->>App: HTTP request
App->>Log: Structured log with request context
App->>Trace: Trace spans / trace context
Log->>Trace: Cross-reference by trace data
```

## Error Reporting

Unhandled exceptions written to stderr or logged with stack traces are candidates for Error Reporting grouping.

```python
try:
    raise RuntimeError("database connection failed")
except Exception:
    logger.exception("request_failed")
    raise
```

Operationally, this gives you:

- grouped exceptions instead of isolated log lines
- regression detection after deploys
- quick navigation from an error group to raw logs

## Monitoring Signals to Watch

| Signal | Why it matters |
|---|---|
| request latency | Detects cold starts, saturation, or backend slowness |
| error count | Reveals deploy or dependency regressions |
| instance count | Explains scaling events and cost shifts |
| log severity mix | Shows whether warnings are turning into production incidents |

## Recommended Practices

1. Log business events in structured form.
2. Include stable correlation identifiers.
3. Filter by service and version during rollout validation.
4. Route secrets away from logs and never log credentials.
5. Review both request logs and application logs during incidents.

## Verification

```bash
gcloud logging read 'resource.type="gae_app" AND severity>=ERROR' --project=$PROJECT_ID --limit=10
gcloud app logs read --project=$PROJECT_ID --service=$SERVICE_NAME --version=$VERSION_ID --limit=20
```

Confirm that:

- structured fields appear in Cloud Logging
- stack traces are readable for application failures
- logs can be filtered to the active version during deploy validation

## See Also

- [Configuration](./03-configuration.md)
- [Cloud Logging Recipe](./recipes/cloud-logging.md)
- [Operations: Monitoring](../../operations/monitoring.md)

## Sources

- [Write and view logs](https://cloud.google.com/appengine/docs/standard/writing-application-logs)
- [Cloud Trace for App Engine](https://cloud.google.com/appengine/docs/standard/services/cloud-trace)
- [Error Reporting documentation](https://cloud.google.com/error-reporting/docs)
- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
