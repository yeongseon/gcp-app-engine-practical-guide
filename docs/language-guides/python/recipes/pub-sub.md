# Recipe: Publish and Consume Events with Pub/Sub

Pub/Sub is a better fit than request-coupled work when you need event fan-out, decoupled producers and consumers, or multi-service integration.
App Engine can publish messages and can receive push subscriptions over HTTP.

## Good Use Cases

- broadcasting business events to multiple consumers
- integrating analytics, notification, and processing paths from one producer
- decoupling service boundaries across teams

## Event Flow

```mermaid
flowchart LR
A[Flask service] --> B[Pub/Sub topic]
B --> C[Push subscription]
C --> D[App Engine handler]
```

## Python Publish Example

```python
from google.cloud import pubsub_v1

publisher = pubsub_v1.PublisherClient()
topic_path = publisher.topic_path("$PROJECT_ID", "orders")


def publish_order(order_id: str) -> None:
    publisher.publish(topic_path, order_id.encode("utf-8"))
```

## Subscription Direction

For App Engine consumers, push subscriptions are often simpler than building a separate pull worker.
Make sure the receiving endpoint validates that the request is really from the expected subscription path.

## Design Guidance

- use Pub/Sub for decoupling and fan-out
- use Cloud Tasks when you need one controlled HTTP target with strong retry semantics
- validate push-subscription authentication before trusting payloads

## Validation Checklist

- topic exists in the intended project
- producer identity can publish successfully
- subscription target endpoint returns the correct success code
- logs show message IDs or business correlation keys

## Typical Patterns

| Pattern | Example |
|---|---|
| fan-out | one event triggers analytics and notifications |
| decoupling | producer publishes without waiting for downstream completion |
| async integration | internal services consume business events independently |

## Verification

```bash
gcloud pubsub topics list --project=$PROJECT_ID
gcloud pubsub subscriptions list --project=$PROJECT_ID
```

## Common Failure Modes

- using Pub/Sub when ordered single-target task execution is actually needed
- missing auth checks on push endpoints
- lacking message identifiers in logs during incident review

## Operational Tip

Define message schema expectations early and keep them versioned.
Event contracts drift quickly when multiple services publish and consume independently.


## Failure Modes to Watch

- Push subscriptions call the endpoint without the expected authentication configuration, so the handler cannot trust incoming requests.
- Subscriptions expire, detach, or are recreated with different settings, leaving publishers healthy but consumers silently idle.
- Message ordering is assumed in the application even though ordering keys or subscription settings are not configured.
- Ack deadline settings do not match handler latency, so messages are redelivered while the first attempt is still running.

## Validation Steps

1. Publish a test message and confirm the intended topic, subscription, and App Engine push endpoint all receive it.
2. Verify the push endpoint accepts authenticated requests from Pub/Sub and rejects an unsigned imitation request.
3. Send messages with and without ordering expectations to confirm the application does not rely on unsupported delivery order.
4. Delay one handler on purpose and review redelivery behavior to ensure ack deadline and retry settings fit the workload.


## Design Notes

- Use Pub/Sub when you need event distribution and loose coupling, not when one controlled HTTP worker is the real requirement.
- Keep topic names, schema expectations, ordering assumptions, and push auth rules documented as one event contract.
- Design consumers to tolerate redelivery and independent scaling because delivery is at-least-once by default.
- Log message ID, subscription, and business key so dead-letter or replay analysis remains practical.

## See Also

- [Cloud Tasks](./cloud-tasks.md)
- [Cloud Logging](./cloud-logging.md)
- [Services and Versions](../../../platform/services-and-versions.md)

## Sources

- [Write and respond to Pub/Sub messages](https://cloud.google.com/appengine/docs/standard/writing-and-responding-to-pub-sub-messages)
- [Use Pub/Sub with App Engine](https://cloud.google.com/pubsub/docs/app-engine-writing-and-responding-to-pub-sub-messages)
