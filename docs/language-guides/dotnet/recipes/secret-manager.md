# .NET Recipe: Secret Manager

Secret Manager is the safest default place to store passwords, API tokens, and signing keys used by an App Engine Flexible service.

## Integration Flow

```mermaid
flowchart LR
A[App Engine service] --> B[Secret Manager access]
B --> C[Google Cloud managed service]
C --> D[Operational validation]
```

## Packages and Building Blocks

| Package | Purpose |
|---|---|
| `Google.Cloud.SecretManager.V1` | Secret access client |
| custom configuration loader | Binds secret values into ASP.NET Core options |

## Configuration Pattern

1. Enable the target API in `$PROJECT_ID`.
2. Grant the App Engine runtime service account only the permissions required by this integration.
3. Put connection metadata in `app.yaml` environment variables or Secret Manager, not in source code.
4. Validate the dependency from a deployed version before shifting production traffic.

## Example

```csharp
SecretManagerServiceClient client = await SecretManagerServiceClient.CreateAsync();
var versionName = SecretVersionName.FromProjectSecretSecretVersion(projectId, "db-password", "latest");
var response = await client.AccessSecretVersionAsync(versionName);
string password = response.Payload.Data.ToStringUtf8();
```

## Operational Checklist

- Grant only the accessor role required for the specific secret set.
- Use explicit secret names per environment or service.
- Cache infrequently changing values to reduce startup chatter.
- Never log the secret payload.

!!! note
    Keep the integration boundary explicit. In App Engine, most production failures happen at startup configuration, IAM, or network egress boundaries rather than inside business logic.


## Failure Modes to Watch

- Recreating `SecretManagerServiceClient` throughout the app adds unnecessary startup and request overhead when one DI-managed client would suffice.
- `AddGoogleSecretManager` or a custom configuration provider can fail silently if secret names do not map cleanly to ASP.NET Core configuration keys.
- Using `latest` unintentionally can pick up a newly rotated secret version before dependent code is ready, while a missing alias breaks startup entirely.
- Secret access in constructors or options binding paths can make the whole app fail before logging is fully initialized.

## Validation Steps

- Deploy a fresh `$VERSION_ID` and confirm the service can resolve one known secret through `SecretManagerServiceClient` or the configuration provider.
- Verify the resolved secret value lands in the expected ASP.NET Core configuration key or options object without exposing the payload in logs.
- Test the configured version alias or version number deliberately so secret rotation behavior is understood before production cutover.
- Remove access to a noncritical secret in a test environment and confirm the application logs a clear startup or request-path failure instead of a vague null configuration error.


## Design Notes

- Register `SecretManagerServiceClient` once and encapsulate secret lookup behind options binding or a narrow application service.
- Make `AddGoogleSecretManager` mappings explicit so secret names, prefixes, and configuration sections are reviewable.
- Prefer stable version aliases or pinned versions where rollout control matters, and document when `latest` is acceptable.
- Separate startup-critical secrets from request-time secrets so one missing value does not make every endpoint unavailable unnecessarily.

## See Also

- [.NET Recipes Index](./index.md)
- [Cloud SQL Recipe](./cloud-sql.md)
- [Configuration](../03-configuration.md)
- [Platform: Security Model](../../../platform/security-model.md)
- [Best Practices: Security](../../../best-practices/security.md)

## Sources

- [Secret Manager client libraries](https://cloud.google.com/secret-manager/docs/reference/libraries)
