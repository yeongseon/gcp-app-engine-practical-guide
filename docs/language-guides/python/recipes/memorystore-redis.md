# Recipe: Add Redis Caching with Memorystore

Memorystore for Redis is the standard shared-cache option for App Engine workloads that need low-latency transient state.
Use it for cache entries, rate-limit counters, and other data you can rebuild.

## Good Use Cases

- response caching for expensive reads
- shared counters or rate limits
- short-lived session-like state when externalizing from process memory

## Connectivity Model

```mermaid
flowchart LR
A[App Engine standard service] --> B[Serverless VPC Access]
B --> C[Memorystore Redis]
```

## Python Example

```python
import redis

client = redis.Redis(host="10.0.x.x", port=6379)


def cache_health() -> bool:
    return bool(client.ping())
```

## Network Requirement

Because Memorystore is a private service, App Engine Standard normally reaches it through Serverless VPC Access.
That means the Redis decision is also a networking decision, not only a caching decision.

## Important Notes

- App Engine Standard reaches Memorystore through Serverless VPC Access.
- Treat Redis as cache or transient state, not your only system of record.
- Timeouts and connection reuse matter during burst scaling.

## Validation Checklist

- Redis instance exists in the target region
- VPC connector is healthy and correctly attached
- application logs show successful ping or set/get operations
- failure of the cache path does not break core data integrity

## Typical Patterns

| Pattern | Example |
|---|---|
| cache-aside | cache popular database reads |
| counters | request or user rate tracking |
| short-lived state | temporary tokens or workflow state |

## Verification

```bash
gcloud redis instances list --region=$REGION --project=$PROJECT_ID
```

## Common Failure Modes

- forgetting the VPC connector requirement
- storing irreplaceable state in Redis alone
- no timeout strategy when the cache backend becomes slow

## Operational Tip

Expose cache hit, miss, and failure counts in logs or metrics so the team can tell whether Redis is helping or just adding complexity.


## Failure Modes to Watch

- The service deploys without a VPC connector or with the wrong region, so Redis is unreachable even though the instance exists.
- Client timeout and retry settings are too loose, causing request threads to stall when Redis becomes slow.
- `maxmemory` eviction policy removes keys the application assumed would persist, creating inconsistent cache behavior.
- Connection pools or startup pings overwhelm Redis during bursts because every instance opens new connections at once.

## Validation Steps

1. Verify the App Engine service is attached to the intended VPC connector and can successfully ping the Redis instance.
2. Run a set/get cycle under normal traffic and then simulate a timeout path to confirm the app degrades gracefully without cache dependency.
3. Review Redis memory usage and eviction policy so cache entries disappear in the way the application expects.
4. Inspect connection counts and latency during a short scale-up event to confirm client pooling is not the bottleneck.


## Design Notes

- Treat Redis as a performance optimization, not a source of truth, so eviction and outages do not corrupt business state.
- Keep connector choice, timeout values, and connection pool sizing explicit because caching failures often look like app failures.
- Match key TTL and eviction policy to the actual workload instead of leaving cache survival to defaults.
- Expose cache hit, miss, timeout, and fallback signals so the team can judge whether Memorystore is helping.

## See Also

- [VPC Connector](./vpc-connector.md)
- [Firestore](./firestore.md)
- [Cloud Logging](./cloud-logging.md)

## Sources

- [Caching data with Memorystore](https://cloud.google.com/appengine/docs/standard/using-memorystore)
- [Connect to a Redis instance from App Engine standard environment](https://cloud.google.com/memorystore/docs/redis/connect-redis-instance-standard)
