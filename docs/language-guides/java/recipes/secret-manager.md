# Java Recipe: Secret Manager

Secret Manager is the preferred way to load secrets at runtime without embedding them in source control, build artifacts, or plain environment files.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Secret Manager client]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `com.google.cloud:google-cloud-secretmanager` | Secret access API client |
| Spring configuration layer | Maps resolved secrets into application settings |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```java
SecretManagerServiceClient client = SecretManagerServiceClient.create();
SecretVersionName version = SecretVersionName.of(projectId, "db-password", "latest");
String password = client.accessSecretVersion(version).getPayload().getData().toStringUtf8();
```

## Operational Checklist

- Grant only `roles/secretmanager.secretAccessor` where needed.
- Cache stable secrets in memory if the application reads them frequently.
- Use explicit secret names per environment to avoid accidental cross-environment access.
- Log secret lookup failures without logging secret values.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- `spring-cloud-gcp-starter-secretmanager` added to the build but not actually wired into Spring property resolution at bootstrap time.
- Secrets referenced from `bootstrap.properties` or early configuration import paths that do not load in the same order as local development.
- Applications pinned to `latest` secret versions when a rollout needed an explicit version to avoid surprise config changes.
- Secret-backed properties that resolve during startup locally but fail in production because the runtime service account lacks accessor rights.

## Validation Steps

1. Start the service with Secret Manager-backed properties and confirm the expected Spring configuration keys resolve before beans that depend on them initialize.
2. Deploy one version pinned to a specific secret version and verify the application logs which logical secret names were loaded without printing values.
3. Rotate a non-critical secret or switch version intentionally and confirm the service behavior changes only where the documented versioning strategy allows.
4. Remove accessor permission in a test environment once and verify startup failure messages clearly identify the missing secret path.


## Design Notes

- Keep secret resolution in one place, whether via Spring Cloud GCP config import or explicit client access, so property precedence stays understandable.
- Use version pinning for high-risk credentials and reserve `latest` for secrets where controlled drift is acceptable.
- Document which properties must resolve during bootstrap versus normal bean initialization, because those phases fail differently.
- Prefer logical secret names and environment-specific mapping over hard-coded project paths scattered across configuration files.

## See Also

- [Java Recipes Index](./index.md)
- [Configuration](../03-configuration.md)
- [Cloud SQL Recipe](./cloud-sql.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Security](../../../best-practices/security.md)

## Sources

- [Secret Manager client libraries](https://cloud.google.com/secret-manager/docs/reference/libraries)
