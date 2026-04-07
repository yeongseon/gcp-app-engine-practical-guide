# Python Recipes

These recipes extend the core Python App Engine guide with service integration patterns.
Each recipe focuses on one practical capability so you can add managed dependencies without redesigning the whole app first.

## Recipe Map

```mermaid
flowchart TB
A[Python Recipes] --> B[Data]
A --> C[Messaging]
A --> D[Networking and security]
A --> E[Operations]
A --> F[Flexible runtime]
```

## Data and State Recipes

| Recipe | Use it for |
|---|---|
| [Cloud SQL](./cloud-sql.md) | relational data with managed MySQL or PostgreSQL |
| [Cloud Storage](./cloud-storage.md) | object storage for uploads and static assets |
| [Secret Manager](./secret-manager.md) | runtime secret retrieval |
| [Memorystore Redis](./memorystore-redis.md) | shared cache and transient state |
| [Firestore](./firestore.md) | document or Datastore-mode application data |

## Messaging and Background Work Recipes

| Recipe | Use it for |
|---|---|
| [Cloud Tasks](./cloud-tasks.md) | deferred HTTP work and retryable background jobs |
| [Pub/Sub](./pub-sub.md) | event-driven messaging |
| [Cron Jobs](./cron-jobs.md) | scheduled HTTP triggers |

## Networking and Security Recipes

| Recipe | Use it for |
|---|---|
| [Identity-Aware Proxy](./identity-aware-proxy.md) | user-authenticated internal apps |
| [VPC Connector](./vpc-connector.md) | private network access from standard environment |
| [Cloud Endpoints](./cloud-endpoints.md) | API gateway-style protection and OpenAPI front door |
| [Custom Domain](./custom-domain.md) | stable production hostnames and TLS |

## Operations Recipes

| Recipe | Use it for |
|---|---|
| [Cloud Logging](./cloud-logging.md) | structured application logs and filters |

## Environment Variation Recipe

| Recipe | Use it for |
|---|---|
| [Docker Flexible](./docker-flexible.md) | custom container deployment when Standard constraints do not fit |

## How to Use These Recipes

```mermaid
flowchart LR
A[Core Python guide] --> B[Select one capability]
B --> C[Apply minimal code/config change]
C --> D[Verify in one version]
D --> E[Promote to production]
```

Apply recipes incrementally.
Adding Cloud SQL, Secret Manager, Pub/Sub, and VPC access all at once makes failures harder to isolate.

## Recommended Order

1. [Cloud Logging](./cloud-logging.md)
2. [Secret Manager](./secret-manager.md)
3. Data integration recipe needed by your app
4. Messaging or background recipe needed by your app
5. Networking and access-control recipe if production architecture requires it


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

- [Python Language Guide](../index.md)
- [Configuration](../03-configuration.md)
- [Logging and Monitoring](../04-logging-monitoring.md)

## Sources

- [App Engine storage options](https://cloud.google.com/appengine/docs/standard/storage-options)
- [Run asynchronous tasks](https://cloud.google.com/appengine/docs/standard/create-appengine-tasks)
- [Schedule cron jobs](https://cloud.google.com/appengine/docs/standard/scheduling-jobs-with-cron-yaml)
