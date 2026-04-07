# Recipe: Cloud Tasks

Use this recipe to defer HTTP work from a request path instead of doing everything inline.

## Architecture

```mermaid
flowchart LR
A[User request] --> B[Express enqueue route]
B --> C[Cloud Tasks queue]
C --> D[Task callback endpoint]
```

## Express Example

```javascript
import express from 'express';
import { CloudTasksClient } from '@google-cloud/tasks';

const app = express();
const tasks = new CloudTasksClient();

app.post('/send-email', async (req, res, next) => {
try {
const parent = tasks.queuePath(process.env.GOOGLE_CLOUD_PROJECT, process.env.REGION, 'email-queue');
const task = {
httpRequest: {
httpMethod: 'POST',
url: process.env.TASK_HANDLER_URL,
headers: { 'Content-Type': 'application/json' },
body: Buffer.from(JSON.stringify(req.body)).toString('base64')
}
};

await tasks.createTask({ parent, task });
res.status(202).json({ queued: true });
} catch (error) {
next(error);
}
});
```

## Why This Helps

Cloud Tasks is useful when request latency should stay low but work still needs reliable delivery and retry behavior.

## Typical Use Cases

- sending emails after an order is accepted
- calling slow internal services outside the request path
- retrying transient failures without blocking the user response

## Validation Checklist

- queue exists in `$REGION`
- the task target URL matches the intended App Engine endpoint
- handler responses are idempotent and retry-safe
- logs include enough metadata to trace task execution

## Operational Note

Document retry policy and dead-letter behavior with the queue definition so operators know what to expect during downstream outages.

Make task payloads explicit and small enough to inspect easily during debugging.

Prefer a dedicated handler path so retries are isolated from user-facing routes.

!!! tip
    Prefer Cloud Tasks over long synchronous request handlers when the user only needs acknowledgment that work was accepted.


## Failure Modes to Watch

- Tasks targeting the wrong HTTP route, service, or region-specific hostname, so Cloud Tasks keeps retrying a handler that never existed.
- Retry backoff settings being too aggressive for downstream outages, which can multiply load instead of smoothing recovery.
- Handlers not being idempotent, so duplicate delivery or manual replay creates duplicate emails, charges, or state transitions.
- Payloads missing a deduplication key or correlation ID, which makes repeated execution hard to detect in Node.js logs.

## Validation Steps

- Enqueue one task against the intended callback route and confirm the handler log includes the queue name, task name, and deduplication or correlation key.
- Force the handler to return a retryable failure once so you can verify backoff timing and maximum retry behavior match the queue policy.
- Replay the same logical task input and confirm the Node.js handler stays safe when duplicate delivery occurs.
- Check the callback URL, service routing, and auth headers in the created task metadata rather than assuming the SDK built them correctly.


## Design Notes

- Treat task payload shape, retry policy, and callback route as one contract owned together by the queue producer and handler.
- Build idempotency into the Node.js handler from the start because Cloud Tasks delivery semantics assume retries can happen.
- Keep queue configuration close to code or documented runbooks so retry backoff changes are reviewed like application changes.
- Log task identifiers and business identifiers separately so operators can distinguish delivery issues from domain-level duplicates.

## See Also

- [Cron Jobs](./cron-jobs.md)
- [Pub/Sub](./pub-sub.md)
- [06 CI/CD](../06-ci-cd.md)

## Sources

- [Using Cloud Tasks](https://cloud.google.com/tasks/docs)
- [App Engine and task queues](https://cloud.google.com/appengine/docs/standard/services/taskqueue)
