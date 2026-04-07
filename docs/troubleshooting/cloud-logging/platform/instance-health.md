# Instance Health

## When to Use

Use this query when instances keep restarting, warmup behavior looks suspicious, or health-related requests appear tied to instability.

```mermaid
flowchart LR
    A[Unstable instances] --> B[Inspect health, warmup, and start/stop related requests]
    B --> C[Compare with startup errors and latency spikes]
```

## Prerequisites

- Identify the affected version first.
- Keep the window narrow around restart loops or scale events.
- Review health endpoints, warmup paths, and app startup logs together.

## Query

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
(httpRequest.requestUrl="/_ah/health" OR httpRequest.requestUrl="/_ah/start" OR httpRequest.requestUrl="/_ah/stop" OR httpRequest.requestUrl="/_ah/warmup" OR textPayload:"warmup")
```

## Example Output

```text
timestamp                  httpRequest.requestUrl  httpRequest.status  resource.labels.version_id
2026-04-07T01:06:10Z       /_ah/start             200                 v20260407-2
2026-04-07T01:06:19Z       /_ah/health            500                 v20260407-2
2026-04-07T01:06:29Z       /_ah/warmup            504                 v20260407-2
```

## How to Read

- Repeated `/_ah/health` failures suggest the process starts but does not become ready.
- `/_ah/warmup` timeouts often mean initialization work is too heavy or a backend blocks the request path.
- If these logs are absent, look for application startup logs and deployment audit events instead.

## Variations

- Widen the scope to all versions of the service to compare stability:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    (httpRequest.requestUrl="/_ah/health" OR httpRequest.requestUrl="/_ah/warmup")
    ```

- Focus on failed health traffic only:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    httpRequest.status>=500
    (httpRequest.requestUrl="/_ah/health" OR httpRequest.requestUrl="/_ah/warmup")
    ```

## See Also

- [Platform Query Library](./index.md)
- [Startup Errors](../application/startup-errors.md)
- [Instance Restart Loop Playbook](../../playbooks/deployment-availability/instance-restart-loop.md)
- [Warmup Request Timeout Playbook](../../playbooks/deployment-availability/warmup-request-timeout.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/how-instances-are-managed](https://cloud.google.com/appengine/docs/standard/how-instances-are-managed)
- [cloud.google.com/appengine/docs/standard/configuring-warmup-requests](https://cloud.google.com/appengine/docs/standard/configuring-warmup-requests)
- [cloud.google.com/appengine/docs/flexible/reference/app-yaml](https://cloud.google.com/appengine/docs/flexible/reference/app-yaml)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
