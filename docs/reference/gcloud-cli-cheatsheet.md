# gcloud CLI Cheatsheet

This page collects the App Engine `gcloud` commands operators use most often for deployment, traffic control, version review, and configuration management.

All examples use long flags and repository-standard variables.

## Common Command Areas

```mermaid
flowchart TB
    A[gcloud app] --> B[Deploy]
    A --> C[Services]
    A --> D[Versions]
    A --> E[Traffic]
    A --> F[Logs]
    A --> G[Browse and describe]
```

## Core Variables

| Variable | Meaning |
|---|---|
| `$PROJECT_ID` | Google Cloud project ID |
| `$SERVICE_NAME` | App Engine service name |
| `$VERSION_ID` | App Engine version identifier |
| `$REGION` | Region used for surrounding resources or governance context |

## Deployment Commands

Deploy an app version:

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID
```

Deploy without automatic promotion:

```bash
gcloud app deploy app.yaml \
    --project=$PROJECT_ID \
    --version=$VERSION_ID \
    --no-promote
```

Deploy multiple config files together:

```bash
gcloud app deploy app.yaml dispatch.yaml cron.yaml \
    --project=$PROJECT_ID
```

## Service and Version Inventory

List services:

```bash
gcloud app services list \
    --project=$PROJECT_ID
```

List versions for one service:

```bash
gcloud app versions list \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Describe a version:

```bash
gcloud app versions describe $VERSION_ID \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

## Traffic Management

Split traffic gradually by IP:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits stable=0.9,$VERSION_ID=0.1 \
    --split-by=ip
```

Split traffic by cookie:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits stable=0.95,$VERSION_ID=0.05 \
    --split-by=cookie
```

Send all traffic back to stable:

```bash
gcloud app services set-traffic $SERVICE_NAME \
    --project=$PROJECT_ID \
    --splits stable=1
```

## Version Cleanup

Delete an unused version:

```bash
gcloud app versions delete $VERSION_ID \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Delete several versions:

```bash
gcloud app versions delete $VERSION_ID old-v1 old-v2 \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

## Logs and Runtime Inspection

Read recent logs:

```bash
gcloud app logs read \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

Read recent logs for a version limit:

```bash
gcloud app logs read \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME \
    --version=$VERSION_ID \
    --limit=100
```

Browse the live service:

```bash
gcloud app browse \
    --project=$PROJECT_ID \
    --service=$SERVICE_NAME
```

## Configuration Deployment

Deploy only cron settings:

```bash
gcloud app deploy cron.yaml \
    --project=$PROJECT_ID
```

Deploy only dispatch rules:

```bash
gcloud app deploy dispatch.yaml \
    --project=$PROJECT_ID
```

## Operations Command Patterns

| Need | Command family |
|---|---|
| New release | `gcloud app deploy` |
| Canary or rollback | `gcloud app services set-traffic` |
| Inventory review | `gcloud app services list`, `gcloud app versions list` |
| Cleanup | `gcloud app versions delete` |
| Runtime evidence | `gcloud app logs read`, `gcloud app browse` |

## Safe Usage Reminders

- prefer `--no-promote` when rollout risk is nontrivial
- name versions clearly before deployment
- confirm the stable rollback target before deleting any version
- scope log reads by service and version during incident work

## See Also

- [Operations: Traffic Splitting](../operations/traffic-splitting.md)
- [Operations: Version Management](../operations/version-management.md)
- [Operations: Cron and Task Queues](../operations/cron-and-task-queues.md)
- [Cloud Logging Queries](./cloud-logging-queries.md)
- [App Engine Diagnostics](./app-engine-diagnostics.md)

## Sources

- [gcloud app reference](https://cloud.google.com/sdk/gcloud/reference/app)
- [gcloud app deploy](https://cloud.google.com/sdk/gcloud/reference/app/deploy)
- [gcloud app services set-traffic](https://cloud.google.com/sdk/gcloud/reference/app/services/set-traffic)
- [gcloud app versions](https://cloud.google.com/sdk/gcloud/reference/app/versions)
