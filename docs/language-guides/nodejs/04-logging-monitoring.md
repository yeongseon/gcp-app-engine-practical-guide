# Logging and Monitoring for Node.js

This page shows how to make an Express service observable on App Engine using Cloud Logging, structured JSON logs, and trace correlation.

The fastest improvement is to stop treating logs as plain strings and start emitting request-aware JSON records.

## Observability Flow

```mermaid
flowchart LR
A[Express request] --> B[Request middleware]
B --> C[Structured log to stdout]
C --> D[Cloud Logging]
B --> E[Trace field extraction]
E --> F[Cloud Trace correlation]
```

## Request Logging Middleware

```javascript
import express from 'express';

const app = express();

app.use((req, res, next) => {
const start = Date.now();
const traceHeader = req.header('X-Cloud-Trace-Context') || '';
const traceId = traceHeader.split('/')[0];
const projectId = process.env.GOOGLE_CLOUD_PROJECT;
const trace = traceId && projectId
? `projects/${projectId}/traces/${traceId}`
: undefined;

res.on('finish', () => {
console.log(JSON.stringify({
severity: res.statusCode >= 500 ? 'ERROR' : 'INFO',
message: 'request completed',
httpRequest: {
requestMethod: req.method,
requestUrl: req.originalUrl,
status: res.statusCode,
userAgent: req.header('user-agent'),
remoteIp: req.ip,
latency: `${(Date.now() - start) / 1000}s`
},
logging.googleapis.com/trace: trace,
labels: {
service: process.env.GAE_SERVICE || 'local',
version: process.env.GAE_VERSION || 'dev'
}
}));
});

next();
});
```

## Why JSON Logs Help

Structured logs make it easier to:

- filter by severity or label in Logs Explorer
- correlate a request log to a trace
- create metrics from log fields
- separate application fields from message text

## Logging Application Events

```javascript
app.get('/orders/:id', async (req, res) => {
console.log(JSON.stringify({
severity: 'INFO',
message: 'order lookup started',
orderId: req.params.id,
component: 'orders-controller'
}));

res.json({ orderId: req.params.id, status: 'processing' });
});
```

Keep event logs focused on decisions and failures, not every internal variable.

## Monitoring Signals to Watch

| Signal | Why it matters |
|---|---|
| Request latency | Reveals cold-start impact and backend slowness |
| Error rate | Detects regressions after deployment |
| Instance count | Explains cost and scaling behavior |
| Trace spans | Helps isolate backend dependency bottlenecks |

## Trace Correlation Pattern

```mermaid
sequenceDiagram
participant Client
participant GFE as Google Front End
participant App as Express app
participant Logs as Cloud Logging
Client->>GFE: HTTP request
GFE->>App: Add X-Cloud-Trace-Context
App->>Logs: JSON log with trace field
Logs-->>App: Correlated request record
```

Cloud Trace correlation works best when the log entry includes the fully qualified trace resource name.

## Minimal Error Logging Pattern

```javascript
app.use((err, req, res, next) => {
console.error(JSON.stringify({
severity: 'ERROR',
message: 'unhandled request error',
errorName: err.name,
errorMessage: err.message,
path: req.originalUrl
}));

res.status(500).json({ message: 'internal server error' });
});
```

Do not expose stack traces to clients. Put operational detail in logs, not responses.

## Practical Monitoring Workflow

1. Tail logs after each deployment.
2. Open Logs Explorer and verify JSON fields are parsed as structured data.
3. Filter by version label after rollout.
4. Check latency and error dashboards for regressions.
5. Use trace correlation when one endpoint becomes slow.

!!! tip
    If you only change one thing, change your logs from free-form strings to JSON with severity, service, version, and trace fields.

## See Also

- [03 Configuration](./03-configuration.md)
- [05 Infrastructure as Code](./05-infrastructure-as-code.md)
- [Cloud Logging Recipe](./recipes/cloud-logging.md)
- [Pub/Sub Recipe](./recipes/pub-sub.md)

## Sources

- [Writing and viewing logs for App Engine](https://cloud.google.com/appengine/docs/standard/writing-application-logs)
- [Structured logging](https://cloud.google.com/logging/docs/structured-logging)
- [Trace overview](https://cloud.google.com/trace/docs/overview)
