# Environment Variables

App Engine exposes runtime metadata through built-in environment variables. These variables help the application understand where it is running without hardcoding deployment-specific values.

Use them for logging context, version-aware behavior, and runtime inspection, not for secrets.

## Runtime Context Model

```mermaid
flowchart LR
    A[App Engine runtime] --> B[Service metadata]
    A --> C[Version metadata]
    A --> D[Instance metadata]
    A --> E[Port and environment context]
```

## Common Built-In Variables

| Variable | Meaning | Typical use |
|---|---|---|
| `GAE_APPLICATION` | App Engine application identifier | Log environment context |
| `GAE_ENV` | Runtime environment marker | Confirm App Engine execution |
| `GAE_SERVICE` | Current service name | Tag logs and traces |
| `GAE_VERSION` | Current version ID | Version-aware diagnostics |
| `GAE_INSTANCE` | Current instance identifier | Instance-level troubleshooting |
| `GOOGLE_CLOUD_PROJECT` | Current project ID | Client library defaults |
| `PORT` | Port the application should listen on | Runtime binding |

## How to Use These Variables Safely

Good uses:

- emit `GAE_SERVICE` and `GAE_VERSION` into structured logs
- show version metadata on internal diagnostics endpoints
- bind the process to `$PORT`
- pass `GOOGLE_CLOUD_PROJECT` into SDK defaults when helpful

Bad uses:

- storing secrets in environment variables committed to source control
- branching core business logic in fragile ways based on version IDs
- assuming instance identity is stable over time

## Example Logging Patterns

Python:

```python
import os

service = os.getenv("GAE_SERVICE", "unknown")
version = os.getenv("GAE_VERSION", "unknown")
```

Node.js:

```javascript
const service = process.env.GAE_SERVICE || "unknown";
const version = process.env.GAE_VERSION || "unknown";
```

.NET:

```csharp
var service = Environment.GetEnvironmentVariable("GAE_SERVICE") ?? "unknown";
```

## Environment Variables You Define

Custom environment variables in `app.yaml` should contain only non-secret configuration.

Example:

```yaml
env_variables:
    APP_ENV: production
    FEATURE_FLAG_X: "false"
```

Use Secret Manager instead when values are sensitive.

## Operational Uses

| Need | Useful variable |
|---|---|
| Identify which service emitted a log | `GAE_SERVICE` |
| Compare stable and canary behavior | `GAE_VERSION` |
| Confirm runtime execution context | `GAE_ENV` |
| Bind the server correctly | `PORT` |
| Initialize Google Cloud SDK clients | `GOOGLE_CLOUD_PROJECT` |

## Common Mistakes

- assuming environment variables replace proper secret management
- not recording service and version in logs during rollout analysis
- ignoring `$PORT` and binding to a hardcoded port
- depending on instance identity as though it were durable infrastructure

!!! tip
    The most useful App Engine variables in production are usually `GAE_SERVICE`, `GAE_VERSION`, and `PORT`. Two improve observability, and one keeps the process deployable.

## Quick Checklist

- The app binds to `PORT`.
- Structured logs include service and version.
- Custom env vars exclude secrets.
- Diagnostic endpoints do not expose sensitive values.
- Operators know which variables are platform-provided versus app-defined.

## See Also

- [Operations: Environment Management](../operations/environment-management.md)
- [Operations: Monitoring](../operations/monitoring.md)
- [Cloud Logging Queries](./cloud-logging-queries.md)
- [App Engine Diagnostics](./app-engine-diagnostics.md)
- [gcloud CLI Cheatsheet](./gcloud-cli-cheatsheet.md)

## Sources

- [App Engine environment variables](https://cloud.google.com/appengine/docs/standard/reference/environment)
- [App Engine app.yaml reference](https://cloud.google.com/appengine/docs/standard/reference/app-yaml)
- [Google Cloud project configuration](https://cloud.google.com/docs/quotas/set-quota-project)
