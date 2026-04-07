# Recipe: Secret Manager

Use this recipe to load secret values without committing them to `app.yaml` or source control.

## Flow

```mermaid
flowchart LR
A[Express startup] --> B[Secret Manager client]
B --> C[Secret version]
C --> D[Runtime config]
```

## Express Example

```javascript
import express from 'express';
import { SecretManagerServiceClient } from '@google-cloud/secret-manager';

const app = express();
const client = new SecretManagerServiceClient();

async function accessSecret(secretId) {
const [version] = await client.accessSecretVersion({
name: `projects/${process.env.GOOGLE_CLOUD_PROJECT}/secrets/${secretId}/versions/latest`
});

return version.payload.data.toString('utf8');
}

app.get('/secret-check', async (req, res, next) => {
try {
const apiKey = await accessSecret('api-key');
res.json({ loaded: Boolean(apiKey) });
} catch (error) {
next(error);
}
});
```

## Good Uses

- database passwords
- third-party API tokens
- internal signing secrets

## Minimal Deployment Pattern

```yaml
env_variables:
  UPSTREAM_API_BASE_URL: https://internal.example
```

Use `env_variables` for non-secret values and Secret Manager for the secret itself.

## Validation Checklist

- the secret exists in `$PROJECT_ID`
- the service account can access the latest version
- application logs confirm success without printing the value
- secret rotation does not require code changes

## Operational Notes

- grant `Secret Manager Secret Accessor` to the service account
- fetch secrets at startup only if startup latency remains acceptable
- rotate secrets independently from application code deployments

!!! note
    Secret access belongs in configuration flow, not debugging flow.
    Never print the fetched secret just to prove the integration works.


## Failure Modes to Watch

- Using the wrong secret version alias or assuming `latest` always means the version your rollout was tested against.
- Fetching secrets synchronously during startup and turning Secret Manager latency into slow cold starts or failed health checks.
- Rotation completing in Secret Manager while the Node.js process keeps an old in-memory value longer than intended.
- Secret access logs proving the fetch worked, but application logs still missing the callback or reload path that should apply the rotated value.

## Validation Steps

- Fetch the intended secret version or alias from the deployed service and confirm the app reports success without exposing the secret value.
- Measure startup behavior with secret access enabled so you know whether async fetch timing affects readiness on cold starts.
- Rotate or enable a new version in a non-production secret and verify the application refresh path or restart plan picks up the change as designed.
- Review access logs and application logs together so you can distinguish permission problems from bugs in the code that consumes the secret.


## Design Notes

- Be explicit about whether code should read a pinned secret version, a promoted alias, or `latest`, because each choice implies different rollout control.
- Keep startup secret loading minimal and cache consciously so Secret Manager round trips do not dominate request or cold-start latency.
- Design a clear rotation story for long-lived Node.js state, whether that means periodic refresh, on-demand reload, or redeploy.
- Log secret access outcomes and version metadata carefully so operators can prove which configuration generation is live without revealing contents.

## See Also

- [03 Configuration](../03-configuration.md)
- [Cloud SQL](./cloud-sql.md)
- [Identity-Aware Proxy](./identity-aware-proxy.md)

## Sources

- [Using Secret Manager with App Engine](https://cloud.google.com/secret-manager/docs)
- [App Engine service accounts](https://cloud.google.com/appengine/docs/standard/configure-service-accounts)
