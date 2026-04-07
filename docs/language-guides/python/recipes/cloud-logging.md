# Recipe: Add Structured Cloud Logging for Python

Structured logs make App Engine versions easier to operate.
This recipe shows the minimum pattern: emit JSON-like fields, keep severity meaningful, and filter by service and version.

## Why This Recipe Matters

Without structured logs, rollout validation quickly turns into manual text scanning.
Once the app has multiple versions or services, searchable fields become operationally important.

## Logging Flow

```mermaid
flowchart LR
A[Flask handler] --> B[Python logger]
B --> C[Cloud Logging]
C --> D[Filter by service or version]
```

## Python Example

```python
import logging

logging.basicConfig(level=logging.INFO)
logger = logging.getLogger(__name__)


def log_event(order_id: str) -> None:
    logger.info(
        "order_processed",
        extra={"json_fields": {"event": "order_processed", "order_id": order_id}},
    )
```

## Recommended Fields

- `event`
- business identifier such as `order_id`
- request identifier or correlation identifier
- optional outcome or latency bucket field

## Useful Queries

```bash
gcloud app logs read --project=$PROJECT_ID --service=$SERVICE_NAME --version=$VERSION_ID --limit=20
gcloud logging read 'resource.type="gae_app" AND severity>=ERROR' --project=$PROJECT_ID --limit=20
```

## Validation Checklist

- logs appear under the expected App Engine resource type
- fields can be filtered without text search
- severe failures are emitted as `ERROR` or higher
- rollout checks can isolate one version cleanly

## Good Practices

- use stable event names
- include business correlation identifiers
- never log raw secrets or tokens
- separate expected warnings from real errors with correct severity

## Common Failure Modes

- mixing structured and plain-text logs inconsistently
- logging secrets or personal data accidentally
- using generic messages with no identifiers for troubleshooting

## Operational Tip

During rollout validation, always filter logs to the exact `$SERVICE_NAME` and `$VERSION_ID` first.
That reduces noise from unrelated services and older versions.


## Failure Modes to Watch

- Structured payloads are emitted under the wrong field names, so Cloud Logging cannot parse them into searchable JSON fields.
- Application log levels do not map cleanly to Cloud Logging severities, causing real errors to be buried as `INFO`.
- Log exclusion filters or sink rules remove noisy entries and accidentally hide rollout or incident evidence.
- Request and business identifiers are missing, making it impossible to correlate one failing transaction across services.

## Validation Steps

1. Trigger one successful request and one handled error, then verify both appear under the `gae_app` resource.
2. Filter on a structured field such as `jsonPayload.event` or `jsonPayload.order_id` to confirm parsing works without text search.
3. Confirm warning and failure paths land with the intended severities instead of all messages defaulting to `INFO`.
4. Review any exclusion filters or sinks that touch App Engine logs to ensure they do not drop the new fields or error events.


## Design Notes

- Standardize event names and field keys before rollout so dashboards and alerts do not depend on ad hoc log shapes.
- Map Python logger levels intentionally to Cloud Logging severities rather than assuming defaults are meaningful.
- Separate operationally useful structured fields from free-form message text so queries stay stable over time.
- Review retention, exclusions, and sinks as part of the logging design because dropped logs are an architectural decision.

## See Also

- [Logging and Monitoring](../04-logging-monitoring.md)
- [Pub/Sub](./pub-sub.md)
- [Cloud Tasks](./cloud-tasks.md)

## Sources

- [Write and view logs](https://cloud.google.com/appengine/docs/standard/writing-application-logs)
- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
