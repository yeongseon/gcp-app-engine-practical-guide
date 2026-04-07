# HTTP Query Library

Use these queries when users experience request failures, latency spikes, or one route appears slower than the rest of the service.

```mermaid
flowchart TD
    A[HTTP symptom] --> B[5xx rate]
    A --> C[Latency distribution]
    A --> D[Slowest paths]
```

## Query Pages

| Page | Primary question |
|---|---|
| [5xx Trends](./5xx-trends.md) | Are request failures clustered by version, time, or burst? |
| [Latency Analysis](./latency-analysis.md) | Which requests crossed the slow threshold and when? |
| [Slowest Requests](./slowest-requests.md) | Which URLs and methods are the biggest outliers? |

## Scope Pattern

```text
resource.type="gae_app"
log_id("appengine.googleapis.com/request_log")
resource.labels.module_id="$SERVICE_NAME"
```

## Read These Queries Correctly

- Request-log filters are strongest when paired with service and version metadata.
- Slow requests are not always errors; keep latency and status side by side.
- Use Trace when the logs show slow completion but not where time was spent.

## See Also

- [Cloud Logging Query Library](../index.md)
- [Application Query Library](../application/index.md)
- [High Latency Playbook](../../playbooks/performance/high-latency.md)
- [5xx Errors: First 10 Minutes](../../first-10-minutes/5xx-errors.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
