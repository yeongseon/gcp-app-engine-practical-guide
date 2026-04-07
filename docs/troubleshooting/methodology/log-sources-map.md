# Log Sources Map

Use this page to decide which App Engine, Cloud Logging, Cloud Audit Logs, and request data source should answer a specific troubleshooting question.

```mermaid
flowchart TB
    A[Question] --> B[Request logs]
    A --> C[Application logs]
    A --> D[Audit logs]
    A --> E[Metrics and trace]
```

## Source Map

| Source | Best question | Example filter or command |
|---|---|---|
| App Engine request logs | which requests failed or were slow? | `log_id("appengine.googleapis.com/request_log")` |
| Application logs | what exception or timeout occurred inside code? | `severity>=ERROR` plus message filters |
| Cloud Audit Logs | what platform change happened? | `log_id("cloudaudit.googleapis.com/activity")` |
| Domain mapping info | what hostname or certificate state is active? | `gcloud app domain-mappings describe` |
| VPC connector metadata | how is private egress configured? | `gcloud compute networks vpc-access connectors describe` |
| Cloud Monitoring / Trace | where is the time or saturation? | charts and span waterfalls |

## Reading Order by Incident Type

| Incident type | Suggested order |
|---|---|
| deploy failure | audit logs -> version list -> startup logs |
| 5xx spike | request logs -> app exceptions -> trace |
| scaling pain | slow requests -> warmup / health logs -> metrics |
| custom domain issue | domain mapping -> DNS and certificate state -> request presence |
| egress failure | app timeout logs -> connector config -> backend ACL |

## Query Skeletons

```text
resource.type="gae_app"
resource.labels.module_id="$SERVICE_NAME"
resource.labels.version_id="$VERSION_ID"
```

```text
log_id("cloudaudit.googleapis.com/activity")
resource.type="gae_app"
```

## Interpretation Tips

- The absence of request logs can be a powerful signal for edge, firewall, or front-door problems.
- Audit logs explain change events, not user impact by themselves.
- Trace is best when logs prove slowness but do not explain the waiting point.
- Service and version scope should be added before text matching whenever possible.

## See Also

- [Troubleshooting Hub](../index.md)
- [Evidence Map](../evidence-map.md)
- [Cloud Logging Query Library](../cloud-logging/index.md)
- [Troubleshooting Method](./troubleshooting-method.md)

## Sources

- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
