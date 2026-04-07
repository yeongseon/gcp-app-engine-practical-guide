# Quick Diagnosis Cards

Use these cards when you need a rapid next action for a common App Engine incident category.

```mermaid
flowchart TB
    A[Symptom card] --> B[First discriminator]
    B --> C[Evidence source]
    C --> D[Likely next page]
```

## Card: Deploy Failed

| Field | Guidance |
|---|---|
| Ask first | Did version creation fail, or did the version fail after creation? |
| First evidence | deploy output, version list, audit logs |
| Most common causes | invalid config, startup failure, permission issues, health instability |
| Next page | [Deploy Fails](./playbooks/deployment-availability/deploy-fails.md) |

## Card: 5xx Errors

| Field | Guidance |
|---|---|
| Ask first | Are all versions affected or only the newest one? |
| First evidence | version-scoped request logs, error logs, trace |
| Most common causes | startup regressions, backend timeouts, memory or CPU pressure |
| Next page | [5xx Errors: First 10 Minutes](./first-10-minutes/5xx-errors.md) |

## Card: Scaling Pain

| Field | Guidance |
|---|---|
| Ask first | Is latency rising during traffic bursts or after idle periods? |
| First evidence | slow requests, warmup frequency, instance-count trend |
| Most common causes | insufficient warm capacity, autoscaling thresholds, slow startup |
| Next page | [Scaling Bottleneck](./playbooks/performance/scaling-bottleneck.md) |

## Card: Restart Loop

| Field | Guidance |
|---|---|
| Ask first | Does the instance fail before serving requests or after dependency initialization? |
| First evidence | startup logs, health checks, memory signals |
| Most common causes | bad entrypoint, missing secrets, dependency initialization timeout |
| Next page | [Instance Restart Loop](./playbooks/deployment-availability/instance-restart-loop.md) |

## Card: Canary Regression

| Field | Guidance |
|---|---|
| Ask first | How is traffic split and which population sees failures? |
| First evidence | service traffic config, version comparison logs, trace |
| Most common causes | version-specific config drift, sticky session assumptions, skewed traffic interpretation |
| Next page | [Traffic Split Issues](./playbooks/deployment-availability/traffic-split-issues.md) |

## Card: Custom Domain or TLS Issue

| Field | Guidance |
|---|---|
| Ask first | Is the default appspot URL healthy? |
| First evidence | domain mapping, certificate state, DNS visibility |
| Most common causes | DNS mismatch, certificate provisioning lag, wrong mapping target |
| Next page | [Custom Domain SSL](./playbooks/networking/custom-domain-ssl.md) |

## Card: Private Egress Failure

| Field | Guidance |
|---|---|
| Ask first | Does the path require Serverless VPC Access, and is the correct connector attached? |
| First evidence | connector config, egress mode, timeout logs |
| Most common causes | wrong connector region, missing route, backend ACL, wrong egress setting |
| Next page | [VPC Connector Issues](./playbooks/networking/vpc-connector-issues.md) |

## Rapid Command Set

```bash
gcloud app services list --project=$PROJECT_ID
gcloud app versions list --service=$SERVICE_NAME --project=$PROJECT_ID
gcloud app logs read --service=$SERVICE_NAME --version=$VERSION_ID --project=$PROJECT_ID --limit=50
gcloud app domain-mappings list --project=$PROJECT_ID
gcloud logging read 'resource.type="gae_app" AND resource.labels.module_id="$SERVICE_NAME"' --project=$PROJECT_ID --limit=25
```

## See Also

- [Troubleshooting Hub](./index.md)
- [Decision Tree](./decision-tree.md)
- [Evidence Map](./evidence-map.md)
- [First 10 Minutes](./first-10-minutes/index.md)
- [Playbooks](./playbooks/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/standard/mapping-custom-domains](https://cloud.google.com/appengine/docs/standard/mapping-custom-domains)
- [cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl](https://cloud.google.com/appengine/docs/standard/securing-custom-domains-with-ssl)
