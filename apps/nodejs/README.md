# Node.js Reference App

Minimal Express application for Google App Engine Standard.

## Files

- `app.yaml` — App Engine runtime and scaling configuration
- `app.js` — Express application with root and health endpoints
- `package.json` — Node.js package definition

## Local Run

```bash
npm install
npm start
```

## Deploy

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

## Endpoints

- `/` — service metadata response
- `/healthz` — health check response
