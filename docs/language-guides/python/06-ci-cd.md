# CI/CD for Python App Engine Deployments

For App Engine, a good CI/CD pipeline validates Python dependencies, packages the deployable service, and promotes versions intentionally.
This page shows two common approaches: Cloud Build in Google Cloud and GitHub Actions calling `gcloud app deploy`.

## Pipeline Shape

```mermaid
flowchart LR
A[Commit] --> B[Test and lint]
B --> C[Build artifact]
C --> D[gcloud app deploy]
D --> E[New version]
E --> F[Verify]
F --> G[Promote traffic]
```

## Minimum Pipeline Stages

| Stage | Why it matters |
|---|---|
| install dependencies | ensures reproducible Python environment |
| run tests | blocks broken code before deploy |
| deploy version | creates a new App Engine release |
| post-deploy verification | confirms the new version is healthy |

## Cloud Build Example

```yaml
steps:
- name: python:3.12
  script: |
    python3 -m pip install --upgrade pip
    pip install --requirement requirements.txt
    pytest

- name: gcr.io/google.com/cloudsdktool/cloud-sdk
  script: |
    gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID --quiet
```

## GitHub Actions Example

```yaml
name: deploy-python-app-engine

on:
  workflow_dispatch:

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v4
      - uses: actions/setup-python@v5
        with:
          python-version: '3.12'
      - run: python3 -m pip install --upgrade pip
      - run: pip install --requirement requirements.txt
      - run: pytest
      - uses: google-github-actions/auth@v2
        with:
          workload_identity_provider: ${{ secrets.WORKLOAD_IDENTITY_PROVIDER }}
          service_account: ${{ secrets.DEPLOY_SERVICE_ACCOUNT }}
      - uses: google-github-actions/setup-gcloud@v2
      - run: gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID --quiet
```

## Deployment Strategy Recommendations

1. Deploy with explicit `$VERSION_ID` values.
2. Keep test and deploy stages separate in logs.
3. Prefer non-interactive auth through service accounts or workload identity federation.
4. Consider `--no-promote` for staged verification before traffic cutover.

## Post-Deploy Checks

```bash
gcloud app versions list --project=$PROJECT_ID --service=$SERVICE_NAME
gcloud app logs read --project=$PROJECT_ID --service=$SERVICE_NAME --version=$VERSION_ID --limit=20
```

Look for:

- the expected version ID
- healthy startup logs
- no immediate import or dependency errors

## CI/CD Anti-Patterns

- Deploying from a workstation instead of a traceable pipeline.
- Reusing floating version names such as `latest`.
- Giving the deploy identity broad project-owner permissions.
- Sending production traffic before even basic log verification.

!!! tip
    Separate version creation from traffic promotion when the service has production users.
    That makes rollback simpler and avoids turning deployment into an all-or-nothing step.

## See Also

- [Infrastructure as Code](./05-infrastructure-as-code.md)
- [Logging and Monitoring](./04-logging-monitoring.md)
- [Deployment Best Practices](../../best-practices/deployment.md)

## Sources

- [gcloud app deploy](https://cloud.google.com/sdk/gcloud/reference/app/deploy)
- [Deploying to App Engine from Cloud Build](https://cloud.google.com/build/docs/deploying-builds/deploy-appengine)
- [Google GitHub Actions authentication](https://cloud.google.com/iam/docs/workload-identity-federation-with-deployment-pipelines)
