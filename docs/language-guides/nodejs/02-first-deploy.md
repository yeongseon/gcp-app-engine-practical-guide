# First Deploy to App Engine Standard

This page takes a working Express app and deploys it to App Engine Standard with `gcloud app deploy`.

The goal is not only to get a green deployment, but to understand the minimum artifacts App Engine needs: source code, `package.json`, and `app.yaml`.

## Deployment Path

```mermaid
sequenceDiagram
participant Dev as Developer
participant CLI as gcloud CLI
participant AE as App Engine
participant User as Browser
Dev->>CLI: gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
CLI->>AE: Upload source and metadata
AE->>AE: Build and create version
User->>AE: Request service URL
AE-->>User: Express response
```

## Minimal `app.yaml`

```yaml
runtime: nodejs22
service: default
env_variables:
  NODE_ENV: production
```

## Baseline Express App

```javascript
import express from 'express';

const app = express();
const port = Number(process.env.PORT || 8080);

app.get('/', (req, res) => {
res.status(200).json({
message: 'deployed on App Engine',
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION
});
});

app.listen(port, () => {
console.log(`App Engine listener started on ${port}`);
});
```

## Deploy Command

```bash
gcloud config set project $PROJECT_ID
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

If this is your first App Engine deployment in the project, the CLI will prompt for prerequisite setup. Complete that once per project.

## Verify the Service

```bash
gcloud app browse --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs tail --service=$SERVICE_NAME --project=$PROJECT_ID
```

What to verify:

- the service URL returns `200`
- the version listed matches `$VERSION_ID`
- startup logs show the app bound to the injected port
- logs do not reveal secret values or stack traces on healthy requests

## What App Engine Does During Deploy

```mermaid
flowchart TB
A[Upload source] --> B[Resolve dependencies]
B --> C[Create version]
C --> D[Start instances]
D --> E[Route requests]
```

For the Standard Node.js runtime, App Engine installs dependencies, starts your configured entrypoint, and launches instances that listen on the provided port.

## Common First-Deploy Failure Modes

| Symptom | Likely cause | Fix |
|---|---|---|
| Startup timeout | App does not listen on `PORT` | Use `process.env.PORT || 8080` |
| Immediate crash | Invalid module import or missing dependency | Run `npm install` locally and verify `package.json` |
| Wrong service receives traffic | `service:` value differs from expectation | Check `app.yaml` and `gcloud app versions list` |
| App returns `500` only after deploy | Missing environment variable or cloud permission | Add config and service account permissions intentionally |

## Safe First-Deploy Practices

1. Start with one service, one version, and a simple health endpoint.
2. Keep runtime dependencies lean so cold starts stay predictable.
3. Pin the runtime family in `app.yaml` and the local engine in `package.json`.
4. Use an explicit `$VERSION_ID` so you can identify the deployment later.

## After the First Successful Deploy

Move immediately to configuration hardening:

- define scaling intentionally
- separate static assets and application routes
- move secrets out of source code
- add structured logs and trace correlation

!!! tip
    A successful first deploy proves the runtime contract, not the production design.
    Treat it as the starting line for configuration and observability work.

## See Also

- [Node.js Track Overview](./index.md)
- [01 Local Run](./01-local-run.md)
- [03 Configuration](./03-configuration.md)
- [04 Logging and Monitoring](./04-logging-monitoring.md)

## Sources

- [Building an app with Node.js](https://cloud.google.com/appengine/docs/standard/nodejs/building-app)
- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
