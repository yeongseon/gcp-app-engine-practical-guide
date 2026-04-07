# CI/CD for Node.js on App Engine

This page shows a practical deployment pipeline for an Express app using GitHub Actions with Google Cloud authentication.

You can apply the same release shape in Cloud Build, but GitHub Actions is a clear example of external CI driving App Engine deployments safely.

## Pipeline Shape

```mermaid
flowchart LR
A[Git push] --> B[GitHub Actions]
B --> C[Test and package]
C --> D[Authenticate to Google Cloud]
D --> E[gcloud app deploy]
E --> F[New App Engine version]
```

## Example Workflow

```yaml
name: deploy-nodejs-app-engine

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    permissions:
      contents: read
      id-token: write

    steps:
      - name: Check out repository
        uses: actions/checkout@v4

      - name: Set up Node.js
        uses: actions/setup-node@v4
        with:
          node-version: '22'
          cache: 'npm'

      - name: Install dependencies
        run: npm ci

      - name: Run tests
        run: npm test --if-present

      - name: Authenticate to Google Cloud
        uses: google-github-actions/auth@v2
        with:
          workload_identity_provider: ${{ secrets.WIF_PROVIDER }}
          service_account: ${{ secrets.DEPLOYER_SERVICE_ACCOUNT }}

      - name: Set up gcloud
        uses: google-github-actions/setup-gcloud@v2

      - name: Deploy to App Engine
        run: |
          gcloud app deploy app.yaml \
          --project=$PROJECT_ID \
          --version=${GITHUB_SHA::12} \
          --quiet
        env:
          PROJECT_ID: ${{ secrets.GCP_PROJECT_ID }}
```

## Express App Readiness

Your app should expose a quick endpoint that makes smoke tests easy:

```javascript
app.get('/readyz', (req, res) => {
res.status(200).json({
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION,
status: 'ready'
});
});
```

## Recommended Pipeline Stages

| Stage | Purpose |
|---|---|
| Install | Reproduce dependency state from lockfile |
| Test | Catch regressions before deployment |
| Authenticate | Obtain short-lived Google Cloud credentials |
| Deploy | Create a named App Engine version |
| Verify | Query the service URL or logs after deployment |

## Deployment Safety Tips

1. Use Workload Identity Federation instead of long-lived service account keys.
2. Generate predictable `$VERSION_ID` values from commit SHA or release tags.
3. Separate deployment from promotion if you need staged rollout.
4. Make rollback a documented pipeline action, not an improvised shell command.

## Cloud Build Alternative

If you prefer Google-managed CI, Cloud Build can run an equivalent sequence:

- install dependencies
- run tests
- execute `gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID`

The release principles stay the same even if the runner changes.

## Common CI/CD Failure Modes

| Failure | Likely cause |
|---|---|
| Auth step fails | Workload identity or IAM binding is incomplete |
| Deploy succeeds but app fails | Pipeline did not validate startup behavior |
| Wrong project updated | `$PROJECT_ID` secret or environment mapping is incorrect |
| Version sprawl | No cleanup policy for older versions |

```mermaid
flowchart TB
A[Commit] --> B[Test]
B --> C{Pass?}
C -->|No| D[Stop]
C -->|Yes| E[Deploy new version]
E --> F[Verify logs and health]
```

!!! tip
    The best CI/CD pipeline is boring: deterministic inputs, explicit project targeting, short-lived auth, and a predictable rollback path.

## See Also

- [05 Infrastructure as Code](./05-infrastructure-as-code.md)
- [07 Custom Domain and SSL](./07-custom-domain-ssl.md)
- [04 Logging and Monitoring](./04-logging-monitoring.md)
- [Node.js Runtime Reference](./nodejs-runtime.md)

## Sources

- [Deploying a Node.js app to App Engine](https://cloud.google.com/appengine/docs/standard/nodejs/building-app)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Authentication for GitHub Actions](https://cloud.google.com/iam/docs/workload-identity-federation)
