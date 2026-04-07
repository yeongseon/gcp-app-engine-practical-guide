# Networking Best Practices

App Engine networking works best when ingress, egress, and backend exposure are designed separately and documented together.

This page focuses on practical production patterns: ingress restriction, Serverless VPC Access, firewall alignment, and private connectivity to backend services such as Cloud SQL.

## Recommended Networking Pattern

```mermaid
flowchart LR
    A[Client] --> B[Ingress-controlled App Engine service]
    B --> C{Need private backend access?}
    C -->|No| D[Public Google-managed egress]
    C -->|Yes| E[Serverless VPC Access connector]
    E --> F[VPC network]
    F --> G[Cloud SQL private IP or internal APIs]
```

## Core Principles

1. Restrict ingress to the narrowest mode that supports the workload.
2. Use a VPC connector only for services that actually need private network access.
3. Keep backend VPC firewall rules narrow and explicit.
4. Prefer private IP patterns for sensitive backend services when architecture supports them.

## Ingress Settings First

Before you touch VPC design, decide whether the service is:

- public
- internal and behind load balancing or IAP
- internal-only

This avoids a common mistake: building a secure egress path while leaving the frontend more exposed than intended.

## Use Serverless VPC Access Intentionally

Serverless VPC Access is powerful, but every connector adds architecture and operational surface area.

Use it when you need:

- Cloud SQL private IP access
- internal API access over private addressing
- controlled access to VPC-only services

Avoid attaching a connector just because “production should be on a VPC.” If the service only uses public Google APIs, a connector may add complexity without improving the design.

## Align App Engine and VPC Firewall Thinking

```mermaid
flowchart TB
    A[App Engine firewall rules] --> B[Protect inbound requests to App Engine]
    C[VPC firewall rules] --> D[Protect traffic inside VPC]
```

Treat these as different controls for different paths.

- App Engine firewall rules filter inbound requests to the app.
- VPC firewall rules protect backend resources once traffic is inside the VPC.

If a service cannot reach a private backend, the connector might be correct while the VPC firewall still blocks the destination.

## Cloud SQL Private IP Pattern

For production databases, private IP is usually the cleaner network posture when supported by the broader architecture.

Benefits:

- avoids public IP exposure for the database path
- keeps data-path design aligned with internal network policy
- works well with service-level least privilege and connector-based access

Checklist for this pattern:

- App Engine service configured for private egress path
- connector attached to the correct region and network design
- Cloud SQL reachable through private addressing
- IAM and database authentication reviewed separately from network reachability

## Custom Domains and TLS

Use custom domains and HTTPS intentionally, especially for public services.

Best-practice posture:

- domain ownership documented
- managed certificate path understood
- redirect behavior and edge routing tested
- public and internal services separated by hostname or access path where useful

## Cloud CDN Use Cases

Cloud CDN belongs in front of App Engine when you explicitly need edge caching and load-balancer features.

Good reasons:

- heavy cacheable content
- global edge performance optimization
- advanced TLS and edge routing requirements

Bad reason:

- adding it purely as a production signal with no clear benefit

## Networking Review Checklist

- Ingress mode matches intended exposure.
- Connectors exist only where private egress is required.
- VPC firewall rules are least-privilege for destination backends.
- Cloud SQL or other private services use private connectivity intentionally.
- Public hostnames and internal hostnames are clearly separated where risk justifies it.

## Common Networking Mistakes

- creating one connector for every service by default
- exposing internal tools publicly and relying only on app-layer authentication
- assuming a connector alone solves private connectivity without firewall review
- mixing public and operator traffic through the same surface when separate services would be cleaner

!!! note
    The best App Engine network design is usually the one with the fewest special paths needed to satisfy the real security and backend connectivity requirements.

## See Also

- [Platform: Networking](../platform/networking.md)
- [Platform: Security Model](../platform/security-model.md)
- [Best Practices: Security](./security.md)
- [Best Practices: Reliability](./reliability.md)
- [Best Practices: Common Anti-Patterns](./common-anti-patterns.md)

## Sources

- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [App Engine ingress settings](https://cloud.google.com/appengine/docs/standard/ingress-settings)
- [App Engine firewall rules](https://cloud.google.com/appengine/docs/standard/creating-firewalls)
- [Cloud SQL private IP](https://cloud.google.com/sql/docs/mysql/private-ip)
