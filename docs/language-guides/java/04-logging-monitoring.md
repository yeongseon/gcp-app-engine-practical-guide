# Java Tutorial 4: Logging and Monitoring

A production Java service on App Engine should emit logs that help you answer three questions quickly: did the version start, is it serving requests correctly, and which dependency failed when it did not?

## Workflow Overview

```mermaid
flowchart LR
A[Spring Boot + SLF4J] --> B[stdout or stderr]
B --> C[Cloud Logging]
C --> D[Metrics and alerts]
C --> E[Trace correlation]
E --> F[Latency investigation]
```


## Logging Baseline

Use SLF4J with a concrete backend such as Logback. App Engine automatically collects standard output and standard error, so the simplest reliable pattern is still to emit structured or consistently formatted logs to the console.

Good baseline fields:

- severity
- service or component name
- request path
- version ID
- correlation or trace identifier
- dependency target when calling external services



## Example Logging Pattern

```java
private static final Logger logger = LoggerFactory.getLogger(OrderController.class);

logger.info("order accepted orderId={} service={} version={}", orderId, serviceName, versionId);
logger.warn("cloud sql latency elevated instance={} durationMs={}", instanceName, durationMs);
logger.error("task enqueue failed queue={} trace={}", queueName, traceId, ex);
```

Keep exception logs actionable: include the backend name, not only the stack trace.



## Monitoring and Trace Correlation

Cloud Logging gives you startup and request evidence. Cloud Monitoring gives you charts and alerts. Cloud Trace helps you connect user-facing latency to downstream calls.

Recommended baseline:

- request count and latency dashboards
- 5xx alerting per service
- startup failure alerting from logs or health metrics
- trace sampling aligned with your traffic profile



## What to Watch During Rollout

- First successful startup log for the new version
- Unexpected configuration warnings
- Request latency differences between stable and canary versions
- Database or Redis timeout spikes

!!! note
    If you cannot tell which version produced a log line, your rollout evidence is incomplete.
    Make version and service identity visible in startup and dependency logs.


## See Also

- [Java Guide Index](./index.md)
- [First Deploy](./02-first-deploy.md)
- [Cloud Logging Recipe](./recipes/cloud-logging.md)
- [Platform: Request Lifecycle](../../platform/request-lifecycle.md)
- [Operations: Monitoring](../../operations/monitoring.md)

## Sources

- [Cloud Logging documentation](https://cloud.google.com/logging/docs)
- [Cloud Trace documentation](https://cloud.google.com/trace/docs)
- [App Engine documentation](https://cloud.google.com/appengine/docs)
