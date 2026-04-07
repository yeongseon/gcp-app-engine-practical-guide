# Latency Analysis

## When to Use

Use this query when the service stays available but response times cross the user-visible threshold. It is best for isolating slow requests before you open Trace.

```mermaid
flowchart TD
    A[Latency SLO breach] --> B[Filter request logs]
    B --> C[Set latency threshold]
    C --> D[Add version and route clues]
```

## Prerequisites

- Define the initial latency threshold, such as `0.5s`, `1s`, or `2s`.
- Filter to one service first.
- Add version scope if the slowdown began during a rollout.

## Query

```text
resource.type="gae_app"
log_id("appengine.googleapis.com/request_log")
resource.labels.module_id="$SERVICE_NAME"
httpRequest.latency>="1s"
```

## Example Output

```text
timestamp                  httpRequest.latency  resource.labels.version_id  httpRequest.requestMethod  httpRequest.requestUrl
2026-04-07T03:20:41Z       1.842s               v20260407-2                 GET                        /products
2026-04-07T03:20:44Z       2.101s               v20260407-2                 POST                       /checkout
2026-04-07T03:21:02Z       1.233s               v20260406-5                 GET                        /healthz
```

## How to Read

- A single slow route often points to backend or code-path timing.
- Slow requests across many routes often point to scaling, CPU saturation, or common dependencies.
- If old and new versions are both slow, investigate shared backends before rolling back.

## Variations

- Add both status and latency to isolate slow failures:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    httpRequest.latency>="1s"
    httpRequest.status>=500
    ```

- Focus on a likely hot route:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    httpRequest.requestUrl:"/api/"
    httpRequest.latency>="750ms"
    ```

## See Also

- [HTTP Query Library](./index.md)
- [Slowest Requests](./slowest-requests.md)
- [Scaling vs Latency](../correlation/scaling-vs-latency.md)
- [High Latency Playbook](../../playbooks/performance/high-latency.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
