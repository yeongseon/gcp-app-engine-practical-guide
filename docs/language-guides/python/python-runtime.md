# Python Runtime on App Engine Standard

The Python runtime defines how App Engine installs dependencies, starts your app, sets environment variables, and constrains the filesystem.
For this guide, focus on supported Python 3 versions, `requirements.txt`, `entrypoint`, and the most relevant `app.yaml` fields.

## Runtime Model

```mermaid
flowchart TB
A[app.yaml runtime] --> B[Python runtime version]
B --> C[pip installs requirements.txt]
C --> D[entrypoint starts web server]
D --> E[App serves requests on $PORT]
```

## Supported Version Strategy

The Python standard runtime supports modern Python 3 releases.
For this documentation track, use one of these runtime values unless your organization has a stronger compatibility requirement:

- `python39`
- `python310`
- `python311`
- `python312`

Use the runtime support schedule before choosing a version for long-lived production services.

## Minimal Runtime Configuration

```yaml
runtime: python312
entrypoint: gunicorn --bind :$PORT main:app
```

If your app has a `main.py` file with a WSGI-compatible `app` object, App Engine can use default Gunicorn startup behavior even without an explicit entrypoint.
An explicit `entrypoint` is still clearer for production documentation and tuning.

## requirements.txt

Dependencies are installed from `requirements.txt` at deploy time.

```text
Flask==3.1.0
gunicorn==23.0.0
```

Important runtime behaviors:

- App Engine performs a fresh install of dependencies during deployment.
- `Pipfile` and `Pipfile.lock` are not the standard deployment path for this runtime.
- If you specify a Gunicorn entrypoint, include `gunicorn` in `requirements.txt`.

## Entrypoint Guidance

Example:

```yaml
entrypoint: gunicorn --bind :$PORT --workers 2 main:app
```

Good practices:

- bind to `:$PORT`
- keep startup lightweight
- choose worker count based on real app behavior and instance sizing
- avoid hidden defaults when production clarity matters

## Runtime Environment Variables

The runtime sets values such as:

- `GAE_ENV`
- `GAE_SERVICE`
- `GAE_VERSION`
- `GOOGLE_CLOUD_PROJECT`
- `PORT`

These values help with logging, version-aware diagnostics, and environment detection.

## Filesystem and Process Model

```mermaid
flowchart LR
A[App code] --> B[Read-only filesystem]
B --> C[/tmp only writable]
C --> D[Ephemeral instance storage]
```

Operational implications:

- do not store persistent state on local disk
- use `/tmp` only for short-lived temporary data
- assume any instance can be replaced at any time

## app.yaml Fields Most Relevant to Python

| Field | Why it matters |
|---|---|
| `runtime` | selects supported Python runtime |
| `entrypoint` | controls startup command |
| `env_variables` | injects non-secret configuration |
| `handlers` | defines static and dynamic request handling |
| `automatic_scaling` | shapes latency and cost |
| `instance_class` | changes available CPU and memory |

## Verification

```bash
python3 -m pip freeze
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID --no-promote
gcloud app versions describe $VERSION_ID --service=$SERVICE_NAME --project=$PROJECT_ID
```

## See Also

- [Configuration](./03-configuration.md)
- [Run Flask App Locally](./01-local-run.md)
- [First Deploy](./02-first-deploy.md)

## Sources

- [Python 3 runtime environment](https://cloud.google.com/appengine/docs/standard/python3/runtime)
- [Runtime support schedule](https://cloud.google.com/appengine/docs/standard/lifecycle/support-schedule)
- [Defining runtime settings](https://cloud.google.com/appengine/docs/standard/python3/configuring-your-app-with-app-yaml)
