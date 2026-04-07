# Security Operations

Security operations on App Engine are mostly about continuously validating access paths: who can reach the app, which identity the app runs as, and what network controls or policy layers sit in front of it.

The key operational levers are Identity-Aware Proxy, service account review, IAM policy, and firewall or ingress controls around exposed endpoints and dependencies.

## Security Operations Model

```mermaid
flowchart TB
    A[User or caller] --> B[IAP or public ingress]
    B --> C[App Engine service]
    C --> D[App Engine service account]
    D --> E[Google Cloud APIs and backends]
    F[Firewall and network policy] --> C
```

## Core Security Checks

| Area | Operational question |
|---|---|
| User access | Should this service be public, private, or IAP-protected? |
| Workload identity | Which service account is attached and what roles does it have? |
| Network exposure | Are ingress paths, firewall rules, and dispatch routes still intentional? |
| Secret handling | Are secrets coming from approved services rather than embedded config? |

## Identity-Aware Proxy Enforcement

IAP is valuable when a service should be reachable only by authenticated and authorized users rather than the general internet.

Use IAP when:

- protecting internal admin or back-office applications
- limiting access to diagnostics or operational dashboards
- enforcing identity-based access without embedding auth logic into every edge path

Operationally, review:

- whether the service should be behind IAP at all
- which identities or groups have access
- whether health or automation paths need a different design

## Service Account Auditing

The service account attached to an App Engine service is the workload identity. Operators should know what it can do.

Routine audit questions:

- Does the service account have only the roles the app needs?
- Is one shared highly privileged service account being reused unnecessarily?
- Are recent permission changes tied to real application requirements?
- Are audit logs showing denied permissions after a rollout?

```mermaid
flowchart LR
    A[Service account review] --> B[Check attached identity]
    B --> C[Review IAM roles]
    C --> D[Compare with application needs]
    D --> E[Remove excess privilege]
```

## Firewall and Network Controls

Depending on architecture, App Engine traffic may interact with VPC connectors, backend services, or restricted ingress paths.

Security operations should validate:

- public endpoints still need to be public
- firewall rules supporting dependent systems are still minimal
- VPC-connected services do not create unintended private reachability
- dispatch rules are not routing sensitive paths to the wrong service

## Logging and Detection

Security operations need observability too.

Useful signals include:

- sudden authentication or authorization failures
- denied API calls from the service account
- unexpected traffic to admin or internal paths
- configuration changes to IAP, IAM, or routing before incidents

## Change Management for Security Controls

Security regressions often happen during unrelated releases.

Before a release, confirm:

- service account identity is still correct
- IAP configuration still matches intended exposure
- no new environment variables introduce secrets in plain text
- routing changes do not expose internal-only handlers publicly

## Common Mistakes

- leaving internal tools public because “they are obscure URLs”
- using one broad service account for every service
- granting roles during an incident and never removing them
- storing secrets directly in `app.yaml`
- forgetting that dispatch or traffic changes can alter exposure patterns

!!! tip
    The fastest App Engine security review is to trace one request path end to end: who can reach it, which identity handles it, and which permissions that identity actually uses.

## Security Operations Checklist

- Public versus private exposure is intentional per service.
- IAP is enabled where human access should be gated.
- Service account roles are least-privilege and reviewed.
- Network and dispatch rules match the current architecture.
- Logging can reveal access failures and unexpected exposure changes.

## See Also

- [Environment Management](./environment-management.md)
- [Monitoring](./monitoring.md)
- [Platform: Security Model](../platform/security-model.md)
- [Best Practices: Security](../best-practices/security.md)
- [Reference: App Engine Diagnostics](../reference/app-engine-diagnostics.md)

## Sources

- [Securing App Engine](https://cloud.google.com/appengine/docs/standard/securing-your-app)
- [Identity-Aware Proxy documentation](https://cloud.google.com/iap/docs)
- [App Engine service accounts](https://cloud.google.com/appengine/docs/standard/configure-service-accounts)
- [Firewall rules in Google Cloud](https://cloud.google.com/firewall/docs)
