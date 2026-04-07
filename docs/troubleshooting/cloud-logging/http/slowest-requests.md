# Slowest Requests

## When to Use

Use this query when you already know latency is elevated and want to inspect the worst individual requests, routes, or methods inside the incident window.

```mermaid
flowchart LR
    A[Slow service] --> B[Pick incident window]
    B --> C[Filter to very slow requests]
    C --> D[Inspect URLs and versions]
```

## Prerequisites

- Set a higher latency threshold than your normal investigation threshold so the output stays readable.
- Restrict the time range in Logs Explorer to the burst or deploy window.
- Add version scope for canary analysis.

## Query

```text
resource.type="gae_app"
log_id("appengine.googleapis.com/request_log")
resource.labels.module_id="$SERVICE_NAME"
httpRequest.latency>="2s"
```

## Example Output

```text
timestamp                  httpRequest.latency  resource.labels.version_id  httpRequest.requestMethod  httpRequest.requestUrl
2026-04-07T03:42:08Z       4.812s               v20260407-2                 POST                       /checkout
2026-04-07T03:42:14Z       3.997s               v20260407-2                 GET                        /api/report
2026-04-07T03:42:22Z       3.104s               v20260407-2                 GET                        /products/featured
```

## How to Read

- If the worst requests cluster on one route, trace that code path and its dependencies.
- If the worst requests are spread across many routes, investigate shared startup, CPU, or backend bottlenecks.
- If only the newest version appears, compare its startup and dependency initialization changes with stable.

## Variations

- Filter to one method when write paths are slower than reads:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    httpRequest.requestMethod="POST"
    httpRequest.latency>="2s"
    ```

- Compare one stable and one canary version:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    (resource.labels.version_id="stable-version" OR resource.labels.version_id="$VERSION_ID")
    httpRequest.latency>="2s"
    ```

## See Also

- [HTTP Query Library](./index.md)
- [Latency Analysis](./latency-analysis.md)
- [Cold Start Latency Playbook](../../playbooks/performance/cold-start-latency.md)
- [Scaling Bottleneck Playbook](../../playbooks/performance/scaling-bottleneck.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
