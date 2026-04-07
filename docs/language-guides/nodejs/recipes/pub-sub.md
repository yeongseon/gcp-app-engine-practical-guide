# Recipe: Pub/Sub

Use this recipe to publish events from Express and process them with push delivery or downstream consumers.

## Architecture

```mermaid
flowchart LR
A[Express app] --> B[Pub/Sub topic]
B --> C[Push subscription]
C --> D[App Engine endpoint]
```

## Publish Example

```javascript
import express from 'express';
import { PubSub } from '@google-cloud/pubsub';

const app = express();
const pubsub = new PubSub();

app.post('/events', express.json(), async (req, res, next) => {
try {
const data = Buffer.from(JSON.stringify(req.body));
const messageId = await pubsub.topic('orders').publishMessage({ data });
res.status(202).json({ messageId });
} catch (error) {
next(error);
}
});
```

## Push Handler Example

```javascript
app.post('/pubsub/orders', express.json(), (req, res) => {
const payload = Buffer.from(req.body.message.data, 'base64').toString('utf8');
console.log(JSON.stringify({ severity: 'INFO', message: 'pubsub event received', payload }));
res.status(204).send();
});
```

## Operational Notes

- validate push authentication when the endpoint is protected
- keep handlers idempotent because delivery can retry
- log message IDs for correlation

## Good Event Shapes

Use Pub/Sub for events such as:

- `order.created`
- `invoice.generated`
- `user.profile.updated`

Keep payloads small, explicit, and versioned if multiple consumers depend on them.

## Validation Checklist

- the topic exists in `$PROJECT_ID`
- publish permissions are granted to the service account
- push handlers return success only after processing completes
- logs include message IDs or event IDs

## Operational Note

Write consumers so they can safely process the same event more than once.


## Failure Modes to Watch

- Push subscriptions failing authentication because the App Engine endpoint does not verify the expected Pub/Sub push token or service account identity.
- Subscription filter syntax dropping messages unexpectedly, which makes the publisher look healthy while consumers see nothing.
- Ordering keys being published inconsistently, so consumers assume ordering that Pub/Sub never promised.
- Push handlers returning success before Node.js processing is actually complete, which hides lost work until downstream data drifts.

## Validation Steps

- Publish one event that should match the subscription filter and one that should not, then confirm only the intended message reaches the push handler.
- Verify push authentication by checking the token or caller identity your Node.js endpoint expects before accepting the message.
- Send an ordered sequence with the same ordering key and confirm the consumer behavior matches the topic and subscription ordering configuration.
- Inspect logs for topic, subscription, message ID, and ordering key so delivery issues can be traced across publish and consume paths.


## Design Notes

- Keep event schemas versioned and small so multiple Node.js consumers can evolve without hidden coupling.
- Make push handlers idempotent and acknowledge only after side effects are durable enough to survive retries.
- Use ordering keys only when the business workflow truly depends on ordered processing and you can keep key assignment consistent.
- Treat subscription filters as production logic and test them with representative messages before rollout.

## See Also

- [Cloud Tasks](./cloud-tasks.md)
- [Cloud Logging](./cloud-logging.md)
- [04 Logging and Monitoring](../04-logging-monitoring.md)

## Sources

- [Pub/Sub documentation](https://cloud.google.com/pubsub/docs)
- [Receiving push subscriptions](https://cloud.google.com/pubsub/docs/push)
