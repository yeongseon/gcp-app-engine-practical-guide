# Node.js Recipes

Use these recipes when your Express service already deploys successfully and you need to integrate with specific Google Cloud capabilities.

Each recipe keeps the same App Engine contract: fast startup, configuration through environment variables, and stateless request handling where possible.

## Recipe Map

```mermaid
flowchart TB
A[Node.js Recipes] --> B[Data]
A --> C[Messaging]
A --> D[Security]
A --> E[Networking]
A --> F[Delivery]
```

| Recipe | Use it for |
|---|---|
| [Cloud SQL](./cloud-sql.md) | Relational database access |
| [Cloud Storage](./cloud-storage.md) | File upload and object serving |
| [Secret Manager](./secret-manager.md) | Loading secrets safely |
| [Cloud Tasks](./cloud-tasks.md) | Deferred HTTP work |
| [Pub/Sub](./pub-sub.md) | Event publishing and push delivery |
| [Memorystore Redis](./memorystore-redis.md) | Low-latency cache through private networking |
| [Firestore](./firestore.md) | Document data store |
| [Cloud Logging](./cloud-logging.md) | Structured application logs |
| [Identity-Aware Proxy](./identity-aware-proxy.md) | Google-authenticated internal apps |
| [VPC Connector](./vpc-connector.md) | Private egress to VPC resources |
| [Cloud Endpoints](./cloud-endpoints.md) | Managed API gateway in front of services |
| [Cron Jobs](./cron-jobs.md) | Scheduled HTTP execution |
| [Custom Domain](./custom-domain.md) | Service hostname mapping patterns |
| [Docker Flexible](./docker-flexible.md) | Flexible environment with a Dockerfile |

## How to Use the Recipes

1. Start from the smallest working Express deployment.
2. Add one dependency or platform feature at a time.
3. Redeploy with a new `$VERSION_ID`.
4. Verify logs, health, and target service behavior before stacking the next integration.

## Shared Express Baseline

```javascript
import express from 'express';

const app = express();
app.use(express.json());

app.get('/healthz', (req, res) => {
res.status(200).json({ status: 'ok' });
});

export default app;
```

## Recipe Selection Guide

| If you need... | Start here |
|---|---|
| application secrets | [Secret Manager](./secret-manager.md) |
| a managed SQL backend | [Cloud SQL](./cloud-sql.md) |
| a cache inside private networking | [Memorystore Redis](./memorystore-redis.md) |
| asynchronous HTTP processing | [Cloud Tasks](./cloud-tasks.md) |
| scheduled calls | [Cron Jobs](./cron-jobs.md) |
| API edge governance | [Cloud Endpoints](./cloud-endpoints.md) |

!!! note
    Recipes are integration patterns, not a reason to skip the main tutorials.
    Read the runtime, configuration, and logging pages first so you can debug integration problems faster.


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

- [Node.js Track Overview](../index.md)
- [03 Configuration](../03-configuration.md)
- [04 Logging and Monitoring](../04-logging-monitoring.md)
- [Node.js Runtime Reference](../nodejs-runtime.md)

## Sources

- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [App Engine documentation](https://cloud.google.com/appengine/docs)
