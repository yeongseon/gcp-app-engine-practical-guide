# Deploy Python App Engine Versions with Terraform

Terraform helps standardize App Engine deployments by capturing the application resource, service identity, and version definition in code.
For Python on App Engine Standard, the main version resource is `google_app_engine_standard_app_version`.

## IaC Flow

```mermaid
flowchart LR
A[Terraform code] --> B[App Engine application]
A --> C[Standard app version]
C --> D[Service]
D --> E[Traffic management]
```

## Core Resources

| Resource | Purpose |
|---|---|
| `google_app_engine_application` | Creates the regional App Engine application |
| `google_app_engine_standard_app_version` | Defines a deployable standard-environment version |
| `google_storage_bucket_object` | Optional source artifact staging |

## Example Configuration

```hcl
resource "google_app_engine_application" "app" {
project     = var.project_id
location_id = var.region
}

resource "google_app_engine_standard_app_version" "python_api" {
project    = var.project_id
service    = var.service_name
version_id = var.version_id
runtime    = "python312"

entrypoint {
shell = "gunicorn --bind :$PORT main:app"
}

env_variables = {
APP_MODE = "production"
}

deployment {
zip {
source_url = var.source_url
}
}
}
```

## Design Notes

- The App Engine application resource is created once per project and region.
- Version resources are immutable release artifacts from Terraform's point of view.
- Source packaging must be planned explicitly, often through Cloud Build or CI-generated artifacts.
- Traffic migration is usually managed separately from version creation.

## Suggested Workflow

1. Create the App Engine application once.
2. Build a release artifact in CI.
3. Upload the artifact to Cloud Storage.
4. Apply Terraform to create a new App Engine version.
5. Promote traffic through an explicit operational step.

## Why This Separation Helps

```mermaid
flowchart TB
A[Build artifact] --> B[Terraform version resource]
B --> C[New App Engine version]
C --> D[Manual or automated traffic change]
```

Separating version creation from traffic promotion reduces rollback risk and lets teams inspect the new version before it serves production requests.

## Validation

```bash
terraform init
terraform plan
terraform apply
gcloud app versions list --project=$PROJECT_ID --service=$SERVICE_NAME
```

## Common IaC Mistakes

- Treating App Engine version deployment as if it mutates the existing version.
- Coupling build, deploy, and promote into one opaque Terraform action.
- Ignoring the one-time regional nature of `google_app_engine_application`.
- Embedding secrets directly in Terraform variables instead of using Secret Manager patterns.

## See Also

- [First Deploy](./02-first-deploy.md)
- [CI/CD](./06-ci-cd.md)
- [Services and Versions](../../platform/services-and-versions.md)

## Sources

- [Provision resources with Terraform](https://cloud.google.com/docs/terraform/resources)
- [Manage infrastructure as code with Terraform on Google Cloud](https://cloud.google.com/docs/terraform)
- [App Engine Admin API versions resource](https://cloud.google.com/appengine/docs/admin-api/reference/rest/v1/apps.services.versions)
