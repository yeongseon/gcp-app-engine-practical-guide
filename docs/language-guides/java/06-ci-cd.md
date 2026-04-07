# Java Tutorial 6: CI/CD

CI/CD for App Engine should make builds repeatable, deployment parameters explicit, and promotion decisions observable. The goal is not only automation; it is safe automation.

## Workflow Overview

```mermaid
flowchart LR
A[Commit] --> B[Build and test]
B --> C[Create version ID]
C --> D[Deploy with gcloud or Cloud Build]
D --> E[Validate new version]
E --> F[Promote or rollback]
```


## Cloud Build Pattern

Cloud Build integrates naturally with Google Cloud IAM and service accounts.

Typical steps:

1. `mvn test`
2. `mvn clean package`
3. `gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID`
4. smoke test the new version URL
5. optional traffic promotion step



## GitHub Actions Pattern

GitHub Actions works well when you authenticate through Workload Identity Federation instead of long-lived JSON keys.

Example job shape:

```yaml
- uses: actions/setup-java@v4
  with:
    distribution: temurin
    java-version: '17'
- run: mvn clean package
- run: gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

Pair this with repository variables for non-secret metadata and Secret Manager or GitHub secrets only when necessary.



## Versioning and Promotion Rules

- Generate `$VERSION_ID` from commit SHA, date, or build number.
- Keep deployment and traffic promotion as separate jobs for higher-risk services.
- Publish the exact version ID in logs, chat notifications, or release notes.
- Fail fast when build, startup validation, or smoke tests do not pass.



## Pipeline Anti-Patterns

- storing long-lived service account keys in the repository
- deploying without tests or artifact reproducibility
- auto-promoting every change without health checks
- hiding version IDs behind “latest” semantics

!!! note
    A good App Engine pipeline produces evidence, not just artifacts.
    Operators should be able to tell exactly what version was deployed, by whom, and whether it was ever promoted.


## See Also

- [Java Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Infrastructure as Code](./05-infrastructure-as-code.md)
- [Custom Domain and SSL](./07-custom-domain-ssl.md)
- [Best Practices: Deployment](../../best-practices/deployment.md)

## Sources

- [Cloud Build documentation](https://cloud.google.com/build/docs)
- [Authenticate to Google Cloud from GitHub Actions](https://cloud.google.com/iam/docs/workload-identity-federation-with-deployment-pipelines)
- [Build and deploy a Java app](https://cloud.google.com/appengine/docs/standard/java-gen2/testing-and-deploying-your-app)
