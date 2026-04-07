# .NET Recipe: Cloud Tasks

Cloud Tasks is a good fit when a web request should enqueue work and return quickly, while a trusted HTTP target performs the actual background processing with retries.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Cloud Tasks HTTP queue]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Google.Cloud.Tasks.V2` | Queue and task API client |
| ASP.NET Core endpoint | Receives task callbacks |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
CloudTasksClient client = await CloudTasksClient.CreateAsync();
var task = new Google.Cloud.Tasks.V2.Task
{
HttpRequest = new HttpRequest
{
HttpMethod = HttpMethod.Post,
Url = handlerUrl,
Body = Google.Protobuf.ByteString.CopyFromUtf8(payloadJson)
}
};
await client.CreateTaskAsync(queueName, task);
```

## Operational Checklist

- Keep task handlers idempotent.
- Authenticate task callbacks so they are not public work endpoints.
- Match retry policy to the business operation rather than defaulting blindly.
- Log queue and task identifiers for investigations.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Task creation succeeds but handlers never run when the ASP.NET Core target URL points to the wrong service, version hostname, or route path.
- JSON payloads can deserialize differently between enqueue and handler code when task bodies are serialized with inconsistent casing, encoding, or contract versions.
- Scoped services resolved incorrectly inside task processing code can leak state or fail when background execution assumes the wrong DI lifetime.
- Retries can multiply side effects if the task handler is not idempotent and does not record a stable business key.

## Validation Steps

- Deploy a fresh `$VERSION_ID`, enqueue a task, and confirm Cloud Tasks calls the intended ASP.NET Core handler URL with a `2xx` response.
- Send a known JSON payload and verify the handler deserializes it into the expected .NET type without property-name or encoding surprises.
- Force one handler failure and confirm retry behavior is visible in logs with queue name, task name, and correlation identifiers.
- Review the handler path for DI usage and confirm scoped dependencies are created per request rather than cached in singleton task services.


## Design Notes

- Build task payload DTOs deliberately and keep the serializer configuration shared between the enqueue path and the HTTP handler.
- Keep the handler as a normal ASP.NET Core endpoint so authentication, model binding, and logging stay consistent with the rest of the service.
- Resolve queue names and target URLs from configuration, but centralize task creation behind a service that enforces idempotency and headers.
- Log task name, queue, and handler result explicitly so retry storms are diagnosable during rollouts.

## See Also

- [.NET Recipes Index](./index.md)
- [Pub/Sub Recipe](./pub-sub.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Operations: Cron and Task Queues](../../../operations/cron-and-task-queues.md)
- [Best Practices: Reliability](../../../best-practices/reliability.md)

## Sources

- [Create HTTP target tasks](https://cloud.google.com/tasks/docs/creating-http-target-tasks)
