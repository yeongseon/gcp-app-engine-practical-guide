# Node.js on App Engine

This track shows how to build, deploy, and operate an Express application on Google App Engine.

Use it when you want a practical path from `npm install` on your laptop to production deployment, configuration, observability, delivery automation, and common service integrations.

## What This Track Covers

```mermaid
flowchart TB
A[Node.js Track] --> B[Local run]
A --> C[First deploy]
A --> D[Configuration]
A --> E[Logging and monitoring]
A --> F[Infrastructure as code]
A --> G[CI/CD]
A --> H[Custom domain and SSL]
A --> I[Runtime reference]
A --> J[Recipes]
```

| Page | Main outcome |
|---|---|
| [01 Local Run](./01-local-run.md) | Run an Express app with App Engine-compatible environment variables |
| [02 First Deploy](./02-first-deploy.md) | Deploy a Node.js service to App Engine Standard |
| [03 Configuration](./03-configuration.md) | Tune `app.yaml`, static handlers, environment variables, and scaling |
| [04 Logging and Monitoring](./04-logging-monitoring.md) | Emit logs that work well with Cloud Logging and Cloud Trace |
| [05 Infrastructure as Code](./05-infrastructure-as-code.md) | Package and deploy versions with Terraform |
| [06 CI/CD](./06-ci-cd.md) | Automate deployment with GitHub Actions or Cloud Build |
| [07 Custom Domain and SSL](./07-custom-domain-ssl.md) | Serve the app on your own hostname with managed certificates |
| [Node.js Runtime Reference](./nodejs-runtime.md) | Understand supported versions, startup behavior, and runtime packaging |
| [Node.js Recipes](./recipes/index.md) | Add common Google Cloud integrations to your Express app |

## Recommended Learning Order

1. Read [Node.js Runtime Reference](./nodejs-runtime.md) if you are new to App Engine.
2. Build the local workflow in [01 Local Run](./01-local-run.md).
3. Deploy the first working version in [02 First Deploy](./02-first-deploy.md).
4. Move to [03 Configuration](./03-configuration.md) before production changes.
5. Add observability with [04 Logging and Monitoring](./04-logging-monitoring.md).
6. Standardize delivery with [05 Infrastructure as Code](./05-infrastructure-as-code.md) and [06 CI/CD](./06-ci-cd.md).
7. Finish with [07 Custom Domain and SSL](./07-custom-domain-ssl.md).

## Baseline Application Shape

```mermaid
flowchart LR
A[Client] --> B[App Engine service]
B --> C[Express routes]
C --> D[Google Cloud APIs]
B --> E[Cloud Logging]
B --> F[Cloud Trace]
```

```javascript
import express from 'express';

const app = express();
const port = process.env.PORT || 8080;

app.get('/', (req, res) => {
res.json({
service: process.env.GAE_SERVICE || 'local',
version: process.env.GAE_VERSION || 'dev',
message: 'Hello from App Engine'
});
});

app.get('/healthz', (req, res) => {
res.status(200).send('ok');
});

app.listen(port, () => {
console.log(`listening on ${port}`);
});
```

## Prerequisites

- A Google Cloud project identified as `$PROJECT_ID`
- App Engine application created in the target project
- Node.js 18, 20, or 22 available for local development
- `gcloud` CLI authenticated against the correct project
- Basic familiarity with Express routing and middleware

## Commands You Will Reuse

```bash
gcloud config set project $PROJECT_ID
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
gcloud app browse --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs tail --service=$SERVICE_NAME --project=$PROJECT_ID
```

## What “Production Ready” Means in This Track

By the end of these pages, you should be able to:

- run the app locally with the same `PORT` contract used in App Engine
- deploy named versions and understand promotion behavior
- store configuration in `app.yaml` and Secret Manager instead of source code
- emit JSON logs with severity, labels, and trace correlation
- automate deployments from version-controlled infrastructure and pipelines
- map a verified custom domain and validate HTTPS behavior

!!! tip
    App Engine handles infrastructure for you, but it does not remove application ownership.
    Keep startup fast, keep dependencies lean, and treat version rollout as an operational decision.

## When to Jump to Recipes

Use the recipe set after your first deployment succeeds and your service responds consistently.

Jump directly if you need one of these integrations:

- Cloud SQL database connectivity
- Secret Manager configuration loading
- Pub/Sub event publishing
- Cloud Tasks for deferred HTTP work
- VPC connector egress to private services
- App Engine Flexible with a Dockerfile

## See Also

- [Language Guides Index](../index.md)
- [01 Local Run](./01-local-run.md)
- [02 First Deploy](./02-first-deploy.md)
- [Node.js Runtime Reference](./nodejs-runtime.md)
- [Node.js Recipes](./recipes/index.md)

## Sources

- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [Deploying a Node.js app to App Engine](https://cloud.google.com/appengine/docs/standard/nodejs/building-app)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
