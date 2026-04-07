# 5xx Trends

## When to Use

Use this query when HTTP 500, 502, 503, or 504 responses increased and you need to see whether the failures cluster around one App Engine service, one version, or one time window.

```mermaid
flowchart LR
    A[5xx alert or user report] --> B[Filter request logs to one service]
    B --> C[Add failing version or time window]
    C --> D[Compare before and after deploy]
```

## Prerequisites

- Confirm the affected service name and approximate incident start time.
- Add `resource.labels.version_id="$VERSION_ID"` if one release is suspicious.
- Use a short window around the alert or deploy.

## Query

```text
resource.type="gae_app"
log_id("appengine.googleapis.com/request_log")
resource.labels.module_id="$SERVICE_NAME"
httpRequest.status>=500
```

## Example Output

```text
timestamp                  httpRequest.status  resource.labels.version_id  httpRequest.requestMethod  httpRequest.requestUrl
2026-04-07T02:14:11Z       503                 v20260407-2                 GET                        /api/orders
2026-04-07T02:14:12Z       503                 v20260407-2                 GET                        /api/orders
2026-04-07T02:15:01Z       500                 v20260407-2                 POST                       /checkout
```

## How to Read

- If almost all failures belong to one version, investigate that rollout first.
- If failures span multiple versions, look for shared dependencies, edge problems, or saturation.
- If 503 dominates, suspect unhealthy instances or insufficient warm capacity before assuming code exceptions.

## Variations

- Add a specific version:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    resource.labels.version_id="$VERSION_ID"
    httpRequest.status>=500
    ```

- Focus on gateway-style failures only:

    ```text
    resource.type="gae_app"
    log_id("appengine.googleapis.com/request_log")
    resource.labels.module_id="$SERVICE_NAME"
    (httpRequest.status=502 OR httpRequest.status=503 OR httpRequest.status=504)
    ```

## See Also

- [HTTP Query Library](./index.md)
- [Runtime Exceptions](../application/runtime-exceptions.md)
- [High Latency Playbook](../../playbooks/performance/high-latency.md)
- [Health Check Failure Playbook](../../playbooks/deployment-availability/health-check-failure.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
