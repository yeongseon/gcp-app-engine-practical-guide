# Cron and Task Queues

Scheduled and asynchronous work should be operated as first-class production paths in App Engine, not as hidden side channels.

App Engine cron jobs and Cloud Tasks push queues let you move recurring work and retryable background processing away from user-facing request paths while preserving controlled routing and observability.

## Control Model

```mermaid
flowchart TB
    A[Cron schedule] --> B[HTTP target in App Engine]
    C[Cloud Tasks queue] --> D[Push task to App Engine handler]
    B --> E[Service and version routing]
    D --> E
    E --> F[Application logic]
```

## When to Use Each Mechanism

| Mechanism | Best fit |
|---|---|
| `cron.yaml` | Scheduled recurring jobs such as cleanup, sync, or report generation |
| Cloud Tasks push queue | Retryable asynchronous work triggered by application events |

They solve different problems:

- cron decides **when** to start work
- Cloud Tasks decides **how** to deliver and retry work safely

## cron.yaml Operations

`cron.yaml` defines schedules that invoke HTTP handlers in App Engine.

Example shape:

```yaml
cron:
    - description: nightly cleanup
      url: /internal/cron/cleanup
      schedule: every day 02:00
```

Operational considerations:

- cron handlers should be idempotent where practical
- execution time and failure logging should be obvious
- sensitive cron endpoints should not double as public handlers

Deploy cron config with:

```bash
gcloud app deploy cron.yaml \
    --project=$PROJECT_ID
```

## Cloud Tasks Push Queues

Cloud Tasks is the preferred pattern for asynchronous retryable work.

Use it for:

- sending emails after a request completes
- processing uploaded data
- fan-out tasks with bounded delivery control
- retrying transient backend failures without holding user requests open

## Task Routing

```mermaid
flowchart LR
    A[Application enqueues task] --> B[Cloud Tasks queue]
    B --> C[Push request to App Engine service]
    C --> D[Task handler]
    D --> E[Success or retry]
```

Task routing decisions include:

- which App Engine service should receive the task
- whether the task should hit a worker-only route
- how retry policy should behave for transient failures

## Handler Design Principles

Good cron and task handlers are:

- idempotent or safely repeatable
- explicit about timeout and retry expectations
- isolated from browser-facing routes
- structured in logs so operators can distinguish them from user traffic

## Operational Monitoring

Watch these signals for scheduled and background work:

- cron execution failures
- Cloud Tasks queue depth and retry count
- handler latency and error rate
- downstream saturation caused by queued work
- version-specific failures after rollout

## Safe Deployment Pattern

When changing cron handlers or task processors:

1. deploy the new version
2. verify the handler starts correctly
3. confirm routing sends background work to the intended service
4. watch logs and retry behavior before increasing traffic or workload volume

## Common Mistakes

- running long background work directly in request handlers instead of using tasks
- treating cron endpoints like ordinary public routes
- writing non-idempotent task handlers that break on retry
- forgetting to monitor queue depth and retry storms
- changing handler routing during a rollout without version-aware monitoring

!!! tip
    If a unit of work can fail transiently and should be retried, prefer Cloud Tasks over keeping a user request open and hoping the dependency recovers in time.

## Quick Audit Checklist

- `cron.yaml` is source controlled and reviewed.
- Cron handlers are isolated and observable.
- Cloud Tasks queues route to intentional worker handlers.
- Retry behavior is safe for duplicate delivery.
- Dashboards track queue depth, retries, and handler errors.

## See Also

- [Environment Management](./environment-management.md)
- [Monitoring](./monitoring.md)
- [Scaling Configuration](./scaling-configuration.md)
- [Reference: gcloud CLI Cheatsheet](../reference/gcloud-cli-cheatsheet.md)
- [Reference: Cloud Logging Queries](../reference/cloud-logging-queries.md)

## Sources

- [App Engine cron service](https://cloud.google.com/appengine/docs/standard/scheduling-jobs-with-cron-yaml)
- [Cloud Tasks documentation](https://cloud.google.com/tasks/docs)
- [Routing requests with dispatch.yaml](https://cloud.google.com/appengine/docs/standard/reference/dispatch-yaml)
