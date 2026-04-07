# First 10 Minutes

These checklists are for the first response window, when the goal is to stabilize impact, protect evidence, and choose the right playbook instead of solving every root cause immediately.

```mermaid
flowchart LR
    A[Alert or report] --> B[Contain user impact]
    B --> C[Collect scoped evidence]
    C --> D[Choose playbook]
```

## How to Use These Checklists

- Stay within the first ten minutes unless a mitigation requires more time.
- Prefer reversible mitigations such as rollback, traffic reduction, or route isolation.
- Record the affected service, version, and UTC timestamp before you make changes.

## Checklists

| Checklist | Use when |
|---|---|
| [Deployment Failures](./deployment-failures.md) | deploy command fails or new version never becomes healthy |
| [5xx Errors](./5xx-errors.md) | users see server errors right now |
| [Scaling Issues](./scaling-issues.md) | latency or errors worsen under burst or after idle periods |

## Common First-Response Commands

```bash
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app services describe $SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=25
```

## See Also

- [Troubleshooting Hub](../index.md)
- [Decision Tree](../decision-tree.md)
- [Playbooks](../playbooks/index.md)
- [Lab Guides](../lab-guides/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
