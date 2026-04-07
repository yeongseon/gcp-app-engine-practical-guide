# Troubleshooting

Use this section when App Engine behavior does not match the expected deployment, serving, scaling, or networking outcome. The fastest path to a fix is to narrow the blast radius to one service, one version, one time window, and one failure domain before changing anything.

```mermaid
flowchart LR
    A[User symptom] --> B[Identify affected service and version]
    B --> C[Collect deployment, request, and dependency evidence]
    C --> D[Test competing hypotheses]
    D --> E[Mitigate, rollback, or tune configuration]
```

## What This Section Covers

| Area | Purpose | Start Here |
|---|---|---|
| Core concepts | Build a stable troubleshooting frame | [Architecture Overview](./architecture-overview.md) |
| Fast triage | Move from symptom to next action | [Decision Tree](./decision-tree.md) |
| Evidence handling | Decide which logs, metrics, and metadata matter | [Evidence Map](./evidence-map.md) |
| Query library | Reusable Cloud Logging filters | [Cloud Logging Query Library](./cloud-logging/index.md) |
| Time-boxed response | First-response checklists | [First 10 Minutes](./first-10-minutes/index.md) |
| Deep remediation | Full hypothesis-driven playbooks | [Playbooks](./playbooks/index.md) |
| Hands-on practice | Reproduce and analyze incidents safely | [Lab Guides](./lab-guides/index.md) |
| Investigation method | Repeatable operating model | [Troubleshooting Method](./methodology/troubleshooting-method.md) |

## Guiding Principle

App Engine incidents usually look random at the edge and become structured once you answer four questions:

1. Which service is affected?
2. Which version introduced or isolated the symptom?
3. Did the symptom start after deploy, traffic split, scaling change, or backend change?
4. Is the failure in routing, instance startup, request execution, or dependency access?

## Troubleshooting Domains

```mermaid
flowchart TB
    A[Control plane] --> A1[Deploys, versions, traffic, audit events]
    B[Serving plane] --> B1[Requests, latency, health, warmup, instance lifecycle]
    C[Dependency plane] --> C1[Cloud SQL, Redis, external APIs, VPC]
    D[Operator evidence] --> D1[Logs, metrics, trace, version metadata]
```

| Domain | Typical symptom | Best first evidence |
|---|---|---|
| Control plane | deploy failed, wrong version serving, traffic split confusion | version list, traffic config, Cloud Audit Logs |
| Serving plane | 5xx spikes, restart loops, cold start latency | request logs, startup logs, health-check behavior |
| Dependency plane | timeouts, connection failures, 403 or 429 from backends | app logs, trace spans, dependency status |
| Network edge | custom domain TLS, ingress path mismatch, egress failures | domain mapping, DNS, VPC connector configuration |

## How to Use This Guide During an Incident

- Start with the narrowest failing path rather than the largest system description.
- Add both `resource.labels.module_id="$SERVICE_NAME"` and `resource.labels.version_id="$VERSION_ID"` to log searches as early as possible.
- Compare the failing version with the last known-good version before editing configuration.
- Prefer reversible mitigations first: traffic rollback, traffic reduction, or feature disablement.
- Keep timestamps in UTC when you correlate deploy events, errors, and scaling behavior.

## Symptom-to-Page Map

| Symptom | First page | Escalate to |
|---|---|---|
| Deploy does not complete | [Deployment Failures](./first-10-minutes/deployment-failures.md) | [Deploy Fails Playbook](./playbooks/deployment-availability/deploy-fails.md) |
| Users see 5xx | [5xx Errors](./first-10-minutes/5xx-errors.md) | [High Latency](./playbooks/performance/high-latency.md) or [Health Check Failure](./playbooks/deployment-availability/health-check-failure.md) |
| Slow requests or burst instability | [Scaling Issues](./first-10-minutes/scaling-issues.md) | [Scaling Bottleneck](./playbooks/performance/scaling-bottleneck.md) |
| Instance restart loop | [Decision Tree](./decision-tree.md) | [Instance Restart Loop](./playbooks/deployment-availability/instance-restart-loop.md) |
| Canary behaves differently | [Quick Diagnosis Cards](./quick-diagnosis-cards.md) | [Traffic Split Issues](./playbooks/deployment-availability/traffic-split-issues.md) |
| Custom domain or SSL breaks | [Quick Diagnosis Cards](./quick-diagnosis-cards.md) | [Custom Domain SSL](./playbooks/networking/custom-domain-ssl.md) |
| Private egress or backend access fails | [Evidence Map](./evidence-map.md) | [VPC Connector Issues](./playbooks/networking/vpc-connector-issues.md) |

## Fast Triage Commands

```bash
gcloud app services list --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=50
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=20 --format='table(timestamp,severity,resource.labels.version_id,textPayload)'
```

## Common Failure Patterns

- A deployment succeeded but the new version never became healthy enough to serve traffic.
- The version serves some requests but fails only under burst because warmup, concurrency, or dependency pools are undersized.
- Traffic was intentionally split, but operators inspected project-wide logs and misread unrelated errors as rollout regressions.
- A networking symptom is really identity or configuration drift hidden behind timeout messages.
- A custom domain symptom is caused by DNS visibility or certificate provisioning lag rather than App Engine itself.

!!! tip
    If you only remember one rule from this section, make every investigation version-aware before you make it environment-wide.

## Recommended Reading Order

1. [Architecture Overview](./architecture-overview.md)
2. [Mental Model](./mental-model.md)
3. [Decision Tree](./decision-tree.md)
4. [Cloud Logging Query Library](./cloud-logging/index.md)
5. Relevant [Playbook](./playbooks/index.md) and matching [Lab Guide](./lab-guides/index.md)

## See Also

- [Architecture Overview](./architecture-overview.md)
- [Decision Tree](./decision-tree.md)
- [Evidence Map](./evidence-map.md)
- [Quick Diagnosis Cards](./quick-diagnosis-cards.md)
- [Cloud Logging Query Library](./cloud-logging/index.md)
- [Troubleshooting Method](./methodology/troubleshooting-method.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
