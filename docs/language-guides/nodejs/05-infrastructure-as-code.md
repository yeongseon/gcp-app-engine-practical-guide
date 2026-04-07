# Infrastructure as Code with Terraform

This page shows how to deploy a Node.js App Engine Standard version with Terraform using `google_app_engine_standard_app_version`.

The main idea is to make version packaging, deployment metadata, and service settings repeatable instead of relying on ad hoc CLI uploads.

## Deployment Model

```mermaid
flowchart LR
A[Source bundle] --> B[Cloud Storage object]
B --> C[Terraform]
C --> D[google_app_engine_standard_app_version]
D --> E[App Engine service version]
```

## Terraform Example

```hcl
terraform {
required_providers {
google = {
source  = "hashicorp/google"
version = "~> 5.0"
}
}
}

provider "google" {
project = var.project_id
region  = var.region
}

resource "google_storage_bucket" "source" {
name                        = "${var.project_id}-gae-source"
location                    = var.region
uniform_bucket_level_access = true
}

resource "google_storage_bucket_object" "bundle" {
name   = "nodejs-${var.version_id}.zip"
bucket = google_storage_bucket.source.name
source = var.source_archive
}

resource "google_app_engine_standard_app_version" "nodejs" {
version_id = var.version_id
service    = var.service_name
runtime    = "nodejs22"

entrypoint {
shell = "npm start"
}

deployment {
zip {
source_url = "https://storage.googleapis.com/${google_storage_bucket.source.name}/${google_storage_bucket_object.bundle.name}"
}
}

env_variables = {
NODE_ENV  = "production"
LOG_LEVEL = "info"
}

automatic_scaling {
min_idle_instances = 1
max_idle_instances = 2
min_pending_latency = "30ms"
max_pending_latency = "60ms"
}

noop_on_destroy = true
}
```

## Variables File

```hcl
variable "project_id" {
type = string
}

variable "region" {
type = string
}

variable "service_name" {
type = string
}

variable "version_id" {
type = string
}

variable "source_archive" {
type = string
}
```

## Application Code Expectations

The deployed source bundle still needs a standard Express app shape:

```javascript
app.get('/terraform', (req, res) => {
res.json({
service: process.env.GAE_SERVICE,
version: process.env.GAE_VERSION,
deployedBy: 'terraform'
});
});
```

Terraform manages the deployment resource, but your Node.js runtime contract remains exactly the same.

## Packaging Flow

1. Build or prepare the source directory.
2. Create a zip archive.
3. Upload the archive through Terraform.
4. Create a new App Engine version resource.
5. Promote traffic separately if that is part of your rollout policy.

## Why Teams Use IaC Here

- repeatable runtime configuration
- reviewed changes to environment variables and scaling
- consistent service naming across environments
- integration with CI/CD approval workflows

## Cautions

| Topic | Guidance |
|---|---|
| App Engine application creation | Treat the application resource as long-lived and regional |
| Version churn | Every change can create a new version, so define cleanup policy |
| Promotion strategy | Separate deployment from traffic promotion when release risk matters |
| Source bundles | Keep them deterministic and traceable to a commit SHA |

!!! note
    Terraform is strongest when it manages the deployment contract and the surrounding resources.
    Keep application build steps deterministic before Terraform consumes the archive.

## See Also

- [02 First Deploy](./02-first-deploy.md)
- [03 Configuration](./03-configuration.md)
- [06 CI/CD](./06-ci-cd.md)
- [Cloud SQL Recipe](./recipes/cloud-sql.md)

## Sources

- [Terraform resource: google_app_engine_standard_app_version](https://cloud.google.com/appengine/docs/standard/using-cloud-sdk)
- [App Engine Admin API overview](https://cloud.google.com/appengine/docs/admin-api)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
