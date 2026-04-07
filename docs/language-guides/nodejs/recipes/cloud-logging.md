# Recipe: Cloud Logging

Use this recipe to emit richer application logs than plain `console.log` strings.

## Architecture

```mermaid
flowchart LR
A[Express route] --> B[Logging middleware]
B --> C[stdout JSON]
C --> D[Cloud Logging]
```

## Express Example

```javascript
import express from 'express';

const app = express();

app.get('/log-demo', (req, res) => {
console.log(JSON.stringify({
severity: 'INFO',
message: 'demo route invoked',
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION,
path: req.originalUrl
}));

res.json({ logged: true });
});
```

## Log Design Rules

- include severity
- include service and version labels
- include trace field when available
- avoid writing secrets or raw tokens

## Logs Explorer Workflow

After deployment, verify that:

- JSON fields appear as structured fields, not raw strings
- you can filter by `jsonPayload.service`
- error records are easy to isolate by severity

## Why This Matters

Good logs reduce time to answer three questions:

- what failed
- where it failed
- which version introduced the change

## Validation Command

```bash
gcloud app logs tail --service=$SERVICE_NAME --project=$PROJECT_ID
```

Use that tail during rollout verification so you can confirm the new version emits the expected JSON shape.

Check one healthy route and one failure path so severity and structure are both validated.

This keeps logging review focused on operator usefulness instead of raw volume.

!!! note
    Structured logging is most valuable during incidents, so add it before you need it.


## Failure Modes to Watch

- Structured logs emitted as plain strings, which breaks severity and field parsing in Cloud Logging.
- Request or trace IDs missing from Express middleware, making one request hard to follow across entries.
- High-volume debug logging increasing ingestion cost or hiding operational errors.
- Error handlers swallowing stack details before they reach Cloud Logging.

## Validation Steps

1. Deploy a Node.js version that writes one info log and one handled error through the normal logger.
2. Send a request with a known header or correlation value and confirm it appears in the emitted JSON payload.
3. In Logs Explorer, verify `severity`, `message`, and request context are parsed as separate fields.
4. Confirm uncaught exceptions still surface as error entries instead of only console noise.


## Design Notes

- Standardize one structured logging shape for every Express route and background handler.
- Put correlation IDs in middleware so downstream integrations reuse the same request context.
- Gate verbose logs by environment to keep production signal readable and affordable.
- Treat log field names as part of the operational contract used by alerts and saved queries.

## See Also

- [04 Logging and Monitoring](../04-logging-monitoring.md)
- [Pub/Sub](./pub-sub.md)
- [Identity-Aware Proxy](./identity-aware-proxy.md)

## Sources

- [Structured logging](https://cloud.google.com/logging/docs/structured-logging)
- [Writing and viewing logs for App Engine](https://cloud.google.com/appengine/docs/standard/writing-application-logs)
