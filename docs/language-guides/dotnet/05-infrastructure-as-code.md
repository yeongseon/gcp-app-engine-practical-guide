# .NET Tutorial 5: Infrastructure as Code

Terraform is the cleanest way to provision the shared landing zone around an App Engine Flexible .NET service: APIs, App Engine application, network paths, service accounts, and backing managed services.

## Workflow Overview

```mermaid
flowchart LR
A[Terraform] --> B[Project services and App Engine application]
B --> C[Network and IAM resources]
C --> D[Managed backing services]
D --> E[CI/CD deploys versions]
```


## Recommended Ownership Split

Use Terraform for:

- project services and App Engine application creation
- service accounts and IAM
- Cloud SQL, Storage, Redis, Pub/Sub, and VPC connectors
- organization-wide or project-wide policy controls

Use CI/CD for:

- building the .NET artifact or Docker image
- deploying new `$VERSION_ID` values
- handling traffic promotion workflows



## Example Terraform Base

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

Add network and service resources gradually so dependency graphs stay understandable.



## Review Questions

- Are runtime permissions minimal?
- Does the network path for private services exist before deployment?
- Are secrets sourced securely instead of embedded in Terraform state without controls?
- Does the team understand whether app versions are Terraform-managed or pipeline-managed?



## Why This Matters More in Flexible

Flexible deployments typically have more network and runtime moving parts than Standard deployments. Clear IaC boundaries reduce the chance that a deployment failure becomes an infrastructure forensics exercise.

!!! note
    Favor boring repeatable infrastructure over clever one-off environment setup.
    Flexible services are easiest to operate when the container is the only thing changing between deployments.


## See Also

- [.NET Guide Index](./index.md)
- [CI/CD](./06-ci-cd.md)
- [VPC Connector Recipe](./recipes/vpc-connector.md)
- [Platform: Resource Relationships](../../platform/resource-relationships.md)
- [Best Practices: Networking](../../best-practices/networking.md)

## Sources

- [Terraform on Google Cloud](https://cloud.google.com/docs/terraform)
- [.NET Flexible runtime](https://cloud.google.com/appengine/docs/flexible/dotnet/runtime)
