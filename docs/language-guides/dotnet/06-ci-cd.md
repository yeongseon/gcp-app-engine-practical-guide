# .NET Tutorial 6: CI/CD

A good .NET App Engine pipeline should make container startup predictable, version identity explicit, and promotion observable. The pipeline must be able to tell you not just that deployment happened, but whether it should be trusted.

## Workflow Overview

```mermaid
flowchart LR
A[Commit] --> B[dotnet test and publish]
B --> C[Authenticate to Google Cloud]
C --> D[gcloud app deploy]
D --> E[Smoke test version]
E --> F[Promote or rollback]
```


## Cloud Build Option

Cloud Build keeps identity and artifact handling inside Google Cloud.

Common steps:

1. `dotnet restore`
2. `dotnet test`
3. `dotnet publish`
4. `gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID`
5. smoke test the new version



## GitHub Actions Option

GitHub Actions works well with Workload Identity Federation.

Example shape:

```yaml
- uses: actions/setup-dotnet@v4
  with:
    dotnet-version: '8.0.x'
- run: dotnet test
- run: dotnet publish --configuration Release
- run: gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

Avoid static JSON keys unless you have a very short-term exception with strong controls.



## Release Rules

- Generate human-readable version IDs.
- Keep deploy and traffic promotion separate for important services.
- Capture the deployed version URL in pipeline logs.
- Make smoke tests hit a real code path, not only `/`.



## Pipeline Failure Signals

- build or test failures
- authentication or IAM errors
- container startup failures
- health check instability after deployment

!!! tip
    In Flexible, deployment automation is only as trustworthy as your startup validation.
    A pipeline that never checks health is just a faster way to publish broken versions.


## See Also

- [.NET Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Infrastructure as Code](./05-infrastructure-as-code.md)
- [Custom Domain and SSL](./07-custom-domain-ssl.md)
- [Best Practices: Deployment](../../best-practices/deployment.md)

## Sources

- [Cloud Build documentation](https://cloud.google.com/build/docs)
- [Authenticate to Google Cloud from GitHub Actions](https://cloud.google.com/iam/docs/workload-identity-federation-with-deployment-pipelines)
- [Deploying .NET apps to App Engine Flexible](https://cloud.google.com/dotnet/docs/getting-started/hosting-on-appengine)
