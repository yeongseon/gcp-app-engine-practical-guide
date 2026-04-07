# Python Reference App

Minimal Flask application for Google App Engine Standard.

## Files

- `app.yaml` — App Engine runtime and scaling configuration
- `main.py` — Flask application with root and health endpoints
- `requirements.txt` — Python dependencies

## Local Run

```bash
python3 -m venv .venv
source .venv/bin/activate
pip install --requirement requirements.txt
python main.py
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
