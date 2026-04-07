# Java Recipe: Cloud Tasks

Use Cloud Tasks when work should happen asynchronously but still needs retry behavior, scheduling, and an HTTP boundary you can reason about operationally.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Cloud Tasks queue]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud:google-cloud-tasks` | Queue and task management |
| Spring Web endpoint | HTTP target for task execution |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
CloudTasksClient client = CloudTasksClient.create();
Task task = Task.newBuilder()
.setHttpRequest(HttpRequest.newBuilder()
.setUrl(handlerUrl)
.setHttpMethod(HttpMethod.POST)
.setBody(ByteString.copyFromUtf8(payloadJson))
.build())
.build();
client.createTask(queuePath, task);
```

## Operational Checklist

- Keep handlers idempotent because retries are normal, not exceptional.
- Protect task endpoints so only trusted callers or service accounts can invoke them.
- Choose queue retry settings that match business semantics.
- Log queue name and task ID for investigation.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Cloud Tasks HTTP targets pointing to a path that no longer matches the Spring `@RequestMapping` or controller prefix after a refactor.
- Task payload serialization that drifts from the controller's expected JSON schema, causing retries on every delivery attempt.
- Retry behavior hidden in queue settings while the handler lacks explicit idempotency or retry-safe transaction boundaries.
- Authentication or header validation that rejects task requests because the handler expects browser-style sessions instead of service-to-service calls.

## Validation Steps

1. Create a task against the deployed service and confirm the queue target URL exactly matches the Spring Boot handler path exposed by `@RequestMapping`.
2. Submit one valid and one intentionally malformed payload to verify JSON serialization, validation, and error logging are deterministic.
3. Force the handler to return a retryable status once and confirm the queue retries without creating duplicate side effects.
4. Check application logs for task name, queue name, and correlation metadata so failed deliveries can be traced end to end.


## Design Notes

- Keep Cloud Tasks payload classes versioned and owned by the handler boundary instead of reusing unrelated web DTOs.
- Make retry expectations explicit in code and runbooks: handler status codes, idempotency keys, and queue retry policy should agree.
- Prefer dedicated Spring controllers or services for task execution so web traffic concerns do not leak into asynchronous processing.
- Log task delivery identifiers and business keys together to distinguish queue retries from application bugs.

## See Also

- [Java Recipes Index](./index.md)
- [Pub/Sub Recipe](./pub-sub.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Operations: Cron and Task Queues](../../../operations/cron-and-task-queues.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Create HTTP target tasks](https://cloud.google.com/tasks/docs/creating-http-target-tasks)
