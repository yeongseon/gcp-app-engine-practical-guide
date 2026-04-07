# Java Recipe: Cloud SQL

Use Cloud SQL when the service needs transactional relational storage. On App Engine, the main design choices are connection transport, IAM/service account access, and connection pool sizing during scale events.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[JDBC and HikariCP]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud.sql:mysql-socket-factory-connector-j-8` or matching connector | Authenticated Cloud SQL connectivity from Java |
| `com.zaxxer:HikariCP` | Connection pooling sized for instance concurrency |
| JDBC driver for MySQL or PostgreSQL | Database protocol support |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
DataSource dataSource() {
HikariConfig config = new HikariConfig();
config.setJdbcUrl("jdbc:mysql:///appdb?cloudSqlInstance=project:region:instance&socketFactory=com.google.cloud.sql.mysql.SocketFactory");
config.setUsername(System.getenv("DB_USER"));
config.setPassword(secretManagerPassword());
config.setMaximumPoolSize(5);
return new HikariDataSource(config);
}
```

## Operational Checklist

- Keep pool sizes small enough that autoscaling does not exhaust database connections.
- Prefer Secret Manager for credentials instead of plain `app.yaml` values.
- If the instance is private-IP only, route through a VPC connector.
- Log startup connection failures with the instance connection name and service version.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- HikariCP `maximumPoolSize` values that look safe per instance but exhaust Cloud SQL connections after App Engine scales out.
- JDBC URLs that omit the Cloud SQL Java Connector socket factory or use the wrong instance connection name for the active Spring profile.
- IAM database authentication enabled in one Spring profile but not the production profile, causing login failures only after deployment.
- Startup probes that fail because Flyway or Liquibase blocks on Cloud SQL connection retries during cold start.

## Validation Steps

1. Deploy a version that logs the resolved Spring profile and confirms the Cloud SQL instance connection name during startup.
2. Open several concurrent requests and verify HikariCP pool metrics stay below the database connection cap for the scaled instance count.
3. Force one authentication failure by using a non-authorized principal or profile and confirm the exception clearly points to IAM DB auth versus network reachability.
4. Run one read and one write path after deployment and verify the service recovers cleanly from an intentional database restart or transient connection drop.


## Design Notes

- Keep Cloud SQL transport, credentials, and pool sizing in explicit Spring configuration classes rather than scattered `application-*.properties` overrides.
- Use separate Spring profiles for local TCP access and deployed socket-factory or IAM-auth access so production wiring stays obvious.
- Treat HikariCP sizing as part of capacity planning: instance autoscaling and database connection limits must be modeled together.
- Emit structured startup logs for database URL mode, profile, and pool size without exposing credentials.

## See Also

- [Java Recipes Index](./index.md)
- [Configuration](../03-configuration.md)
- [Secret Manager Recipe](./secret-manager.md)
- [VPC Connector Recipe](./vpc-connector.md)
- [Troubleshooting: Cloud SQL Connectivity](../../../troubleshooting/playbooks/networking/cloud-sql-connectivity.md)

## Sources

- [Connect from App Engine to Cloud SQL for Java](https://cloud.google.com/sql/docs/mysql/connect-app-engine-standard#java)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
