# .NET Recipe: Memorystore for Redis

Use Memorystore for Redis for low-latency cache lookups and ephemeral shared state that should live outside the application process and instance filesystem.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Redis cache]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `StackExchange.Redis` | Redis connectivity |
| VPC network path | Required private access to Redis instance |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
ConnectionMultiplexer redis = await ConnectionMultiplexer.ConnectAsync($"{host}:{port}");
IDatabase cache = redis.GetDatabase();
await cache.StringSetAsync(cacheKey, jsonPayload, TimeSpan.FromMinutes(5));
string? value = await cache.StringGetAsync(cacheKey);
```

## Operational Checklist

- Use a VPC connector or equivalent private routing design because Redis is private IP based.
- Set TTLs for cache entries intentionally.
- Do not treat Redis as the source of truth.
- Watch connection counts and timeout behavior after scaling changes.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Creating a new `StackExchange.Redis.ConnectionMultiplexer` per operation causes avoidable socket churn and timeout spikes under load.
- Redis lookups fail only after deployment when the App Engine service is missing the correct VPC connector or the connector points at the wrong network path.
- `IDistributedCache` registrations can appear healthy while using the wrong instance endpoint, database number, or serialization strategy.
- Cache stampedes and long synchronous waits can amplify latency when Redis becomes slow or briefly unavailable.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm the service can set and read back a known cache key through `IDistributedCache` or `IDatabase`.
- Verify the deployed service reaches Redis over the intended VPC connector path by checking successful private IP connectivity in logs.
- Restart traffic or scale instances and confirm the shared multiplexer survives normal load without a burst of connection timeout errors.
- Test cache expiration with a short TTL so you know stale entries age out as expected in the ASP.NET Core cache layer.


## Design Notes

- Register one shared `ConnectionMultiplexer` and build higher-level cache services on top of it instead of creating ad hoc Redis clients.
- Keep Redis endpoint, port, and database settings explicit in options so `IDistributedCache` and direct Redis usage stay aligned.
- Treat the VPC connector as part of the cache design, because the application configuration is incomplete if private routing is undocumented.
- Design cache keys, TTLs, and fallback behavior deliberately so Redis outages degrade predictably rather than breaking request handlers outright.

## See Also

- [.NET Recipes Index](./index.md)
- [VPC Connector Recipe](./vpc-connector.md)
- [Cloud Logging Recipe](./cloud-logging.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Scaling](../../../best-practices/scaling.md)

## Sources

- [Connect to a Redis instance](https://cloud.google.com/memorystore/docs/redis/connect-redis-instance)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
