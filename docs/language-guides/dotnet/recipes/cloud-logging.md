# .NET Recipe: Cloud Logging

This recipe turns ASP.NET Core application logs into usable rollout, health, and dependency evidence in Cloud Logging.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Structured ASP.NET Core logs]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Component | Purpose |
|---|---|
| `Microsoft.Extensions.Logging` | Common logging abstraction |
| console logger or structured sink | Emits logs captured by App Engine |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
logger.LogInformation("Request accepted service={Service} version={Version} trace={TraceId}", serviceName, versionId, traceId);
logger.LogWarning("Redis latency high endpoint={Endpoint} durationMs={DurationMs}", endpoint, durationMs);
logger.LogError(exception, "Cloud SQL query failed service={Service} trace={TraceId}", serviceName, traceId);
```

## Operational Checklist

- Include service and version identity in startup logs.
- Use structured placeholders rather than concatenated strings.
- Do not log secrets, tokens, or raw credentials.
- Align log messages with alert queries and dashboards.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- `Google.Cloud.Diagnostics.AspNetCore3` middleware can be registered in the wrong order, causing request trace context or exception reporting to be incomplete.
- `ILogger` providers can duplicate or suppress entries when console logging, Google diagnostics integration, and custom filters are layered without a clear plan.
- Severity mapping can become misleading when application code logs expected business failures as `Error` or throws exceptions that should remain structured warnings.
- Structured fields such as trace IDs, service names, or dependency identifiers disappear when logs fall back to plain string interpolation instead of named placeholders.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm startup logs include service name, version, and environment details through the configured `ILogger` pipeline.
- Trigger one handled warning and one unhandled exception to verify Cloud Logging receives the expected severity and stack trace shape.
- Confirm request and dependency logs carry consistent trace or correlation identifiers when Google diagnostics middleware is enabled.
- Query Cloud Logging for a known structured field and verify it is searchable rather than buried inside a plain message string.


## Design Notes

- Keep `ILogger` as the primary abstraction and add Google-specific middleware or providers around it instead of bypassing the standard ASP.NET Core logging model.
- Decide severity rules up front so application exceptions, validation failures, and dependency warnings map to useful Cloud Logging levels.
- Prefer structured placeholders for request IDs, tenant IDs, queue names, and dependency targets so logs remain queryable after deployment.
- Treat logging configuration as part of runtime behavior and review it after package, middleware, or environment changes.

## See Also

- [.NET Recipes Index](./index.md)
- [Logging and Monitoring](../04-logging-monitoring.md)
- [Cloud SQL Recipe](./cloud-sql.md)
- [Reference: Cloud Logging Queries](../../../reference/cloud-logging-queries.md)
- [Troubleshooting Index](../../../troubleshooting/index.md)

## Sources

- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
