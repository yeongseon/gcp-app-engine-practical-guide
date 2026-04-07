# Java Tutorial 2: First Deploy

Your first App Engine deploy should prove three things at once: the artifact builds, the runtime starts cleanly, and the service/version model matches your release process.

## Workflow Overview

```mermaid
flowchart LR
A[mvn clean package] --> B[gcloud app deploy]
B --> C[New version created]
C --> D[Validate logs and health]
D --> E[Promote or split traffic]
```


## Minimum Deployment Inputs

You need:

- an existing App Engine application in `$REGION`
- authenticated `gcloud`
- a checked-in `app.yaml`
- a reproducible Maven build
- a planned `$VERSION_ID`

A basic deployment command looks like this:

```bash
mvn clean package
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```



## Recommended Deployment Sequence

1. Run tests and package the artifact.
2. Deploy a named version.
3. Inspect startup logs in Cloud Logging.
4. Validate the service URL or version-specific URL.
5. Move traffic only after the version is healthy.

```bash
gcloud app versions describe $VERSION_ID                 --service=$SERVICE_NAME                 --project=$PROJECT_ID
```



## Traffic and Rollback Thinking

App Engine deployment does not have to equal immediate promotion.

- For low-risk changes, deploying as the serving version may be acceptable.
- For higher-risk changes, deploy first and control traffic separately.
- Keep the previous stable version available during the confidence window.

Example canary split:

```bash
gcloud app services set-traffic $SERVICE_NAME                 --project=$PROJECT_ID                 --splits stable=0.9,$VERSION_ID=0.1
```



## Common First-Deploy Mistakes

- Using anonymous version IDs that make rollback confusing.
- Debugging runtime startup with only local logs.
- Assuming the instance filesystem is persistent.
- Treating deployment success as proof that the service is production-ready.

!!! note
    The most valuable output from the first deploy is not the URL itself. It is the confidence that your build, configuration, service account, and runtime assumptions align in a real App Engine environment.


## See Also

- [Java Guide Index](./index.md)
- [Local Run](./01-local-run.md)
- [Logging and Monitoring](./04-logging-monitoring.md)
- [CI/CD](./06-ci-cd.md)
- [Platform: Services and Versions](../../platform/services-and-versions.md)

## Sources

- [Build and deploy a Java app](https://cloud.google.com/appengine/docs/standard/java-gen2/testing-and-deploying-your-app)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Splitting traffic](https://cloud.google.com/appengine/docs/splitting-traffic)
