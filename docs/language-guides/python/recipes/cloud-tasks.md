# Recipe: Offload Background HTTP Work with Cloud Tasks

Cloud Tasks is the main way to move retryable background HTTP work out of a request path.
Use it when a user request should enqueue work quickly and let another handler process the job asynchronously.

## Good Use Cases

- sending emails after a user action
- recalculating derived data
- calling slow downstream APIs outside the user request path
- serializing retryable HTTP callbacks

## Flow

```mermaid
sequenceDiagram
participant User as Client
participant App as Flask App
participant Tasks as Cloud Tasks
participant Worker as Task Handler

User->>App: Request
App->>Tasks: Create task
App-->>User: Fast response
Tasks->>Worker: HTTP callback
```

## Python Example

```python
from google.cloud import tasks_v2

client = tasks_v2.CloudTasksClient()


def enqueue(queue_path: str, url: str) -> None:
    client.create_task(
        parent=queue_path,
        task={
            "http_request": {
                "http_method": tasks_v2.HttpMethod.POST,
                "url": url,
            }
        },
    )
```

## Queue Design Notes

Define separate queues for workloads with different latency, retry, or priority expectations.
Mixing all asynchronous work into one queue makes operational tuning harder.

## Design Guidance

- keep handlers idempotent because retries are normal
- separate user-facing endpoints from task-processing endpoints
- log task identifiers for retry and failure investigations

## Validation Checklist

- the queue exists in the expected region
- the task target URL is correct for the receiving service
- retries do not create duplicate side effects
- logs identify task execution clearly enough for debugging

## Verification

```bash
gcloud tasks queues list --project=$PROJECT_ID --location=$REGION
```

## Common Failure Modes

- task handlers that are not idempotent
- background work that should really be event fan-out via Pub/Sub
- hidden dependencies on user-session context that do not exist in async execution


## Failure Modes to Watch

- Tasks are enqueued to the wrong queue, region, or target URL after a service rename or routing change.
- Retry configuration and dispatch deadline settings do not match handler behavior, so work times out and retries unnecessarily.
- The worker assumes exactly-once execution, but duplicate delivery creates repeated side effects during retry storms.
- Authentication headers or service account settings for the HTTP target are missing, causing every dispatch to fail with 401 or 403.

## Validation Steps

1. Enqueue a task into the intended queue and confirm it dispatches to the correct App Engine URL, service, and handler.
2. Force one handler failure and verify the retry count, backoff behavior, and dispatch deadline match the queue policy.
3. Re-run the same task payload or allow a retry to prove the handler remains safe under duplicate delivery.
4. Inspect Cloud Tasks execution logs and application logs together to confirm task names, response codes, and latency are traceable.


## Design Notes

- Model queue boundaries around retry policy, latency budget, and downstream dependency behavior instead of grouping all async work together.
- Keep task handlers idempotent and explicit about auth because retries and delegated execution are normal, not exceptional.
- Align task deadline, rate limit, and backoff settings with the actual workload rather than default queue values.
- Log task name, queue, attempt count, and business key so replay and incident analysis stay practical.

## See Also

- [Cron Jobs](./cron-jobs.md)
- [Pub/Sub](./pub-sub.md)
- [Logging and Monitoring](../04-logging-monitoring.md)

## Sources

- [Run asynchronous tasks](https://cloud.google.com/appengine/docs/standard/create-appengine-tasks)
- [Cloud Tasks documentation](https://cloud.google.com/tasks/docs)
