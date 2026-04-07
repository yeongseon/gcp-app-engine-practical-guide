# Java Recipes

Use these recipes after the base Java deployment flow is already working. Each recipe focuses on one integration boundary so you can add managed services without losing clarity around IAM, networking, startup, and rollback behavior.

## Recipe Flow

```mermaid
flowchart LR
A[Working Java service] --> B[Add one managed service]
B --> C[Configure IAM and runtime settings]
C --> D[Deploy a named version]
D --> E[Validate integration before promotion]
```

## Recipes Included

| Recipe | Focus |
|---|---|
| [Cloud SQL](./cloud-sql.md) | JDBC connectivity with the Cloud SQL connector and HikariCP |
| [Cloud Storage](./cloud-storage.md) | Object upload and retrieval |
| [Secret Manager](./secret-manager.md) | Runtime secret lookup |
| [Cloud Tasks](./cloud-tasks.md) | Deferred HTTP task execution |
| [Pub/Sub](./pub-sub.md) | Topic publishing and event handoff |
| [Memorystore for Redis](./memorystore-redis.md) | Low-latency cache usage via Jedis |
| [Firestore](./firestore.md) | Document database integration |
| [Cloud Logging](./cloud-logging.md) | Structured operational logging |
| [VPC Connector](./vpc-connector.md) | Private egress to internal dependencies |
| [Docker Flexible](./docker-flexible.md) | Custom container deployment |

## How to Use These Recipes

- Add one integration at a time.
- Deploy a new `$VERSION_ID` for each meaningful dependency change.
- Validate IAM, network, and startup behavior before moving traffic.
- Document which recipes are required per service so operators know the blast radius of a rollback.


## Selection Matrix

| If you need... | Start with |
|---|---|
| relational transactions | Cloud SQL |
| durable file storage | Cloud Storage |
| runtime secrets | Secret Manager |
| deferred HTTP work | Cloud Tasks |
| event fan-out | Pub/Sub |
| low-latency cache | Memorystore for Redis |
| document storage | Firestore |
| better operational evidence | Cloud Logging |
| private backend egress | VPC Connector |
| full container control | Docker Flexible |

## Before You Add a Recipe

- Confirm the base service already deploys cleanly.
- Add one dependency per release when possible.
- Record required IAM roles and network paths with the service documentation.
- Decide how operators will validate the dependency after deployment.

## Common Integration Mistakes

- adding multiple managed services in one rollout and losing failure isolation
- hardcoding connection details in source code
- ignoring how autoscaling changes connection counts and retry behavior
- forgetting that rollback also removes the new dependency path

!!! tip
    The safest recipe rollout is the one with a clear validation plan and a boring rollback story.

## See Also

- [Java Guide Index](../index.md)
- [Java Runtime Reference](../java-runtime.md)
- [Configuration](../03-configuration.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Security](../../../best-practices/security.md)

## Sources

- [App Engine Java documentation](https://cloud.google.com/appengine/docs/standard/java-gen2)
- [Google Cloud Java client libraries](https://cloud.google.com/java/docs/reference)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
