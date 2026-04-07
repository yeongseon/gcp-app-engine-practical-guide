# .NET Tutorial 4: Logging and Monitoring

ASP.NET Core already gives you a strong logging abstraction. On App Engine Flexible, the main task is to make those logs useful in Cloud Logging and to pair them with health, latency, and dependency signals.

## Workflow Overview

```mermaid
flowchart LR
A[Microsoft.Extensions.Logging] --> B[Console output]
B --> C[Cloud Logging]
C --> D[Monitoring dashboards]
C --> E[Trace and investigation workflow]
```


## Logging Baseline

The simplest reliable pattern is still to emit structured console logs and let App Engine collect them.

Recommended fields:

- `Service`
- `Version`
- request path or handler
- dependency target
- correlation ID or trace identifier
- exception type for failures



## Example

```csharp
app.MapGet("/healthz", (ILogger<Program> logger) =>
{
logger.LogInformation("Health check passed service={Service} version={Version}", serviceName, versionId);
return Results.Ok(new { status = "ok" });
});
```

Keep startup logs explicit so you can distinguish application boot failures from later request failures.



## Monitoring Baseline

- request count, latency, and error rate dashboards
- alerts on elevated 5xx or failed health checks
- dependency-specific warnings for Cloud SQL, Redis, or outbound HTTP timeouts
- rollout dashboards filtered by service and version



## What to Watch During Deployment

- health check failures during container start
- port binding errors
- authentication failures to managed services
- request latency differences between versions

!!! tip
    If every failure only shows up as a generic container exception, improve logging before adding more complexity.
    Observability debt is one of the fastest ways to make Flexible deployments feel unpredictable.



## Logging Review Questions

- Can you tell which version produced each startup log line?
- Do dependency failures identify the backend that failed?
- Are alerts tied to conditions that require action, not only noise?
- Can an operator correlate a user complaint to logs and traces quickly?

## See Also

- [.NET Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Cloud Logging Recipe](./recipes/cloud-logging.md)
- [Operations: Monitoring](../../operations/monitoring.md)
- [Troubleshooting Index](../../troubleshooting/index.md)

## Sources

- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
