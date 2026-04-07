# Configure a Python App with app.yaml

`app.yaml` is the deployment descriptor for an App Engine service version.
For Python services, it controls runtime selection, request handling, environment variables, and scaling behavior.

## Configuration Overview

```mermaid
flowchart TB
A[app.yaml] --> B[runtime]
A --> C[entrypoint]
A --> D[handlers]
A --> E[env_variables]
A --> F[scaling]
A --> G[network and service options]
```

## Baseline Example

```yaml
runtime: python312
service: $SERVICE_NAME
entrypoint: gunicorn --bind :$PORT --workers 2 main:app

handlers:
  - url: /static
    static_dir: static
  - url: /.*
    script: auto

env_variables:
  FLASK_ENV: production
  APP_MODE: app-engine

automatic_scaling:
  min_instances: 1
  max_instances: 10
  target_cpu_utilization: 0.65
```

## Core Fields

| Field | Purpose | Typical use |
|---|---|---|
| `runtime` | Selects Python runtime version | `python312` |
| `service` | Names the App Engine service | Split monolith into services |
| `entrypoint` | Starts the web server | Gunicorn startup command |
| `handlers` | Maps URLs to static assets or app code | Static files plus catch-all app routing |
| `env_variables` | Defines runtime environment variables | Non-secret configuration |

## Runtime and Entrypoint

Use the `runtime` field to pin the Python major/minor runtime.
Use `entrypoint` when you want explicit process startup rather than relying on the runtime default.

Example:

```yaml
runtime: python311
entrypoint: gunicorn --bind :$PORT --workers 2 main:app
```

Keep the entrypoint lightweight because it runs for every new instance start.

## Handlers

Handlers let App Engine serve static content directly and route dynamic requests into your app.

```yaml
handlers:
  - url: /assets
    static_dir: assets
  - url: /favicon.ico
    static_files: static/favicon.ico
    upload: static/favicon.ico
  - url: /.*
    script: auto
```

Use `script: auto` for the dynamic app path in second-generation runtimes.

## Environment Variables

Store non-secret settings in `env_variables`.
Use Secret Manager for secrets rather than placing credentials in `app.yaml`.

```yaml
env_variables:
APP_MODE: production
FEATURE_FLAG_X: enabled
```

Good candidates:

- feature flags
- public configuration values
- mode selection values

Bad candidates:

- database passwords
- API tokens
- private keys

## Scaling Controls

App Engine Standard supports scaling controls that shape latency and cost.

```yaml
automatic_scaling:
min_instances: 1
max_instances: 20
target_cpu_utilization: 0.65
```

Interpretation:

- `min_instances` reduces cold-start exposure at added steady-state cost
- `max_instances` caps horizontal growth
- `target_cpu_utilization` influences autoscaling decisions

## Other Useful Fields

| Field | Why you might use it |
|---|---|
| `instance_class` | Increase available CPU and memory |
| `inbound_services` | Enable warmup handling when required |
| `vpc_access_connector` | Reach private resources through Serverless VPC Access |
| `service_account` | Run with a dedicated identity |

## Validation Commands

```bash
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID --no-promote
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
```

Use `--no-promote` when you want to validate a version before sending production traffic.

## Common Configuration Mistakes

- Putting secrets in `env_variables`.
- Over-tuning scaling before real traffic measurements exist.
- Forgetting `script: auto` or misconfiguring static handlers.
- Choosing a runtime version without confirming support status.

## See Also

- [First Deploy](./02-first-deploy.md)
- [Python Runtime](./python-runtime.md)
- [Scaling](../../platform/scaling.md)
- [VPC Connector Recipe](./recipes/vpc-connector.md)

## Sources

- [Defining runtime settings](https://cloud.google.com/appengine/docs/standard/python3/configuring-your-app-with-app-yaml)
- [app.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/app-yaml)
- [How instances are managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
