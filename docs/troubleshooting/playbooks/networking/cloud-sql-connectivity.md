# Cloud SQL Connectivity Issues

Use this playbook when an App Engine service cannot connect to Cloud SQL or starts failing database operations after a deploy or scaling event.
The goal is to separate identity, configuration, and network-path problems.

## Diagnostic Flow

```mermaid
flowchart TD
    A[Connection failure] --> B{At startup or runtime?}
    B -->|Startup| C[Check logs and config]
    B -->|Runtime| D[Check connection pool and retries]
    C --> E[Validate instance name and credentials]
    D --> F[Validate pool sizing and dependency health]
    E --> G[Confirm network path]
    F --> G
```

## Immediate Checks

- confirm the service and version that are failing
- confirm the Cloud SQL instance name is correct
- confirm credentials or secret access still work
- confirm the service account has the required permissions
- confirm private connectivity is configured if the instance is private-only

## Typical Evidence to Collect

| Evidence | What it tells you |
|---|---|
| startup exception logs | config, socket, or auth failure |
| runtime request errors | transient backend or pool exhaustion |
| version-specific deployment time | whether the issue started with one release |
| Cloud SQL instance status | whether the database itself is available |

## Frequent Root Causes

- wrong `$CLOUD_SQL_INSTANCE` value
- password or secret rotation not reflected in runtime access
- missing VPC connector for private connectivity
- connection pool sized too aggressively for autoscaling behavior

## Commands

```bash
gcloud sql instances describe $CLOUD_SQL_INSTANCE --project=$PROJECT_ID
gcloud app logs read --project=$PROJECT_ID --service=$SERVICE_NAME --version=$VERSION_ID --limit=50
```

## Mitigation Strategy

1. Roll back to the last known-good version if the failure started with a deploy.
2. Fix configuration or identity errors first.
3. Revalidate networking only after configuration is confirmed.
4. Tune connection pool size if failures happen under load rather than at startup.

## See Also

- [Troubleshooting Index](../../index.md)
- [Python Cloud SQL Recipe](../../../language-guides/python/recipes/cloud-sql.md)
- [VPC Connector Recipe](../../../language-guides/python/recipes/vpc-connector.md)

## Sources

- [Use Cloud SQL](https://cloud.google.com/appengine/docs/standard/use-cloud-sql)
- [Connect from App Engine standard environment](https://cloud.google.com/sql/docs/postgres/connect-app-engine-standard)
