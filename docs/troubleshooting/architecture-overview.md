# Troubleshooting Architecture Overview

App Engine troubleshooting is fastest when you map the symptom to the layer that owns it: Google-managed edge, App Engine control plane, runtime instances, or dependencies behind the service.

## Scope

This page frames App Engine troubleshooting around failure domains instead of isolated error strings.

```mermaid
flowchart LR
    U[Client or upstream caller] --> D[Custom domain and Google Front End]
    D --> T[App Engine routing and traffic split]
    T --> S1[Service default / version stable]
    T --> S2[Service default / version canary]
    S1 --> I1[Instances]
    S2 --> I2[Instances]
    I1 --> A1[Application code]
    I2 --> A2[Application code]
    A1 --> DEP[Cloud SQL / Memorystore / External APIs / VPC]
    A2 --> DEP
    CP[App Engine control plane] --> V[Services and versions]
    CP --> AUD[Audit events]
    CP --> CFG[app.yaml and scaling config]
```

## Failure Domains and First Checks

| Domain | Typical signals | Blast radius | First check |
|---|---|---|---|
| Edge and DNS | wrong certificate, hostname not resolving, wrong service response | all users of one hostname | domain mapping, DNS, certificate state |
| Traffic control | wrong version serving, canary-only errors | one service or weighted subset | service traffic split, version list, deployment history |
| Runtime startup | restart loop, startup timeout, warmup failure | one version or all versions of one service | startup logs, health checks, app entrypoint |
| Request execution | 5xx, latency, memory pressure, CPU saturation | one or more instances | request logs, trace, scaling metrics |
| Dependency access | backend timeout, connection refused, 403, DNS failure | often path-specific | VPC connector, IAM, backend health |
| Operator change | issue starts after deploy or config change | depends on scope of change | Cloud Audit Logs, version metadata, config diff |

## Control Plane vs Serving Plane

```mermaid
flowchart TB
    A[Control plane questions] --> A1[Did deploy complete?]
    A --> A2[Which version has traffic?]
    A --> A3[Did traffic or config change?]
    B[Serving plane questions] --> B1[Can instances start?]
    B --> B2[Can requests complete?]
    B --> B3[Can backends be reached?]
```

- Control-plane success does not prove serving-plane health.
- A new version can exist and even receive some traffic while still failing health checks or specific routes.
- Rollback in App Engine is usually traffic redirection to a known-good version, not a destructive platform undo operation.

## Evidence Pipeline

| Question | Best evidence | Why it matters |
|---|---|---|
| Did the incident start at deploy time? | audit log for version creation and traffic updates | separates deploy-caused change from unrelated background noise |
| Is the symptom isolated to one version? | version-scoped request and application logs | reduces the blast radius immediately |
| Is the symptom tied to startup or serving? | startup logs, warmup logs, request logs | changes the next troubleshooting branch |
| Is scaling involved? | instance count, latency, warmup frequency | shows whether the platform is under-provisioned or just unhealthy |
| Is a backend involved? | trace spans, timeout logs, dependency status | avoids blaming App Engine for backend outages |

## Runtime Paths That Commonly Break

```mermaid
sequenceDiagram
    participant User as User
    participant Edge as Google Front End
    participant Router as App Engine router
    participant App as Instance
    participant Dep as Backend dependency
    User->>Edge: HTTPS request
    Edge->>Router: Hostname and path resolution
    Router->>App: Version-selected request
    App->>Dep: Optional database, cache, or API call
    Dep-->>App: Success or timeout
    App-->>User: Response or 5xx
```

The highest-friction transitions are usually:

- from deploy completion to first healthy request
- from stable traffic to mixed-version traffic during canaries
- from instance startup to first dependency call
- from public ingress to private egress over Serverless VPC Access

## Ownership Boundaries

| Area | Primary owner | Escalate when |
|---|---|---|
| Code, startup command, dependency versions | application team | the issue reproduces only on the new version |
| `app.yaml`, scaling, warmup, health settings | platform owner | instances never become steady under expected load |
| VPC, DNS, certificate, firewall, connector | network or platform owner | route resolution or backend access is blocked |
| Google-managed service behavior | shared with Google Cloud support | evidence is collected and managed surfaces still behave unexpectedly |

## Common Misdiagnosis Patterns

- Treating a project-wide error spike as one-service regression before filtering by `module_id`.
- Reading old errors from previous versions and assuming they belong to the current rollout.
- Blaming App Engine networking before checking service account access or backend ACLs.
- Investigating application code before confirming whether the new version ever became healthy.
- Confusing traffic split configuration with DNS or custom-domain mapping changes.

## Diagnosis Order That Reduces Rework

1. Confirm the affected service, version, and time window.
2. Determine whether the incident is edge, traffic, runtime, or dependency focused.
3. Compare the failing version with the last known-good version.
4. Choose one hypothesis per evidence source instead of reading all logs at once.
5. Apply the lowest-risk mitigation that shrinks user impact.

## See Also

- [Troubleshooting Hub](./index.md)
- [Decision Tree](./decision-tree.md)
- [Mental Model](./mental-model.md)
- [Evidence Map](./evidence-map.md)
- [Log Sources Map](./methodology/log-sources-map.md)
- [Playbooks](./playbooks/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
