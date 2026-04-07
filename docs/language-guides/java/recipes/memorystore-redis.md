# Java Recipe: Memorystore for Redis

Memorystore for Redis is most useful for low-latency cache lookups, short-lived coordination data, and session-like state that should not live on the instance itself.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Jedis cache client]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `redis.clients:jedis` | Redis connectivity from Java |
| VPC connector configuration | Private egress path to the Redis instance |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
JedisPool pool = new JedisPool(redisHost, redisPort);
try (Jedis jedis = pool.getResource()) {
jedis.setex(cacheKey, 300, payloadJson);
return jedis.get(cacheKey);
}
```

## Operational Checklist

- Use a VPC connector because Memorystore is a private IP service.
- Set TTLs intentionally so cache growth stays bounded.
- Do not assume Redis is a durable source of truth.
- Monitor timeout and connection errors after scaling events.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Spring Data Redis configuration that defaults to a Lettuce client against the wrong host, port, or timeout settings for Memorystore latency.
- App Engine instances deployed without the expected VPC connector or with the wrong egress mode, making Redis look intermittently unreachable.
- Session or cache serialization mismatches after a deployment, especially when Java class changes invalidate stored values.
- Connection pool exhaustion during traffic spikes because cache access is treated as free and every request performs multiple Redis round trips.

## Validation Steps

1. Deploy with the intended VPC connector and verify the service can complete a simple `SET` and `GET` against the Memorystore endpoint.
2. Restart one instance or roll a new version and confirm Spring Data Redis reconnects cleanly without long startup stalls.
3. If Redis backs Spring Session, log in once before deploy and verify session reads still work or fail in a controlled way after schema changes.
4. Watch timeout and connection metrics under concurrent load to confirm Lettuce configuration matches expected cache traffic patterns.


## Design Notes

- Keep Redis access behind a cache or session abstraction so business logic is not coupled to key format or serialization details.
- Configure Spring Data Redis and Lettuce explicitly for timeouts, pooling, and reconnect behavior instead of relying on starter defaults.
- Treat VPC connector settings as part of the Redis design, because private connectivity is not optional for Memorystore.
- Prefer portable serialization formats for cache values and sessions when rolling deployments may overlap multiple application versions.

## See Also

- [Java Recipes Index](./index.md)
- [VPC Connector Recipe](./vpc-connector.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Scaling](../../../best-practices/scaling.md)

## Sources

- [Connect to a Redis instance](https://cloud.google.com/memorystore/docs/redis/connect-redis-instance)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
