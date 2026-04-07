# pyright: reportMissingImports=false, reportUnknownVariableType=false, reportUnknownMemberType=false, reportUntypedFunctionDecorator=false, reportUnknownParameterType=false
import os

from flask import Flask, jsonify

app = Flask(__name__)


def metadata():
    return {
        "project": os.getenv("GOOGLE_CLOUD_PROJECT", "unknown"),
        "service": os.getenv("GAE_SERVICE", "default"),
        "version": os.getenv("GAE_VERSION", "unknown"),
        "instance": os.getenv("GAE_INSTANCE", "unknown"),
        "environment": os.getenv("APP_ENV", "development"),
    }


@app.get("/")
def index():
    info = metadata()
    return jsonify(
        message="Hello from the App Engine Python reference app.",
        project=info["project"],
        service=info["service"],
        version=info["version"],
    )


@app.get("/healthz")
def healthz():
    return jsonify(status="ok", **metadata())


if __name__ == "__main__":
    app.run(host="0.0.0.0", port=int(os.getenv("PORT", "8080")))
