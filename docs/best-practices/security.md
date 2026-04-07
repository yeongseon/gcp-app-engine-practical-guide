# Security Best Practices

Secure App Engine design comes from layered controls, not one setting.

For most production workloads, the strongest pattern combines narrow service accounts, restricted ingress, Identity-Aware Proxy for internal apps, Secret Manager for secret handling, and HTTPS everywhere.

## Security Control Stack

```mermaid
flowchart TB
    A[User identity] --> B[IAP or public entry policy]
    B --> C[Ingress and firewall rules]
    C --> D[App Engine service]
    D --> E[Least-privilege service account]
    D --> F[Secret Manager]
    D --> G[Private backends over approved network paths]
```

## Use Identity-Aware Proxy for Internal Web Apps

If the application is for employees, operators, or partners rather than the open internet, prefer IAP instead of relying solely on application-level login logic.

IAP gives you:

- centralized identity enforcement before the request reaches the app
- stronger control over who can reach the service
- easier security review for internal admin surfaces

This is especially valuable for admin services, dashboards, and operational tools.

## Apply Least Privilege to Service Accounts

Every App Engine service should have only the permissions it actually needs.

Best-practice habits:

- avoid broad editor-like roles
- separate identities for materially different workloads
- review IAM during service design, not only after deployment
- remove unused permissions after architecture changes

## Store Secrets in Secret Manager

Never embed secrets in source code, repository files, or ad hoc runtime constants.

Use Secret Manager for:

- database credentials
- API keys
- third-party integration credentials
- signing keys or sensitive application configuration

This improves rotation, access review, and operational consistency.

## Enforce HTTPS as the Default

```mermaid
flowchart LR
    A[Client] --> B{HTTPS?}
    B -->|Yes| C[Serve request]
    B -->|No| D[Redirect or block according to edge design]
```

For public-facing services:

- use custom domains intentionally
- validate certificate and redirect behavior
- avoid mixed assumptions about public HTTP access

The exact enforcement shape may depend on how the service is exposed, but the security goal is simple: encrypted transport should be the normal case, not an optional enhancement.

## Restrict Ingress Early

Ingress settings should match application intent from the start.

Examples:

- public website: public ingress with tight backend permissions
- admin console: restricted ingress plus IAP
- internal API: internal path only, or load balancer plus identity control

Reducing exposure early is easier than pulling it back after clients and integrations depend on broad access.

## Combine Network and Identity Controls

Do not choose between identity and network controls. Use both where appropriate.

- identity decides who should access
- ingress decides how they can reach the service
- service accounts decide what the service can call outward

## Security Review Questions

1. Is this service public, internal, or operator-only?
2. Which principal can invoke it?
3. Which Google Cloud resources can it call?
4. Which secrets does it need, and from where?
5. Which private backends does it reach?

If any answer is vague, the security posture is not yet ready.

## Common Security Mistakes

- sharing one powerful service account across unrelated services
- exposing admin routes publicly while planning to protect them later
- storing secrets in code or CI variables without lifecycle management
- assuming private backend access alone makes the application secure

!!! warning
    Security debt on App Engine often starts as convenience: one broad identity, one public service, one quick secret in config.
    Those shortcuts are cheap to create and expensive to unwind.

## See Also

- [Platform: Security Model](../platform/security-model.md)
- [Platform: Networking](../platform/networking.md)
- [Best Practices: Networking](./networking.md)
- [Best Practices: Deployment](./deployment.md)
- [Best Practices: Production Baseline](./production-baseline.md)

## Sources

- [Identity-Aware Proxy](https://cloud.google.com/iap/docs)
- [Secret Manager](https://cloud.google.com/secret-manager/docs)
- [App Engine ingress settings](https://cloud.google.com/appengine/docs/standard/ingress-settings)
- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
