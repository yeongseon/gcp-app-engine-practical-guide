# .NET Recipe: Cloud SQL

Use Cloud SQL when the ASP.NET Core service needs relational storage with transactional semantics. On Flexible, pay close attention to network path, startup ordering, and connection pool sizing.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Npgsql data access]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Npgsql` | PostgreSQL driver for .NET |
| optional Cloud SQL connector or proxy pattern | Authenticated connectivity strategy |
| EF Core provider if used | ORM integration |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
var connectionString = builder.Configuration.GetConnectionString("AppDb");
builder.Services.AddNpgsqlDataSource(connectionString);
builder.Services.AddDbContext<AppDbContext>((sp, options) =>
options.UseNpgsql(connectionString));
```

## Operational Checklist

- Prefer Secret Manager or secure configuration sources for credentials.
- If the instance uses private IP, ensure the Flexible service has the right VPC route.
- Tune connection pool size for expected instance count and concurrency.
- Log connection failures with host or instance identity, never with credentials.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- `Npgsql` or `MySqlConnector` pools can exhaust connections if each request builds a new data source or `DbContext` outside normal ASP.NET Core DI patterns.
- Cloud SQL .NET connector configuration can fail only after deploy when instance connection name, IAM auth, or private IP settings do not match the App Engine network path.
- EF Core migrations run at startup can block readiness or crash the instance if the database user lacks schema change permissions.
- Long-lived idle connections may be dropped by the network path, surfacing as transient open or execute failures unless pool and retry settings are tuned deliberately.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm the app can open a database connection during startup without logging the raw connection string.
- Execute one read and one write path through the ASP.NET Core endpoint and verify the expected rows appear in Cloud SQL.
- If EF Core is used, run the migration path intentionally and confirm the deployed version reports success or fails with a clear migration-specific log entry.
- Load test enough concurrent requests to confirm pool sizing does not produce connection timeout spikes after the instance warms up.


## Design Notes

- Register a shared `NpgsqlDataSource` or equivalent provider object once and let ASP.NET Core DI manage `DbContext` lifetimes per request.
- Keep Cloud SQL connectivity details in configuration and secrets, while leaving provider selection and retry behavior explicit in `Program.cs`.
- Treat schema migration as a controlled deployment step or startup gate, not an implicit side effect hidden inside the first request.
- Log database host or instance identity, provider, and migration state so connection failures are diagnosable without exposing credentials.

## See Also

- [.NET Recipes Index](./index.md)
- [Secret Manager Recipe](./secret-manager.md)
- [VPC Connector Recipe](./vpc-connector.md)
- [Configuration](../03-configuration.md)
- [Troubleshooting: Cloud SQL Connectivity](../../../troubleshooting/playbooks/networking/cloud-sql-connectivity.md)

## Sources

- [Connect from App Engine Flexible to Cloud SQL](https://cloud.google.com/sql/docs/postgres/connect-app-engine-flexible)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
