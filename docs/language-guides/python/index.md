# Python Language Guide

This track shows how to build, deploy, operate, and extend a Flask application on App Engine.
It focuses on the Python standard environment first, then points to flexible-environment patterns where container control is required.

## What This Track Covers

```mermaid
flowchart TB
A[Python on App Engine] --> B[Run locally]
A --> C[First deploy]
A --> D[Configure app.yaml]
A --> E[Logging and monitoring]
A --> F[Terraform]
A --> G[CI/CD]
A --> H[Custom domain and SSL]
A --> I[Runtime details]
A --> J[Recipes]
```

| Page | Why it matters |
|---|---|
| [Run Flask App Locally](./01-local-run.md) | Aligns local development with App Engine startup behavior |
| [First Deploy](./02-first-deploy.md) | Gets a Python service running with `gcloud app deploy` |
| [Configuration](./03-configuration.md) | Explains `app.yaml`, handlers, environment variables, and scaling |
| [Logging and Monitoring](./04-logging-monitoring.md) | Shows how to emit useful logs and connect observability signals |
| [Infrastructure as Code](./05-infrastructure-as-code.md) | Describes Terraform deployment for standard environment versions |
| [CI/CD](./06-ci-cd.md) | Automates validation and deployment with Cloud Build or GitHub Actions |
| [Custom Domain and SSL](./07-custom-domain-ssl.md) | Maps production domains and verifies managed TLS behavior |
| [Python Runtime](./python-runtime.md) | Explains supported versions, startup, dependencies, and runtime constraints |
| [Python Recipes](./recipes/index.md) | Adds common integrations such as Cloud SQL, Storage, and Secret Manager |

## Suggested Reading Order

1. [Run Flask App Locally](./01-local-run.md)
2. [First Deploy](./02-first-deploy.md)
3. [Configuration](./03-configuration.md)
4. [Python Runtime](./python-runtime.md)
5. [Logging and Monitoring](./04-logging-monitoring.md)
6. [Infrastructure as Code](./05-infrastructure-as-code.md)
7. [CI/CD](./06-ci-cd.md)
8. [Custom Domain and SSL](./07-custom-domain-ssl.md)
9. [Python Recipes](./recipes/index.md)

## Target Deployment Model

```mermaid
flowchart LR
A[Developer laptop] --> B[Flask app]
B --> C[app.yaml]
C --> D[gcloud app deploy]
D --> E[App Engine service]
E --> F[Version]
F --> G[Traffic]
```

The baseline model in this guide is:

- Flask application code in a small service directory.
- `requirements.txt` for Python dependencies.
- `app.yaml` for runtime and scaling settings.
- Gunicorn entrypoint when you want explicit worker control.
- Optional recipes for managed Google Cloud services.

## What You Should Know Before Production

- App Engine creates a new version on each deploy.
- Standard environment instances are stateless and should not use local disk as persistent storage.
- Runtime behavior is driven primarily by `app.yaml`, the selected Python version, and your entrypoint.
- Structured logs are far more useful than plain text once multiple services and versions exist.

## Common Goals This Track Supports

| Goal | Start here |
|---|---|
| Deploy a simple Flask app fast | [Run Locally](./01-local-run.md) → [First Deploy](./02-first-deploy.md) |
| Tune scaling and environment variables | [Configuration](./03-configuration.md) |
| Understand runtime startup rules | [Python Runtime](./python-runtime.md) |
| Add production observability | [Logging and Monitoring](./04-logging-monitoring.md) |
| Connect managed services | [Recipes](./recipes/index.md) |

!!! tip
    Read the platform pages before copying production values into `app.yaml`.
    App Engine scaling, versioning, and networking settings are easier to use when the platform model is already clear.

## See Also

- [Language Guides Index](../index.md)
- [Platform Index](../../platform/index.md)
- [How App Engine Works](../../platform/how-app-engine-works.md)
- [Scaling](../../platform/scaling.md)
- [Python Recipes](./recipes/index.md)

## Sources

- [Build a Python app on App Engine](https://cloud.google.com/appengine/docs/standard/python3/building-app)
- [Python 3 runtime environment](https://cloud.google.com/appengine/docs/standard/python3/runtime)
- [Defining runtime settings](https://cloud.google.com/appengine/docs/standard/python3/configuring-your-app-with-app-yaml)
