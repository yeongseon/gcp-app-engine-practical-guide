# Recipe: Move to a Docker-Based App Engine Flexible Deployment

Use App Engine Flexible when your Python workload needs container-level control, custom OS packages, or runtime behavior that does not fit Standard well.
This recipe is the bridge from the Python standard guide into a Docker-based flexible deployment model.

## Good Fit Scenarios

- native libraries not supported cleanly in Standard
- custom startup requirements
- container packaging already standardized across the platform team

## Environment Shift

```mermaid
flowchart LR
A[Python app] --> B[Dockerfile]
B --> C[App Engine flexible]
C --> D[VM-backed container instances]
```

## Minimal app.yaml

```yaml
runtime: custom
env: flex
service: $SERVICE_NAME
```

## Minimal Dockerfile

```dockerfile
FROM python:3.12-slim
WORKDIR /app
COPY requirements.txt .
RUN pip install --no-cache-dir --requirement requirements.txt
COPY . .
CMD ["gunicorn", "--bind", ":8080", "main:app"]
```

## Packaging Guidance

Keep the Docker image minimal and explicit.
Every added package increases startup and maintenance surface area, so only move to flexible when that extra control is justified.

## When Flexible Is the Better Choice

- you need custom native packages or OS-level dependencies
- you need full Docker control
- your workload assumptions do not align with Standard constraints

## Tradeoffs

| Standard | Flexible |
|---|---|
| more opinionated | more customizable |
| faster path for common web apps | better fit for custom runtime needs |
| lower operational surface area | more VM/container behavior to manage |

## Validation Checklist

- Docker image builds reproducibly
- the container listens on the expected port
- the service starts correctly in App Engine Flexible
- cost and startup differences are understood before production migration

## Verification

```bash
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
```

## Common Failure Modes

- moving to flexible for familiarity rather than real technical need
- oversized images with slow startup
- assuming standard-environment scaling and cost behavior still apply


## Failure Modes to Watch

- The Dockerfile `CMD` or entrypoint starts the wrong module or process, so the container boots but never serves traffic.
- The app binds to `localhost` or the wrong port instead of the port expected by App Engine Flexible.
- Health checks probe a path that depends on unavailable downstream services and mark healthy instances as failed.
- Image size grows with unnecessary packages, increasing build time, startup latency, and rollback duration.

## Validation Steps

1. Build the image from scratch and confirm the resulting container starts locally with the same `CMD` used in production.
2. Verify the process listens on the expected port and responds on the configured health check endpoint without extra setup.
3. Deploy one flexible version and inspect startup logs for package install, boot, and readiness behavior.
4. Review image size and layered contents so avoidable OS packages or build artifacts are removed before rollout.


## Design Notes

- Keep the Dockerfile explicit and minimal so the runtime contract is obvious during incidents and upgrades.
- Design a lightweight health endpoint that proves the container is ready without making every dependency a startup gate.
- Treat flexible migration as an operational model change, not only a packaging change, because VM-backed behavior affects cost and rollout speed.
- Separate build-time dependencies from runtime dependencies to keep images smaller and more reproducible.

## See Also

- [Standard vs Flexible](../../../platform/standard-vs-flexible.md)
- [Python Runtime](../python-runtime.md)
- [First Deploy](../02-first-deploy.md)

## Sources

- [App Engine flexible environment](https://cloud.google.com/appengine/docs/flexible)
- [Custom runtimes](https://cloud.google.com/appengine/docs/flexible/custom-runtimes)
- [Deploying your app using Docker](https://cloud.google.com/appengine/docs/flexible/custom-runtimes/build)
