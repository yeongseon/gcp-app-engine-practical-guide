# Correlation Query Library

Use these pages when the hard part is not finding one error, but proving how one change or one scaling event relates to the user-visible symptom.

```mermaid
flowchart TD
    A[Change or burst] --> B[Timestamp correlation]
    B --> C[Request and app evidence]
    C --> D[Mitigation decision]
```

## Query Pages

| Page | Primary question |
|---|---|
| [Deploy vs Errors](./deploy-vs-errors.md) | Did a deployment or traffic change start the error pattern? |
| [Scaling vs Latency](./scaling-vs-latency.md) | Did burst scaling behavior align with latency growth? |

## See Also

- [Cloud Logging Query Library](../index.md)
- [Evidence Map](../../evidence-map.md)
- [High Latency Playbook](../../playbooks/performance/high-latency.md)
- [Traffic Split Issues Playbook](../../playbooks/deployment-availability/traffic-split-issues.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
