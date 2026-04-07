# Recipe: Cloud SQL

Use this recipe to connect an Express service on App Engine to a Cloud SQL database.

## Architecture

```mermaid
flowchart LR
A[Express app] --> B[Cloud SQL connector or socket path]
B --> C[Cloud SQL instance]
```

## App Configuration

```yaml
runtime: nodejs22
env_variables:
  DB_USER: appuser
  DB_NAME: appdb
  CLOUD_SQL_INSTANCE: $CLOUD_SQL_INSTANCE
```

## Express Example

```javascript
import express from 'express';
import mysql from 'mysql2/promise';

const app = express();

const pool = mysql.createPool({
user: process.env.DB_USER,
password: process.env.DB_PASSWORD,
database: process.env.DB_NAME,
socketPath: `/cloudsql/${process.env.CLOUD_SQL_INSTANCE}`
});

app.get('/db-time', async (req, res, next) => {
try {
const [rows] = await pool.query('SELECT NOW() AS current_time');
res.json(rows[0]);
} catch (error) {
next(error);
}
});
```

Store `DB_PASSWORD` in Secret Manager rather than `app.yaml`.

## Deployment Checklist

```bash
gcloud app deploy --project=$PROJECT_ID --version=$VERSION_ID
gcloud app logs tail --service=$SERVICE_NAME --project=$PROJECT_ID
```

Verify these points after deployment:

- the service account has Cloud SQL access
- the instance connection name in `$CLOUD_SQL_INSTANCE` is correct
- the app creates connections only when needed
- startup still completes quickly

## Operational Notes

- grant the App Engine service account access to the Cloud SQL instance
- keep connection pools conservative because App Engine scales horizontally
- place the database in a region that keeps latency reasonable

## When to Use This Pattern

Choose Cloud SQL when you need:

- relational transactions
- existing SQL tooling and schema migrations
- joins or reporting patterns that fit a relational model

!!! note
    App Engine scaling can multiply database connections quickly.
    Size your pool for horizontal scale, not just one instance.


## Failure Modes to Watch

- Knex or `pg` pools sized for a single instance can exhaust Cloud SQL connections once App Engine scales out horizontally.
- The Unix socket path being wrong for the instance connection name, which produces connection errors even though the database itself is healthy.
- IAM database authentication tokens expiring because the Node.js process reuses them longer than the client or pool was designed for.
- Pool creation at startup hiding slow database reachability problems until the service is under load or during cold starts.

## Validation Steps

- Verify one live query through the deployed service and confirm the instance connection name resolves to the expected `/cloudsql/...` socket path.
- Load test with realistic concurrency so the configured Node.js pool size can be checked against Cloud SQL connection limits.
- If you use IAM DB auth, force token renewal during the test window and confirm new queries succeed after the old token lifetime passes.
- Review logs for connection acquisition time, query latency, and startup behavior so socket or auth issues are visible before production traffic grows.


## Design Notes

- Size Node.js connection pools for total fleet scale, not just one warm instance, and document the expected maximum connections clearly.
- Keep socket path, database name, and auth mode explicit so switching between password auth and IAM DB auth does not become hidden magic.
- Separate connection creation from request handlers, but avoid eager startup work that blocks healthy instances from coming online.
- Instrument pool wait time and query latency so Cloud SQL pressure is visible before it becomes an outage.

## See Also

- [Secret Manager](./secret-manager.md)
- [VPC Connector](./vpc-connector.md)
- [03 Configuration](../03-configuration.md)

## Sources

- [Connecting to Cloud SQL from App Engine](https://cloud.google.com/sql/docs/mysql/connect-app-engine-standard)
- [App Engine Node.js runtime](https://cloud.google.com/appengine/docs/standard/nodejs/runtime)
