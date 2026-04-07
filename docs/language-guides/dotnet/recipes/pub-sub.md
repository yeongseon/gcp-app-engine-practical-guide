# .NET Recipe: Pub/Sub

Pub/Sub lets an ASP.NET Core service publish events without synchronously coupling the request path to downstream consumers.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Pub/Sub topic]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Google.Cloud.PubSub.V1` | Publisher and subscriber APIs |
| JSON serializer | Event payload shape |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
PublisherClient publisher = await PublisherClient.CreateAsync(topicName);
string messageId = await publisher.PublishAsync(jsonPayload);
```

## Operational Checklist

- Define event envelopes deliberately before multiple services depend on them.
- Include version and event type metadata in the payload or attributes.
- Log publish failures with topic information and correlation data.
- Prefer asynchronous delivery for integration boundaries that should not block user requests.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Creating `PublisherClient` or `SubscriberClient` per message wastes channels and threads that should be reused across the ASP.NET Core process.
- Push subscriptions can return repeated delivery failures when the ASP.NET Core endpoint is missing expected authentication or audience validation.
- Message deserialization bugs surface late when JSON payloads evolve but subscribers still bind to older .NET DTO shapes.
- Ordering, ack deadlines, or duplicate delivery assumptions can break handlers that are written as if Pub/Sub were a synchronous queue.

## Validation Steps

- Deploy a fresh `$VERSION_ID`, publish a known message, and confirm the expected topic and subscription activity appears in logs.
- Verify the subscriber or push endpoint can deserialize the message body into the intended .NET contract and reject malformed payloads clearly.
- If push delivery is used, confirm the ASP.NET Core endpoint enforces the expected authentication and still returns `2xx` for valid Pub/Sub calls.
- Publish duplicate or retried messages on purpose and confirm handlers remain idempotent under normal Pub/Sub delivery semantics.


## Design Notes

- Reuse long-lived `PublisherClient` and `SubscriberClient` instances so channel management stays efficient inside the ASP.NET Core host.
- Define event envelopes and .NET DTO versioning rules explicitly before multiple services depend on the topic.
- Treat push endpoint authentication and message validation as part of the subscription contract, not optional middleware.
- Document subscriber ownership and dead-letter expectations so operational responsibility is clear when messages fail repeatedly.

## See Also

- [.NET Recipes Index](./index.md)
- [Cloud Tasks Recipe](./cloud-tasks.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Platform: Services and Versions](../../../platform/services-and-versions.md)
- [Best Practices: Deployment](../../../best-practices/deployment.md)

## Sources

- [Publish and receive messages with client libraries](https://cloud.google.com/pubsub/docs/publish-receive-messages-client-library)
