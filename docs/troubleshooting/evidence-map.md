# Evidence Map

Collecting the right evidence is the fastest way to reject weak hypotheses. This page maps common App Engine troubleshooting questions to the most useful data source, command, and interpretation rule.

```mermaid
flowchart LR
    A[Question] --> B[Choose source]
    B --> C[Collect scoped evidence]
    C --> D[Interpret against one hypothesis]
    D --> E[Mitigate or continue]
```

## Evidence Sources at a Glance

| Evidence source | Best for | Weak for | Typical command or console view |
|---|---|---|---|
| `gcloud app versions list` | version inventory, serving status, traffic rollouts | request-level root cause | `gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID` |
| `gcloud app services describe` | traffic split, service routing, split method | runtime stack traces | `gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID` |
| `gcloud app logs read` | recent version-specific startup and app errors | long historical correlation across services | `gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=100` |
| Cloud Logging query | precise filters by service, version, status, message | deployment topology alone | Logs Explorer or `gcloud logging read` |
| Cloud Audit Logs | deploy and config changes | request latency root cause | version creation, traffic updates, mapping changes |
| Cloud Monitoring | rates, percentiles, resource trends | detailed exception context | dashboards and alert charts |
| Cloud Trace | backend latency and slow path analysis | deployment success | trace waterfall and span timing |
| Domain mapping view | custom domain and certificate state | app-level exception details | `gcloud app domain-mappings list --project=$PROJECT_ID` |
| VPC connector metadata | private egress diagnosis | HTTP route logic | `gcloud compute networks vpc-access connectors describe $VPC_CONNECTOR --region=$REGION --project=$PROJECT_ID` |

## Evidence by Symptom

| Symptom | First evidence | Follow-up evidence |
|---|---|---|
| deploy fails | deploy output, audit logs, version list | startup logs, health-check behavior |
| 5xx spike | request logs filtered to status `>=500` | trace, backend logs, version comparison |
| latency regression | slow request logs and trace | scaling metrics, warmup frequency |
| restart loop | startup logs, health-related requests | memory or CPU signals, dependency initialization |
| custom domain SSL issue | domain mapping and certificate state | DNS propagation, service response path |
| VPC egress failure | connector config, egress mode, timeout logs | backend ACL, firewall, Cloud NAT path |

## Time-Correlation Rules

```mermaid
sequenceDiagram
    participant Deploy as Deploy event
    participant Traffic as Traffic change
    participant Errors as Error logs
    participant Scale as Scaling behavior
    Deploy->>Traffic: New version promoted
    Traffic->>Errors: Error or latency pattern begins
    Errors->>Scale: More instances created or replaced
```

- Always align evidence to one UTC time window.
- Start with the first minute the symptom appeared, not the current minute.
- Compare before, during, and after the change event.
- If the error predates the change, the change may be noise rather than cause.

## Recommended Commands

```bash
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=100
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME" AND resource.labels.version_id="$VERSION_ID"' --project=$PROJECT_ID --limit=50
gcloud app domain-mappings list --project=$PROJECT_ID
gcloud compute networks vpc-access connectors describe $VPC_CONNECTOR --region=$REGION --project=$PROJECT_ID
```

## Evidence Handling Rules

1. Scope first, then read.
2. Prefer one clean query over many loose keyword searches.
3. Keep raw evidence before remediation so rollback validation is possible.
4. Reject a hypothesis when evidence clearly contradicts it.
5. Treat missing evidence as a signal to change source, not to guess harder.

## What Strong Evidence Looks Like

- a timestamped version change followed by version-specific errors
- a trace showing most latency in one backend span
- a connector configuration mismatch paired with backend timeouts
- a certificate provisioning state that explains browser TLS warnings

## What Weak Evidence Looks Like

- project-wide warning logs with no service or version filter
- screenshots without timestamps
- metrics that do not distinguish stable and canary versions
- one successful curl while users still report intermittent failures

## See Also

- [Troubleshooting Hub](./index.md)
- [Cloud Logging Query Library](./cloud-logging/index.md)
- [Quick Diagnosis Cards](./quick-diagnosis-cards.md)
- [Troubleshooting Method](./methodology/troubleshooting-method.md)
- [Log Sources Map](./methodology/log-sources-map.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/logging/docs/view/logging-query-language](https://cloud.google.com/logging/docs/view/logging-query-language)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
