# Recipe: Memorystore for Redis

Use this recipe to add a low-latency cache to App Engine through private networking.

## Architecture

```mermaid
flowchart LR
A[Express app] --> B[Serverless VPC Access connector]
B --> C[Memorystore Redis]
```

## Express Example

```javascript
import express from 'express';
import Redis from 'ioredis';

const app = express();
const redis = new Redis({
host: process.env.REDIS_HOST,
port: Number(process.env.REDIS_PORT || '6379')
});

app.get('/cache/:key', async (req, res, next) => {
try {
const value = await redis.get(req.params.key);
res.json({ key: req.params.key, value });
} catch (error) {
next(error);
}
});
```

## Required App Engine Setting

```yaml
vpc_access_connector:
  name: projects/$PROJECT_ID/locations/$REGION/connectors/$VPC_CONNECTOR
```

## Why the Connector Matters

Memorystore uses private IP connectivity, so App Engine needs a VPC connector for egress.

## Common Cache Uses

- response caching for expensive reads
- session or token lookup acceleration
- short-lived computed results

## Validation Checklist

- the connector is deployed in the correct `$REGION`
- firewall and route behavior allow Redis connectivity
- the app handles Redis outages gracefully
- cache misses still produce correct results

## Operational Note

Track cache hit rate and backend latency together so you can tell whether Redis is actually reducing work for the primary datastore.

If latency does not improve, revisit key design and cache expiry strategy.

Keep a clear fallback path so cache failures degrade performance, not correctness.

!!! note
    Redis should improve latency, not become your only source of truth.
    Keep the application correct even when the cache is empty.


## Failure Modes to Watch

- Swapping between `ioredis` and `redis` client examples without adjusting connection or retry settings, which changes failure behavior in subtle ways.
- App Engine reaching Redis without a correctly attached VPC connector, so every cache operation times out even though the instance is healthy.
- Reconnect logic turning a short Redis outage into a storm of retries or blocked requests inside the Node.js process.
- Cache keys or TTL strategy masking stale data problems because operators only measure Redis reachability, not cache correctness.

## Validation Steps

- Verify the service can read and write one known key through the deployed VPC connector path, not just from a local script.
- Restart or temporarily block Redis to observe how the chosen Node.js client reconnects and whether requests fail fast or hang.
- Exercise a cache miss and a cache hit for the same endpoint so application correctness is confirmed independently of Redis availability.
- Review logs for connector reachability, reconnect attempts, and backend fallback behavior to make cache incidents diagnosable.


## Design Notes

- Pick one Redis client library intentionally and document its retry, offline queue, and timeout semantics for the team.
- Keep the source-of-truth datastore path healthy so Redis failures degrade latency before they degrade correctness.
- Tune reconnect behavior for App Engine request handling rather than accepting library defaults meant for long-lived worker processes.
- Treat VPC connector attachment as part of the cache contract because private reachability is required, not optional.

## See Also

- [VPC Connector](./vpc-connector.md)
- [Firestore](./firestore.md)
- [03 Configuration](../03-configuration.md)

## Sources

- [Connecting to Redis from App Engine](https://cloud.google.com/memorystore/docs/redis/connect-redis-instance-app-engine)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
