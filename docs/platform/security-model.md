# Security Model

App Engine security is built from multiple layers: identity, ingress control, network reachability, encryption defaults, and externalized secret handling.

There is no single “App Engine security switch.” Strong security comes from combining the right controls at the right layer.

## Security Layers Overview

```mermaid
flowchart TB
    A[Client identity and access] --> B[Ingress controls and IAP]
    B --> C[App Engine service]
    C --> D[Service account identity]
    D --> E[Google APIs and private backends]
    C --> F[Secret Manager]
    C --> G[Cloud Logging and Monitoring]
```

## Service Accounts and Workload Identity

Every App Engine service version runs with a service identity that determines which Google Cloud resources it can call.

That makes service accounts one of the most important security design decisions.

Best practice is to:

- avoid broad default permissions
- grant only required roles
- separate identities for workloads with materially different risk profiles
- review permissions as part of deployment design, not after an incident

## Least Privilege in Practice

Least privilege on App Engine usually means answering three questions per service:

1. Which Google Cloud APIs does it need?
2. Which secrets does it need?
3. Which private backends does it need to reach?

If the answer is unclear, the service account is usually too broad.

## Identity-Aware Proxy

Identity-Aware Proxy is a strong choice for protecting internal or operator-facing web applications.

Use IAP when:

- the application should not be broadly public
- user identity should be enforced before requests reach the app
- browser-based operator access needs centralized identity control

IAP complements App Engine. It does not replace good service design, but it adds a strong front-door identity layer for appropriate workloads.

## Ingress Controls and Firewall Rules

```mermaid
flowchart LR
    A[Client] --> B{Ingress allowed?}
    B -->|No| C[Blocked]
    B -->|Yes| D{Firewall rule allows?}
    D -->|No| C
    D -->|Yes| E[Service receives request]
```

Use ingress settings to limit how requests can reach the service.
Use App Engine firewall rules to filter request sources.

Use both deliberately:

- ingress settings define the allowed entry path pattern
- firewall rules add source filtering at the application edge

## VPC and Private Resource Access

App Engine services often need access to internal resources such as Cloud SQL over private IP or internal APIs.

That usually involves:

- Serverless VPC Access connector
- backend VPC firewall policy
- careful route and exposure review

Security implications:

- private access should be scoped to services that truly need it
- backend firewall rules should remain narrow
- private reachability should not be confused with public ingress restriction

## Encryption Model

Google Cloud encrypts data at rest and in transit across many managed services by default. On App Engine, the practical security question is less about whether baseline encryption exists and more about whether you are exposing the application correctly and handling secrets safely.

That means focusing on:

- HTTPS for clients
- secure backend connections
- least-privilege identity
- secret externalization

## Secret Manager Integration

Secrets should not be embedded directly in source code or hard-coded in deployment artifacts.

Prefer Secret Manager when a service needs credentials or configuration values that must remain controlled and auditable.

Benefits:

- central lifecycle management
- IAM-based access control
- reduced secret sprawl in repositories and pipelines

## Logging and Security Operations

Cloud Logging and Cloud Audit Logs are important parts of the security model because they let you answer questions such as:

- who changed traffic or deployed a version
- which service account called a backend resource
- whether requests hit a protected service unexpectedly

Security design without logging and auditability is incomplete.

## Common Security Mistakes

- reusing one overly privileged service account for unrelated services
- exposing admin routes publicly and relying only on application logic for protection
- storing secrets directly in source or static config files
- assuming VPC connectivity automatically means secure design
- treating firewall rules as a substitute for identity-aware access control

## Security Review Checklist

- Each service has an intentionally scoped identity.
- Internal apps use IAP or equivalent front-door identity controls where appropriate.
- Ingress settings match intended exposure.
- Firewall rules are narrow and documented.
- Secrets come from Secret Manager or another approved managed path.
- Private backends are reached only through required network paths.

!!! warning
    The fastest way to create hidden security debt on App Engine is to keep shipping with a broad service identity and “fix permissions later.”
    By the time you revisit it, the service often depends on that overreach.

## See Also

- [Networking](./networking.md)
- [Services and Versions](./services-and-versions.md)
- [Resource Relationships](./resource-relationships.md)
- [Best Practices: Security](../best-practices/security.md)
- [Best Practices: Networking](../best-practices/networking.md)

## Sources

- [App Engine security overview](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
- [App Engine firewall rules](https://cloud.google.com/appengine/docs/standard/creating-firewalls)
- [App Engine ingress settings](https://cloud.google.com/appengine/docs/standard/ingress-settings)
- [Identity-Aware Proxy](https://cloud.google.com/iap/docs)
- [Secret Manager](https://cloud.google.com/secret-manager/docs)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
