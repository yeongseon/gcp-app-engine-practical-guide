# Runtime Exceptions

## When to Use

Use this query when requests reach the application but fail because of unhandled exceptions, dependency errors, serialization problems, or permission issues during live traffic.

```mermaid
flowchart TD
    A[Request reaches app] --> B[Unhandled exception or backend error]
    B --> C[Filter runtime errors by service and version]
```

## Prerequisites

- Start with the affected service.
- Add version scope if the error spike correlates with rollout.
- Keep the time range narrow enough to align with the incident window.

## Query

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
severity>=ERROR
(textPayload:"Exception" OR textPayload:"Traceback" OR jsonPayload.message:"Exception" OR jsonPayload.message:"Unhandled")
```

## Example Output

```text
timestamp                  severity  resource.labels.version_id  textPayload
2026-04-07T04:11:33Z       ERROR     v20260407-2                 Unhandled exception in checkout handler
2026-04-07T04:11:34Z       ERROR     v20260407-2                 Timeout contacting redis backend
2026-04-07T04:11:35Z       ERROR     v20260406-5                 Permission denied for secret access
```

## How to Read

- If the exception text names one backend, jump to that backend path immediately.
- If the same exception appears on stable and canary versions, the issue may be shared configuration or dependency health rather than release-specific code.
- If runtime errors appear only after slow requests, inspect Trace for upstream delay.

## Variations

- Focus on permission and identity failures:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    severity>=ERROR
    (textPayload:"Permission denied" OR textPayload:"403" OR jsonPayload.message:"PERMISSION_DENIED")
    ```

- Focus on backend timeout patterns:

    ```text
    resource.type="gae_app"
    resource.labels.module_id="$SERVICE_NAME"
    severity>=ERROR
    (textPayload:"timeout" OR textPayload:"deadline" OR jsonPayload.message:"timeout")
    ```

## See Also

- [Application Query Library](./index.md)
- [5xx Trends](../http/5xx-trends.md)
- [High Latency Playbook](../../playbooks/performance/high-latency.md)
- [Egress Connectivity Playbook](../../playbooks/networking/egress-connectivity.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
