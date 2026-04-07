# Java Tutorial 5: Infrastructure as Code

Use Terraform to manage App Engine prerequisites and shared platform resources, then decide deliberately whether application version deployment also belongs in Terraform or stays in CI/CD.

## Workflow Overview

```mermaid
flowchart LR
A[Terraform plan] --> B[App Engine application and shared services]
B --> C[Optional app version resources]
C --> D[Deploy artifact]
D --> E[Observe and promote]
```


## What Terraform Should Own

Terraform is strongest when it manages long-lived infrastructure and policy boundaries:

- enabled APIs
- App Engine application creation
- service accounts and IAM bindings
- VPC connectors
- Cloud SQL, Redis, Storage buckets, and Pub/Sub topics

Some teams also manage App Engine versions in Terraform. That can work, but it couples runtime deployment to infrastructure planning and state management.



## Example Resource Shape

```hcl
resource "google_project_service" "appengine" {
project = var.project_id
service = "appengine.googleapis.com"
}

resource "google_app_engine_application" "app" {
project     = var.project_id
location_id = var.region
}
```

Add per-service resources only after you are comfortable with the distinction between global App Engine application settings and service/version deployment behavior.



## State and Release Management Guidance

A practical split is:

- Terraform creates the landing zone.
- CI/CD builds and deploys new Java versions.
- Traffic changes remain an explicit operational step.

This keeps infrastructure drift and release cadence from fighting each other.



## Review Checklist

- APIs are enabled before dependent resources are created.
- IAM is least privilege.
- Runtime secrets are not embedded in Terraform variables unless securely sourced.
- App version deployment strategy is documented and consistent.

!!! tip
    If the artifact changes often but the platform rarely does, keep those workflows separate.
    App Engine versions are release artifacts; Terraform state is a platform contract.


## See Also

- [Java Guide Index](./index.md)
- [CI/CD](./06-ci-cd.md)
- [VPC Connector Recipe](./recipes/vpc-connector.md)
- [Platform: Resource Relationships](../../platform/resource-relationships.md)
- [Best Practices: Security](../../best-practices/security.md)

## Sources

- [Terraform on Google Cloud](https://cloud.google.com/docs/terraform)
- [App Engine documentation](https://cloud.google.com/appengine/docs)
