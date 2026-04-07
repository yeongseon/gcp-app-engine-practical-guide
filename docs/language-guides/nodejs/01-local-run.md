# Run an Express App Locally

This page creates a local workflow that matches App Engine Standard expectations as closely as possible.

The main compatibility rule is simple: your process must listen on `process.env.PORT`, and your startup path should not rely on machine-specific state.

## Local-to-Cloud Flow

```mermaid
flowchart LR
A[npm install] --> B[npm start]
B --> C[Express listens on PORT]
C --> D[Browser or curl]
D --> E[Ready for App Engine deploy]
```

## Minimal Project Files

```json
{
"name": "gae-nodejs-sample",
"private": true,
"type": "module",
"scripts": {
"start": "node server.js",
"dev": "node --watch server.js"
},
"dependencies": {
"express": "^4.19.2"
},
"engines": {
"node": "20.x"
}
}
```

```javascript
import express from 'express';

const app = express();
const port = Number(process.env.PORT || 8080);

app.use(express.json());

app.get('/', (req, res) => {
res.json({
message: 'local Express app',
port,
service: process.env.GAE_SERVICE || 'local'
});
});

app.get('/healthz', (req, res) => {
res.status(200).json({ status: 'ok' });
});

app.listen(port, () => {
console.log(`server listening on ${port}`);
});
```

## Why `PORT` Matters

App Engine injects the serving port through an environment variable. If your Express app hard-codes `3000`, the local experience may work but deployment will fail or hang during startup.

Use this pattern everywhere:

```javascript
const port = Number(process.env.PORT || 8080);
app.listen(port);
```

## Run the App

```bash
npm install
PORT=8080 npm start
curl http://127.0.0.1:8080/healthz
```

Expected result:

```json
{"status":"ok"}
```

## Add App Engine-Like Environment Variables

Local runs do not automatically inject `GAE_SERVICE` or `GAE_VERSION`, but you can simulate them:

```bash
PORT=8080 GAE_SERVICE=$SERVICE_NAME GAE_VERSION=dev npm start
```

This is useful for code that stamps logs or responses with deployment metadata.

## Recommended Local Project Layout

```mermaid
flowchart TB
A[server.js] --> B[routes]
A --> C[middleware]
A --> D[config]
D --> E[process.env]
```

Keep the app shape simple at first:

- `server.js` for startup
- route modules for HTTP behavior
- middleware for logging and trace correlation
- config helper for environment variables

## Local Configuration Pattern

```javascript
function requireEnv(name, defaultValue) {
const value = process.env[name] || defaultValue;

if (!value) {
throw new Error(`Missing environment variable: ${name}`);
}

return value;
}

export const config = {
projectId: requireEnv('GOOGLE_CLOUD_PROJECT', 'local-project'),
serviceName: requireEnv('GAE_SERVICE', 'local'),
version: requireEnv('GAE_VERSION', 'dev')
};
```

## Local Validation Checklist

- `npm start` starts without interactive prompts
- the app listens on `process.env.PORT`
- `/healthz` returns a fast `200` response
- startup does not require writing to local disk
- logs are readable and do not contain secrets

!!! note
    App Engine restarts instances whenever versions change or instances recycle.
    If local startup is fragile, deployment startup will be fragile too.

## Common Mistakes

| Mistake | Why it causes trouble | Better approach |
|---|---|---|
| Listening on port `3000` only | App Engine injects its own serving port | Use `process.env.PORT || 8080` |
| Using `nodemon` as the production start command | App Engine expects a normal serving process | Keep `npm start` on `node server.js` |
| Storing config in source code | Hard to promote across environments | Use environment variables and Secret Manager |
| Writing durable state to local disk | App Engine instances are disposable | Use Firestore, Cloud SQL, or Cloud Storage |

## Next Step

Once the local server behaves well, move straight to [02 First Deploy](./02-first-deploy.md) and package the same app for App Engine Standard.

## See Also

- [Node.js Track Overview](./index.md)
- [02 First Deploy](./02-first-deploy.md)
- [03 Configuration](./03-configuration.md)
- [Node.js Runtime Reference](./nodejs-runtime.md)

## Sources

- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
- [Building an app with Node.js](https://cloud.google.com/appengine/docs/standard/nodejs/building-app)
