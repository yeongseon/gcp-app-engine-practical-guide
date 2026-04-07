# Resource Relationships

App Engine looks simple until you need to reason about how its resources relate during deployment, routing, scaling, and troubleshooting.

This page connects the major resources into one model so you can understand where changes take effect and where symptoms originate.

## Full Relationship Map

```mermaid
flowchart TB
    A[Google Cloud project] --> B[App Engine application]
    B --> C[Service]
    C --> D[Version]
    D --> E[Instances]
    B --> F[Firewall rules]
    B --> G[Domain mappings]
    B --> H[Dispatch rules]
    C --> I[Traffic policy]
    D --> J[Scaling configuration]
    D --> K[Service account identity]
    D --> L[VPC connector usage]
```

## The Hierarchy

At a high level, the hierarchy is:

1. **Project** contains the App Engine application resource.
2. **Application** contains one or more services.
3. **Service** contains one or more versions.
4. **Version** runs on one or more instances.

Everything else in App Engine either shapes how requests reach those resources or how those resources are allowed to operate.

## Application-Level Resources

Application-level resources affect multiple services or the entire application footprint.

Examples:

- firewall rules
- domain mappings
- dispatch rules
- region placement

These are easy to overlook because teams often focus only on `app.yaml`, but application-level settings can reshape request flow across the entire deployment.

## Service-Level Relationships

A service is both an architecture unit and a routing unit.

Service-level concerns typically include:

- which hostname or path patterns send requests there
- which versions currently exist
- how traffic is split between versions
- which scaling and security posture that workload should have

## Version-Level Relationships

Versions are where deployment identity becomes concrete.

A version is associated with:

- code and dependency snapshot
- effective runtime configuration from `app.yaml`
- scaling behavior
- service account identity in practice
- optional VPC connector use
- traffic percentage if promoted

This is why versions are the most useful unit for rollout and rollback conversations.

## Instance-Level Relationships

Instances are the running manifestation of a version.

They inherit or reflect:

- version configuration
- runtime environment choice
- scaling mode behavior
- health and replacement lifecycle

An incident that appears “instance-level” often actually comes from a version-level cause such as a bad dependency, startup regression, or misconfigured connector.

## Routing Relationships

```mermaid
flowchart LR
    A[Incoming request] --> B[Ingress settings and domain mapping]
    B --> C[Dispatch rules or default routing]
    C --> D[Target service]
    D --> E[Traffic split]
    E --> F[Target version]
    F --> G[Instance]
```

This routing chain is useful during troubleshooting because it shows where request behavior can diverge from expectation:

- wrong ingress exposure
- wrong domain mapping
- wrong service selection
- wrong version receiving traffic
- wrong instance behavior after version selection

## Security Relationships

Security controls operate at different layers.

| Control | Relationship point |
|---|---|
| IAM and service accounts | What the version can call outbound |
| App Engine firewall rules | Which inbound requests are allowed |
| Ingress settings | Which entry paths can reach the service |
| VPC connector | How the version reaches private resources |
| Secret Manager | How application secrets are externalized |

Seeing them in one table helps prevent a common mistake: expecting one security control to solve a problem that belongs to a different layer.

## Deployment Relationships

When you deploy, the change flow is typically:

1. new version created
2. version becomes available in a service
3. traffic optionally promoted or split
4. instances created or updated for that version
5. old versions retained or cleaned up later

That means a deployment may change version inventory without changing production traffic immediately.

## Resource Drift Risks

App Engine is managed, but drift can still happen in the broader system when:

- service boundaries are undocumented
- domain mappings or dispatch rules outgrow the original design
- stale versions accumulate
- firewall and ingress changes are made without architectural review

## How to Use This Model in Reviews

Use this page when reviewing any change involving:

- new service creation
- deployment strategy
- routing changes
- connector or backend access
- production incident analysis

Ask these questions:

- Which resource level is changing?
- Which resource levels are affected indirectly?
- Which level will the symptom appear at first?

!!! note
    Incidents often present at the instance level but originate at a different layer.
    A clean resource model helps you diagnose the actual cause instead of only the visible symptom.

## See Also

- [How App Engine Works](./how-app-engine-works.md)
- [Services and Versions](./services-and-versions.md)
- [Networking](./networking.md)
- [Security Model](./security-model.md)
- [Best Practices Index](../best-practices/index.md)

## Sources

- [App Engine overview](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [Managing services and versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [Serverless VPC Access](https://cloud.google.com/vpc/docs/serverless-vpc-access)
