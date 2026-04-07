# First Deploy a Flask App to App Engine Standard

This tutorial deploys a Python Flask service to App Engine Standard with `gcloud app deploy`.
The goal is to make the first deployment predictable: one service, one `app.yaml`, one version, and an explicit verification path.

## Prerequisites

- A Google Cloud project identified as `$PROJECT_ID`.
- Billing enabled for `$PROJECT_ID`.
- Google Cloud CLI installed and authenticated.
- A local app folder containing `main.py`, `requirements.txt`, and `app.yaml`.

## Deployment Flow

```mermaid
flowchart LR
A[Local source] --> B[gcloud app deploy]
B --> C[Build and upload]
C --> D[App Engine version]
D --> E[Service traffic]
E --> F[appspot URL]
```

## Minimal Files

`main.py`:

```python
from flask import Flask

app = Flask(__name__)


@app.get("/")
def index():
    return {"status": "deployed"}
```

`app.yaml`:

```yaml
runtime: python312
entrypoint: gunicorn --bind :$PORT main:app
```

## Steps

1. Set the active project.

```bash
gcloud config set project $PROJECT_ID
```

2. Create the App Engine application if this project has not used App Engine before.

```bash
gcloud app create --project=$PROJECT_ID --region=$REGION
```

3. Deploy the service.

```bash
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
```

4. Open the deployed service.

```bash
gcloud app browse --project=$PROJECT_ID
```

5. List versions to confirm the release artifact exists.

```bash
gcloud app versions list --project=$PROJECT_ID --service=default
```

## What Happens During Deploy

- The CLI reads `app.yaml`.
- App Engine creates a new version under a service.
- Source is built and staged as part of the deployment process.
- Traffic normally goes to the latest deployed version unless you change deploy behavior.

## Verification Checklist

```bash
gcloud app describe --project=$PROJECT_ID
gcloud app services list --project=$PROJECT_ID
gcloud app versions describe $VERSION_ID --service=default --project=$PROJECT_ID
```

Confirm all of the following:

- the App Engine application exists in the intended region
- the `default` service exists
- the new version appears under that service
- the root URL returns the expected JSON or page content

## Common First-Deploy Mistakes

- Deploying from the wrong directory and missing `app.yaml`.
- Forgetting to create the App Engine application resource before the first deploy.
- Assuming a deploy mutates an existing version instead of creating a new one.
- Shipping unnecessary files because `.gcloudignore` is missing or incomplete.

!!! note
    Every deploy creates a new version.
    Treat versions as release units you can inspect, split traffic to, and roll back from.

## See Also

- [Run Flask App Locally](./01-local-run.md)
- [Configuration](./03-configuration.md)
- [Services and Versions](../../platform/services-and-versions.md)

## Sources

- [Deploy your web service](https://cloud.google.com/appengine/docs/standard/python3/building-app/deploying-web-service)
- [gcloud app deploy](https://cloud.google.com/sdk/gcloud/reference/app/deploy)
- [Testing and deploying your application](https://cloud.google.com/appengine/docs/standard/testing-and-deploying-your-app)
