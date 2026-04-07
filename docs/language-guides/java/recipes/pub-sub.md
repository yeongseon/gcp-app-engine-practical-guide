# Java Recipe: Pub/Sub

Pub/Sub is a good fit when your Java service should publish events for other systems without synchronous coupling to those consumers.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Pub/Sub publisher]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud:google-cloud-pubsub` | Topic publishing and subscriber APIs |
| JSON serializer | Stable event envelope format |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
Publisher publisher = Publisher.newBuilder(topicName).build();
PubsubMessage message = PubsubMessage.newBuilder()
.setData(ByteString.copyFromUtf8(jsonPayload))
.putAttributes("eventType", "order-created")
.build();
ApiFuture<String> messageId = publisher.publish(message);
```

## Operational Checklist

- Define an explicit event schema before publishing broadly.
- Include event type, version, and trace metadata in attributes or payload.
- If consuming privately hosted subscribers, document the networking boundary separately.
- Treat publish confirmation and dead-letter strategy as operational concerns, not afterthoughts.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Spring Cloud GCP Pub/Sub binder settings that point to the wrong topic or subscription names for the active environment.
- Ack mode configuration that leaves messages unacked on success or acks them before the application has finished durable processing.
- Message converter mismatches that serialize publisher payloads one way but deserialize subscriber payloads into the wrong Java type.
- Ordering keys or attributes omitted by the publisher, breaking downstream consumers that rely on event metadata for routing.

## Validation Steps

1. Publish a sample event from the deployed service and confirm the expected topic, attributes, and payload format are visible to a subscriber.
2. Run one subscriber path with successful processing and verify the configured ack mode removes the message exactly when expected.
3. Trigger one processing failure and confirm the message is redelivered or dead-lettered according to binder and subscription settings.
4. Inspect logs for message ID, ordering key, and event type so publish or consume issues can be correlated across services.


## Design Notes

- Keep event envelopes versioned and converter-friendly so Spring Cloud GCP bindings remain predictable across service upgrades.
- Choose ack mode based on business durability requirements, not convenience; binder defaults may not match your failure semantics.
- Separate publisher concerns from subscriber concerns in configuration so topic naming and subscription tuning do not become coupled.
- Preserve trace and event metadata in headers or attributes because Pub/Sub troubleshooting depends on correlating messages across systems.

## See Also

- [Java Recipes Index](./index.md)
- [Cloud Tasks Recipe](./cloud-tasks.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Platform: Services and Versions](../../../platform/services-and-versions.md)
- [Best Practices: Deployment](../../../best-practices/deployment.md)

## Sources

- [Publish and receive messages with client libraries](https://cloud.google.com/pubsub/docs/publish-receive-messages-client-library)
