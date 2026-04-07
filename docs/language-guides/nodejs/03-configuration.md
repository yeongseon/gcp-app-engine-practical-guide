# App Engine Configuration for Node.js

This page explains how to use `app.yaml` to shape runtime behavior for an Express service on App Engine Standard.

For Node.js workloads, the most common knobs are runtime selection, entrypoint behavior, static handlers, environment variables, and scaling settings.

## Configuration Surface Overview

```mermaid
flowchart LR
A[app.yaml] --> B[Runtime]
A --> C[Handlers]
A --> D[Environment variables]
A --> E[Scaling]
A --> F[Network and service identity]
```

## Example `app.yaml`

```yaml
runtime: nodejs22
service: api
entrypoint: npm start

handlers:
  - url: /assets
    static_dir: public/assets
    secure: always

  - url: /favicon.ico
    static_files: public/favicon.ico
    upload: public/favicon.ico
    secure: always

env_variables:
  NODE_ENV: production
  LOG_LEVEL: info
  FEATURE_FLAG_CHECKOUT_V2: "false"

automatic_scaling:
  min_instances: 1
  max_instances: 10
  target_cpu_utilization: 0.65
  target_throughput_utilization: 0.7
```

## Runtime and Entrypoint

- `runtime` chooses the Node.js runtime family used by App Engine.
- `entrypoint` overrides the default startup command when you want something other than the runtime default.
- `service` controls which App Engine service receives the deployed version.

Use `entrypoint: npm start` when your `package.json` already defines the correct startup command.

## Static Handlers and Express Routes

Static handlers let App Engine serve specific paths directly from files instead of routing every request through Express.

```mermaid
flowchart LR
A[Request /assets/logo.svg] --> B[App Engine static handler]
C[Request /api/orders] --> D[Express application]
```

This split helps with:

- lower app overhead for immutable assets
- simpler cache and path behavior
- clearer separation between static content and application routes

Use Express for dynamic routes and use `handlers` for straightforward static asset mapping.

## Environment Variable Strategy

Use `env_variables` for non-secret deployment configuration.

Good examples:

- `NODE_ENV`
- feature flags
- log level
- names of other services

Do **not** place secrets directly in `app.yaml` committed to source control. Use Secret Manager and inject or fetch values at runtime.

```javascript
const config = {
nodeEnv: process.env.NODE_ENV || 'development',
logLevel: process.env.LOG_LEVEL || 'info',
featureCheckoutV2: process.env.FEATURE_FLAG_CHECKOUT_V2 === 'true'
};
```

## Automatic Scaling

`automatic_scaling` is the standard choice for request-driven Express services.

| Setting | What it controls | Typical reason to change it |
|---|---|---|
| `min_instances` | Minimum warm capacity | Reduce cold-start impact |
| `max_instances` | Upper bound on autoscaled instances | Control spend or backend saturation |
| `target_cpu_utilization` | CPU target before scaling out more aggressively | Shape cost versus latency tradeoff |
| `target_throughput_utilization` | Request throughput target | Tune concurrency pressure |

Choose values based on measured request patterns, not guesswork.

## Express Code That Pairs Well with `app.yaml`

```javascript
import express from 'express';

const app = express();

app.use('/assets', express.static('public/assets'));

app.get('/config', (req, res) => {
res.json({
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION,
nodeEnv: process.env.NODE_ENV,
logLevel: process.env.LOG_LEVEL
});
});

export default app;
```

Even when App Engine serves some static paths itself, keep Express route behavior explicit for the paths your application truly owns.

## Configuration Review Checklist

- runtime version matches your local test matrix
- startup command is deterministic
- static and dynamic paths are separated intentionally
- only non-secret values live in `env_variables`
- `min_instances` and `max_instances` are justified by latency and cost goals

!!! note
    `app.yaml` is an operational contract, not just deployment metadata.
    Review it with the same care you apply to application code.

## See Also

- [02 First Deploy](./02-first-deploy.md)
- [04 Logging and Monitoring](./04-logging-monitoring.md)
- [Node.js Runtime Reference](./nodejs-runtime.md)
- [Secret Manager Recipe](./recipes/secret-manager.md)
- [VPC Connector Recipe](./recipes/vpc-connector.md)

## Sources

- [App Engine app.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/app-yaml)
- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [Configuring your app with app.yaml](https://cloud.google.com/appengine/docs/standard/configuring-your-app-with-app-yaml)
