# Recipe: Read Secrets from Secret Manager

Secret Manager is the preferred place for sensitive runtime configuration such as database passwords, API tokens, and signing secrets.
Do not place secrets in `app.yaml` or commit them into the repository.

## When This Recipe Fits

Use Secret Manager when your service needs:

- database passwords
- API credentials for external systems
- signing keys or webhook secrets
- rotation without code changes

## Secret Retrieval Flow

```mermaid
flowchart LR
A[App Engine service account] --> B[Secret Manager access]
B --> C[Secret version]
C --> D[Application startup or request path]
```

## Python Example

```python
from google.cloud import secretmanager

client = secretmanager.SecretManagerServiceClient()
name = "projects/$PROJECT_ID/secrets/db-password/versions/latest"


def read_secret() -> str:
    response = client.access_secret_version(name=name)
    return response.payload.data.decode("utf-8")
```

## IAM Guidance

The service account running the App Engine service should have only the minimum secret-access role required for the specific secret or secret set.
Avoid broad project-wide administrative roles for application identities.

## Operational Guidance

- grant `Secret Manager Secret Accessor` only to the service account that needs it
- cache secrets in memory when repeated fetches would add avoidable latency
- rotate secret versions without changing code paths that already use `latest`

## Typical Integration Points

| Secret type | Where it is used |
|---|---|
| database password | Cloud SQL connection setup |
| third-party token | outbound API client initialization |
| webhook secret | request signature verification |

## Validation Checklist

- the secret exists in `$PROJECT_ID`
- the App Engine service account can access the intended version
- logs do not reveal the secret value
- rotation plans are documented before production use

## Verification

```bash
gcloud secrets versions access latest --secret=db-password --project=$PROJECT_ID
```

## Common Failure Modes

- storing secrets in `env_variables` because it seems easier initially
- granting access to the default service account without review
- fetching the secret on every request rather than caching appropriately


## Failure Modes to Watch

- The app pins an old secret version and misses a rotation, even though a newer version is already enabled.
- Rotation changes the secret value format or semantics, but the application still assumes the previous contract.
- The App Engine service account lacks `Secret Manager Secret Accessor` on the specific secret or version it needs.
- Secret fetches happen on every request, turning Secret Manager availability or latency into a direct user-facing dependency.

## Validation Steps

1. Read the intended secret version from the running service and confirm the resource name matches the deployment design.
2. Verify the App Engine service account can access the secret while an unrelated identity cannot.
3. Rotate the secret in staging or switch versions to confirm the app handles version changes without logging secret contents.
4. Review startup and request logs to ensure secret retrieval failures are visible and that successful reads are cached appropriately.


## Design Notes

- Decide explicitly when to use `latest` versus a pinned version, because rotation safety and rollback behavior depend on that choice.
- Keep secret value format, ownership, and rotation procedure documented so application changes do not silently break consumers.
- Scope IAM at the secret level wherever practical instead of granting broad project-wide secret access.
- Cache secrets thoughtfully so latency stays low without making rotation impossible to adopt.

## See Also

- [Cloud SQL](./cloud-sql.md)
- [Configuration](../03-configuration.md)
- [Security Model](../../../platform/security-model.md)

## Sources

- [Secret Manager documentation](https://cloud.google.com/secret-manager/docs)
- [Access a secret version](https://cloud.google.com/secret-manager/docs/access-secret-version)
