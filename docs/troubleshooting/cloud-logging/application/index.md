# Application Query Library

Use these queries when the symptom points at startup behavior, exception handling, or application log messages rather than pure request-level status codes.

```mermaid
flowchart TD
    A[Application symptom] --> B[Startup logs]
    A --> C[Runtime exceptions]
```

## Query Pages

| Page | Primary question |
|---|---|
| [Startup Errors](./startup-errors.md) | Why did a version fail during initialization or never become healthy? |
| [Runtime Exceptions](./runtime-exceptions.md) | Which application errors are surfacing during active request handling? |

## Why Application Queries Matter

Request logs show that something failed. Application logs explain what failed inside the process. Use them together during rollout analysis.

## See Also

- [Cloud Logging Query Library](../index.md)
- [Platform Query Library](../platform/index.md)
- [Deploy Fails Playbook](../../playbooks/deployment-availability/deploy-fails.md)
- [Instance Restart Loop Playbook](../../playbooks/deployment-availability/instance-restart-loop.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
