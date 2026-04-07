# Networking

App Engine networking is a combination of Google-managed ingress, service-level routing behavior, optional private egress through Serverless VPC Access, and integration with external load balancing features such as custom domains, managed certificates, and Cloud CDN.

Teams often get into trouble when they treat App Engine networking as either completely abstracted away or fully VM-like. It is neither.

## Networking Overview

```mermaid
flowchart LR
    A[Internet or internal clients] --> B[Google front end or load balancer]
    B --> C[App Engine service and version routing]
    C --> D[App instance]
    D --> E{Outbound path}
    E -->|Public egress| F[Google-managed internet path]
    E -->|Private egress| G[Serverless VPC Access connector]
    G --> H[VPC resources]
```

## Ingress Controls

Ingress settings let you control how traffic can reach an App Engine service.

The major design goal is to decide whether a service should be reachable:

- from anywhere on the internet
- only through Google Cloud load-balancing paths
- only from internal or tightly controlled paths

Ingress restrictions are especially important for:

- admin services
- internal APIs
- applications protected behind Identity-Aware Proxy

## App Engine Firewall Rules

App Engine firewall rules provide application-level request filtering for incoming traffic.

They are useful when you want to:

- allow or deny traffic from specific IP ranges
- add coarse ingress filtering before requests hit the app
- protect operator-only paths in combination with stronger identity controls

Firewall rules should not be your only security control. They work best as one layer in a broader design that also includes ingress settings, IAM, and IAP where appropriate.

## Egress Paths and VPC Access

By default, App Engine services can access external services through managed egress paths. When a service needs private connectivity into a VPC network, use Serverless VPC Access.

A VPC connector is typically needed for:

- private IP access to Cloud SQL
- reaching internal IP services in a VPC
- controlled egress into private backend systems

```mermaid
flowchart TB
    A[App Engine service] --> B[Serverless VPC Access connector]
    B --> C[VPC network]
    C --> D[Cloud SQL private IP]
    C --> E[Internal API]
    C --> F[Memorystore or other private service]
```

## VPC Firewall Rules and Backend Reachability

Once traffic enters your VPC through a connector, VPC firewall rules still matter for the destination resources.

Important distinction:

- App Engine firewall rules govern incoming requests to App Engine.
- VPC firewall rules govern traffic within the VPC to backend resources.

Confusing these is a common root cause of connectivity failures.

## Custom Domains and SSL/TLS

App Engine can serve traffic through default service hostnames and custom domains.

Typical production design includes:

- domain mapping to the intended service path
- managed certificate provisioning where supported
- HTTPS as the normal entry path

Use custom domains when you need:

- user-facing branded endpoints
- cleaner separation of services by hostnames
- integration with external load-balancing features

## Cloud CDN and External Load Balancing

Cloud CDN is generally introduced by putting an external HTTP(S) load-balancing layer in front of the application path, not by expecting App Engine alone to provide CDN semantics.

That pattern is useful for:

- static or cacheable content acceleration
- TLS policy centralization
- advanced edge routing patterns

It also increases architecture complexity, so use it because you need edge capabilities, not just because it sounds more “production-like.”

## Dispatch Rules and Service Routing

Networking in App Engine also includes request routing rules inside the application.

Dispatch rules can route requests to different services based on hostnames or path patterns. This enables patterns such as:

- `/api/*` to API service
- `admin.example.com` to admin service
- separate service boundaries for back-office paths

## Common Networking Designs

| Design goal | Typical App Engine pattern |
|---|---|
| Public website | public ingress, custom domain, HTTPS |
| Internal admin portal | restricted ingress plus IAP |
| API with private database | App Engine service plus VPC connector to private backend |
| Edge caching and advanced TLS | external load balancer plus Cloud CDN in front of service |

## Common Networking Mistakes

- exposing an internal-only admin surface publicly when IAP or restricted ingress should be used
- assuming VPC connector configuration alone grants access to private backends without firewall alignment
- forgetting that custom domains and traffic routing can change how requests resolve to services
- using broad public ingress when application intent is internal-only

## Networking Review Checklist

- Ingress mode matches application exposure requirements.
- App Engine firewall rules are intentional and documented.
- VPC connector usage is limited to services that need private egress.
- Backend VPC firewall rules allow only required traffic.
- Custom domain and TLS design are clear and tested.

!!! note
    App Engine networking decisions become much easier when you model ingress and egress separately.
    Most production mistakes come from blending those two concerns into one vague idea of “networking setup.”

## See Also

- [Request Lifecycle](./request-lifecycle.md)
- [Services and Versions](./services-and-versions.md)
- [Security Model](./security-model.md)
- [Best Practices: Networking](../best-practices/networking.md)
- [Best Practices: Security](../best-practices/security.md)

## Sources

- [Securing your App Engine app with firewall rules](https://cloud.google.com/appengine/docs/standard/creating-firewalls)
- [App Engine ingress controls](https://cloud.google.com/appengine/docs/standard/ingress-settings)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
- [Mapping custom domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [Cloud CDN overview](https://cloud.google.com/cdn/docs/overview)
