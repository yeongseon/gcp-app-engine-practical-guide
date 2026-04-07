# Scaling vs Latency

## When to Use

Use this page when latency grows during bursts, after idle periods, or when new instances appear to arrive too late to protect user-facing response times.

```mermaid
flowchart TD
    A[Traffic burst or idle wake-up] --> B[Warmup and slow request evidence]
    B --> C[Correlate instance churn with latency]
```

## Prerequisites

- Choose the burst window or idle-to-active transition window first.
- Pair slow-request data with warmup or health-related logs.
- Use Monitoring for instance count trends after you confirm the log timeline.

## Query

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
((httpRequest.latency>="1s") OR httpRequest.requestUrl="/_ah/warmup" OR textPayload:"warmup")
```

## Example Output

```text
timestamp                  signal
2026-04-07T09:00:00Z       /_ah/warmup for v20260407-2
2026-04-07T09:00:03Z       GET /api/search latency 1.8s
2026-04-07T09:00:05Z       GET /api/search latency 2.4s
2026-04-07T09:00:08Z       /_ah/warmup for another instance
```

## How to Read

- If slow requests and warmup logs cluster together, cold starts or slow scale-out are likely contributors.
- If slow requests grow with no warmup evidence, investigate backend saturation or CPU pressure.
- If warmup succeeds but user requests still stall, trace the application path after startup.

## Variations

- Restrict to one version during canary analysis:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    resource.labels.version_id="$VERSION_ID"
    ((httpRequest.latency>="1s") OR httpRequest.requestUrl="/_ah/warmup")
    ```

- Focus on very slow requests only:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    httpRequest.latency>="2s"
    ```

## See Also

- [Correlation Query Library](./index.md)
- [Instance Health](../platform/instance-health.md)
- [Latency Analysis](../http/latency-analysis.md)
- [Scaling Bottleneck Playbook](../../playbooks/performance/scaling-bottleneck.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
