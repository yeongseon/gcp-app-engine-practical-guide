# Recipe: Docker on App Engine Flexible

Use this recipe when the Standard runtime is too restrictive and you need a custom container for your Node.js service.

## Architecture

```mermaid
flowchart LR
A[Dockerfile] --> B[App Engine Flexible]
B --> C[VM-backed container runtime]
```

## `Dockerfile` Example

```dockerfile
FROM node:22-slim
WORKDIR /usr/src/app
COPY package*.json ./
RUN npm ci --omit=dev
COPY . .
ENV PORT=8080
CMD ["npm", "start"]
```

## `app.yaml` Example

```yaml
runtime: custom
env: flex
service: api
```

## Express Example

```javascript
import express from 'express';

const app = express();
const port = Number(process.env.PORT || 8080);

app.get('/flex', (req, res) => {
res.json({ environment: 'flexible', port });
});

app.listen(port);
```

## When Flexible Makes Sense

- you need OS packages or custom native dependencies
- you need full Docker build control
- you accept the operational and cost profile of VM-backed instances

## Validation Checklist

- container starts on `PORT`
- image size stays reasonable for rollout speed
- health behavior is understood before production traffic moves
- the team actually needs Flexible rather than Standard

## Tradeoff Reminder

Flexible gives you more runtime control, but it also brings a more VM-like operational profile.

## Deployment Command

```bash
gcloud app deploy app.yaml --project=$PROJECT_ID --version=$VERSION_ID
```

!!! note
    Choose Flexible because the workload requires it, not because it feels familiar.
    Standard is often simpler when it already satisfies the runtime needs.


## Failure Modes to Watch

- Copying local `node_modules` into the image or skipping `npm ci`, which creates architecture mismatches and bloated deployments.
- Single-stage builds leaving build caches and dev dependencies in the runtime image, which slows rollout and increases attack surface.
- The container starting locally with one launch command but failing on App Engine Flexible because `CMD`, `ENTRYPOINT`, and `PORT` handling disagree.
- Native Node.js modules compiling during build against one base image and then failing at runtime after an untracked image change.

## Validation Steps

- Build the image from scratch and confirm the final runtime stage contains only production dependencies and the files the app actually needs.
- Start the container with the same `CMD` or `ENTRYPOINT` used in production and verify the Node.js process binds to `PORT` without wrapper-script surprises.
- Inspect rollout logs for image pull time, startup time, and health check status so Docker packaging issues are distinguished from app bugs.
- If native modules are present, verify they install and execute on the final runtime image rather than only in an intermediate build stage.


## Design Notes

- Prefer multi-stage Docker builds so Node.js compilation tools stay out of the runtime image whenever possible.
- Pin the base image family and dependency install strategy so container behavior remains stable across deployments.
- Keep the container entry contract simple: one foreground process, one listening port, and no hidden startup shell logic.
- Treat image size and startup time as first-class operational metrics because Flexible rollouts pay for inefficient packaging.

## See Also

- [Node.js Runtime Reference](../nodejs-runtime.md)
- [03 Configuration](../03-configuration.md)
- [Cloud Storage](./cloud-storage.md)

## Sources

- [App Engine Flexible environment for Node.js](https://cloud.google.com/appengine/docs/flexible/nodejs/runtime)
- [App Engine Flexible custom runtimes](https://cloud.google.com/appengine/docs/flexible/custom-runtimes)
