# Node.js Runtime Reference

This page summarizes the App Engine Standard runtime behavior that matters most for Node.js services.

For everyday work, focus on supported runtime families, startup behavior, `package.json`, and how `app.yaml` influences execution.

## Runtime Overview

```mermaid
flowchart LR
A[Source code] --> B[package.json]
A --> C[app.yaml]
B --> D[Dependency install]
C --> E[Runtime selection]
D --> F[Startup command]
E --> F
F --> G[Express process on PORT]
```

## Supported Runtime Families

At the time this guide was written, App Engine Standard supports modern Node.js runtimes including:

- Node.js 18
- Node.js 20
- Node.js 22

Use the runtime family in `app.yaml` and align local development and CI to the same major version.

```yaml
runtime: nodejs22
```

## `package.json` Expectations

```json
{
"name": "gae-express-service",
"private": true,
"type": "module",
"scripts": {
"start": "node server.js",
"test": "node --test"
},
"engines": {
"node": "22.x"
},
"dependencies": {
"express": "^4.19.2"
}
}
```

Recommended points:

- define a `start` script
- keep the runtime version family aligned with `app.yaml`
- commit the lockfile for repeatable installs

## Entrypoint Choices

You can let the runtime use your package start command or override it explicitly:

```yaml
runtime: nodejs20
entrypoint: npm start
```

Use a custom entrypoint when you need a specific startup command. Keep it simple and non-interactive.

## Express Startup Pattern

```javascript
import express from 'express';

const app = express();
const port = Number(process.env.PORT || 8080);

app.get('/', (req, res) => {
res.send('runtime ok');
});

app.listen(port, () => {
console.log(`runtime started on ${port}`);
});
```

The runtime contract is stable across versions: listen on `PORT`, start quickly, and avoid hidden machine assumptions.

## `app.yaml` Fields That Matter Most

| Field | Why it matters |
|---|---|
| `runtime` | Selects the Node.js runtime family |
| `entrypoint` | Overrides the startup command |
| `service` | Chooses the deployment target service |
| `env_variables` | Supplies non-secret config |
| `automatic_scaling` | Shapes capacity behavior |

## Runtime Constraints to Design Around

- instances are ephemeral
- local filesystem should not hold durable data
- startup time affects serving readiness
- environment variables are the main configuration path
- managed services should back stateful needs such as files, queues, and databases

## Version Alignment Strategy

```mermaid
flowchart TB
A[Developer laptop Node.js 22] --> B[CI Node.js 22]
B --> C[App Engine runtime nodejs22]
```

Keep local, CI, and runtime major versions aligned to reduce surprises from dependency behavior differences.

## Quick Runtime Checklist

- `package.json` has a working `start` script
- `engines.node` matches your supported local and CI version
- `app.yaml` sets the intended runtime family
- Express binds to `process.env.PORT`
- no secrets are hard-coded into source or committed config

!!! tip
    Treat the runtime page as a contract reference.
    If deployment behaves unexpectedly, check version alignment, startup command, and port binding first.

## See Also

- [Node.js Track Overview](./index.md)
- [01 Local Run](./01-local-run.md)
- [02 First Deploy](./02-first-deploy.md)
- [03 Configuration](./03-configuration.md)

## Sources

- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [Building an app with Node.js](https://cloud.google.com/appengine/docs/standard/nodejs/building-app)
