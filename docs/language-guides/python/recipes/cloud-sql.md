# Recipe: Connect a Python App Engine Service to Cloud SQL

Use Cloud SQL when your Flask app needs managed relational storage.
On App Engine Standard, the typical pattern is a Cloud SQL connection name, an authenticated connector or Unix socket path, and credentials sourced safely.

## When This Recipe Fits

Choose Cloud SQL when your application needs:

- relational joins or transactional updates
- compatibility with existing MySQL or PostgreSQL tooling
- managed backups, maintenance, and instance operations without self-managed database hosts

## Architecture

```mermaid
flowchart LR
A[Flask app on App Engine] --> B[Cloud SQL connector settings]
B --> C[Cloud SQL instance]
```

## app.yaml Pattern

```yaml
runtime: python312
env_variables:
  CLOUD_SQL_INSTANCE: $CLOUD_SQL_INSTANCE
```

Pair this with Secret Manager or another safe secret-delivery path for database credentials.

## Dependency Example

```text
Flask==3.1.0
SQLAlchemy==2.0.36
pg8000==1.31.2
```

## Python Example

```python
import os
from sqlalchemy import create_engine

instance = os.environ["CLOUD_SQL_INSTANCE"]
db_user = os.environ["DB_USER"]
db_name = os.environ["DB_NAME"]

engine = create_engine(
f"postgresql+pg8000://{db_user}:@/{db_name}?unix_sock=/cloudsql/{instance}/.s.PGSQL.5432"
)
```

## Security and Identity Guidance

- run the service with a dedicated service account
- grant only the Cloud SQL permissions the service actually needs
- retrieve passwords or connection secrets from Secret Manager, not source code
- document whether the service uses public IP or private IP connectivity

## Operational Notes

- Prefer private connectivity where architecture allows it.
- Keep database secrets out of `app.yaml`; fetch them from Secret Manager.
- Reuse pooled connections carefully to avoid excess connection churn during scale events.

## Validation Checklist

Confirm all of the following in a staging deployment before production rollout:

- the Cloud SQL instance exists in the intended project and region
- the service account can connect successfully
- application startup logs do not show connector or socket errors
- request latency stays acceptable under expected connection reuse behavior

## Verification

```bash
gcloud sql instances describe $CLOUD_SQL_INSTANCE --project=$PROJECT_ID
gcloud app logs read --project=$PROJECT_ID --service=$SERVICE_NAME --limit=20
```

## Common Failure Modes

- wrong instance connection name in configuration
- credentials loaded from the wrong environment
- connection spikes during autoscaling because pooling is not tuned
- private connectivity configured in the network but not in the service


## Failure Modes to Watch

- SQLAlchemy pool settings create too many concurrent connections during autoscaling and exhaust the Cloud SQL instance.
- The application is configured for a Unix socket path while the environment is actually using TCP or private IP connectivity.
- A Cloud SQL Auth Proxy or connector sidecar assumption from another platform leaks into App Engine and the app cannot connect.
- IAM database authentication or service-account-based access is enabled, but the database user mapping is incomplete.

## Validation Steps

1. Deploy with the intended connection method and verify startup logs show either the Unix socket path or TCP target you expect.
2. Run one read and one write transaction to confirm credentials, database selection, and network reachability all work end to end.
3. Generate a short burst of concurrent requests and confirm pool size, connection reuse, and database limits stay within plan.
4. Test the failure path by rotating credentials or removing access in staging so connection errors are observable and actionable.


## Design Notes

- Choose one connectivity model per service release—Unix socket, public TCP, or private IP—and document the operational tradeoff clearly.
- Tune connection pooling for autoscaling behavior instead of reusing defaults copied from long-lived VM deployments.
- Keep database authentication, secret delivery, and instance connection naming in one documented configuration contract.
- Plan observability around slow queries, connection failures, and pool saturation because those are the first production signals.

## See Also

- [Secret Manager](./secret-manager.md)
- [VPC Connector](./vpc-connector.md)
- [Configuration](../03-configuration.md)

## Sources

- [Use Cloud SQL](https://cloud.google.com/appengine/docs/standard/use-cloud-sql)
- [Connect from App Engine standard environment](https://cloud.google.com/sql/docs/postgres/connect-app-engine-standard)
- [Connect to Cloud SQL for MySQL from App Engine standard environment](https://cloud.google.com/sql/docs/mysql/connect-instance-app-engine)
