# Run a Flask App Locally for App Engine

This tutorial prepares a Flask service for App Engine by matching local behavior to the Python standard runtime as closely as practical.
Use `dev_appserver.py` if you want App Engine-style local emulation, or use Gunicorn when you want production-like Python process startup.

## Prerequisites

- Python 3.9+ installed locally.
- `pip` and `venv` available.
- Google Cloud CLI installed if you want to use `dev_appserver.py`.
- A clean project directory.

## What You'll Build

You will build a minimal Flask app that:

- runs with the Flask development server for quick iteration
- runs with Gunicorn using the same WSGI callable App Engine can start
- includes `app.yaml` so the same folder can later be deployed

Project target structure:

```text
.
├── app.yaml
├── main.py
└── requirements.txt
```

## Steps

1. Create and activate a virtual environment.

```bash
python3 -m venv .venv
source .venv/bin/activate
python3 -m pip install --upgrade pip
```

2. Install Flask and Gunicorn.

```bash
python3 -m pip install Flask gunicorn
python3 -m pip freeze > requirements.txt
```

3. Create `main.py` with an App Engine-friendly Flask app object.

```python
from flask import Flask

app = Flask(__name__)


@app.get("/")
def index():
    return {"message": "ok", "platform": "app-engine"}


if __name__ == "__main__":
    app.run(host="127.0.0.1", port=8080, debug=True)
```

4. Create a minimal `app.yaml`.

```yaml
runtime: python312
entrypoint: gunicorn --bind :$PORT main:app
```

5. Run the Flask development server for fast code/test loops.

```bash
python3 main.py
```

6. Run Gunicorn to validate the production entrypoint path.

```bash
gunicorn --bind :8080 --workers 2 main:app
```

7. Optional: run the App Engine local development server.

```bash
dev_appserver.py app.yaml
```

```mermaid
sequenceDiagram
participant Dev as Developer
participant Flask as Flask Dev Server
participant Gunicorn as Gunicorn
participant GAE as App Engine Runtime

Dev->>Flask: python3 main.py
Dev->>Gunicorn: gunicorn --bind :8080 main:app
Gunicorn->>GAE: Same main:app callable model
```

## Local Mode Tradeoffs

| Mode | Best use | Notes |
|---|---|---|
| Flask dev server | Fast iteration | Not production-like |
| Gunicorn | Entrypoint validation | Closest to explicit App Engine startup |
| `dev_appserver.py` | Legacy-style local emulation | Useful for local App Engine workflow checks |

## Verification

Run these checks before your first deploy:

```bash
python3 -m pip show Flask
python3 -m pip show gunicorn
python3 <<'PY'
from main import app
print(app.url_map)
PY
gunicorn --check-config --bind :8080 --workers 2 main:app
```

Expected results:

- `main.py` exports `app`.
- `/` appears in the Flask URL map.
- Gunicorn configuration validates.
- `requirements.txt` contains the packages your app needs.

## See Also

- [First Deploy](./02-first-deploy.md)
- [Configuration](./03-configuration.md)
- [Python Runtime](./python-runtime.md)

## Sources

- [Python 3 runtime environment](https://cloud.google.com/appengine/docs/standard/python3/runtime)
- [Defining runtime settings](https://cloud.google.com/appengine/docs/standard/python3/configuring-your-app-with-app-yaml)
- [Using the local development server](https://cloud.google.com/appengine/docs/standard/tools/using-local-server)
