# Platform Query Library

Use these queries when the key question is about deploy events, service-version state changes, health probes, or instance lifecycle behavior rather than application code alone.

```mermaid
flowchart LR
    A[Platform symptom] --> B[Deploy events]
    A --> C[Instance health events]
```

## Query Pages

| Page | Primary question |
|---|---|
| [Deploy Events](./deploy-events.md) | What changed in App Engine control plane state? |
| [Instance Health](./instance-health.md) | Are health probes, warmup requests, or instance-lifecycle signals explaining instability? |

## See Also

- [Cloud Logging Query Library](../index.md)
- [Architecture Overview](../../architecture-overview.md)
- [Version Rollback Playbook](../../playbooks/deployment-availability/version-rollback.md)
- [Warmup Request Timeout Playbook](../../playbooks/deployment-availability/warmup-request-timeout.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/splitting-traffic](https://cloud.google.com/appengine/docs/standard/splitting-traffic)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/flexible/troubleshooting](https://cloud.google.com/appengine/docs/flexible/troubleshooting)
