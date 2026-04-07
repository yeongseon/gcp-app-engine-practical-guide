# .NET Recipes

These recipes extend the base ASP.NET Core deployment flow with common Google Cloud integrations used by App Engine Flexible services.

## Recipe Workflow

```mermaid
flowchart LR
A[Working ASP.NET Core service] --> B[Add one integration]
B --> C[Grant IAM and configure network]
C --> D[Deploy named version]
D --> E[Validate before promotion]
```

## Recipes Included

| Recipe | Focus |
|---|---|
| [Cloud SQL](./cloud-sql.md) | PostgreSQL connectivity with Npgsql |
| [Cloud Storage](./cloud-storage.md) | Object upload and retrieval |
| [Secret Manager](./secret-manager.md) | Runtime secret loading |
| [Cloud Tasks](./cloud-tasks.md) | Deferred HTTP task execution |
| [Pub/Sub](./pub-sub.md) | Event publishing and service decoupling |
| [Memorystore for Redis](./memorystore-redis.md) | Distributed caching with StackExchange.Redis |
| [Firestore](./firestore.md) | Document-oriented data access |
| [Cloud Logging](./cloud-logging.md) | Structured operational logs |
| [VPC Connector](./vpc-connector.md) | Private network egress |
| [Docker Flexible](./docker-flexible.md) | Custom Docker packaging |

## Usage Guidance

- Introduce one new dependency at a time.
- Keep runtime, IAM, and network changes explicit in release notes.
- Use a fresh `$VERSION_ID` for integration changes so rollback remains obvious.
- Prefer managed Google Cloud services over container-side stateful components.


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

- [.NET Guide Index](../index.md)
- [.NET Runtime Reference](../dotnet-runtime.md)
- [Configuration](../03-configuration.md)
- [Platform: Networking](../../../platform/networking.md)
- [Best Practices: Security](../../../best-practices/security.md)

## Sources

- [App Engine .NET documentation](https://cloud.google.com/dotnet/docs/getting-started/hosting-on-appengine)
- [Google Cloud .NET client libraries](https://cloud.google.com/dotnet/docs/reference)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
