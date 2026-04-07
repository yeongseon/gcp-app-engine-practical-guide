# Playbook Catalog

Use these playbooks when the incident is already scoped enough for a full hypothesis-driven investigation and mitigation plan.

```mermaid
flowchart TD
    A[Symptom class] --> B[Deployment and availability]
    A --> C[Performance]
    A --> D[Networking]
```

## Deployment and Availability

| Playbook | Use when |
|---|---|
| [Deploy Fails](./deployment-availability/deploy-fails.md) | deploy does not complete or version never becomes healthy |
| [Instance Restart Loop](./deployment-availability/instance-restart-loop.md) | instances start and die repeatedly |
| [Health Check Failure](./deployment-availability/health-check-failure.md) | health-related requests fail or readiness never stabilizes |
| [Traffic Split Issues](./deployment-availability/traffic-split-issues.md) | canary or weighted routing behaves unexpectedly |
| [Version Rollback](./deployment-availability/version-rollback.md) | you need to return traffic to a stable version safely |
| [Warmup Request Timeout](./deployment-availability/warmup-request-timeout.md) | warmup behavior correlates with startup or burst latency |

## Performance

| Playbook | Use when |
|---|---|
| [High Latency](./performance/high-latency.md) | requests are slower than normal |
| [Memory Exhaustion](./performance/memory-exhaustion.md) | memory pressure causes slowdowns or restarts |
| [CPU Throttling](./performance/cpu-throttling.md) | compute-heavy handlers saturate the service |
| [Cold Start Latency](./performance/cold-start-latency.md) | idle-to-active or burst transitions produce long-tail latency |
| [Scaling Bottleneck](./performance/scaling-bottleneck.md) | the service cannot add healthy capacity quickly enough |

## Networking

| Playbook | Use when |
|---|---|
| [VPC Connector Issues](./networking/vpc-connector-issues.md) | private egress path is broken |
| [Custom Domain SSL](./networking/custom-domain-ssl.md) | hostname, TLS, or mapping behavior is wrong |
| [Firewall Rules](./networking/firewall-rules.md) | ingress or egress is blocked by access policy |
| [Egress Connectivity](./networking/egress-connectivity.md) | outbound network calls fail or time out |
| [Load Balancer Errors](./networking/load-balancer-errors.md) | an external front door produces gateway or routing errors |

## How to Choose

1. Use [First 10 Minutes](../first-10-minutes/index.md) when the incident is still being scoped.
2. Use [Quick Diagnosis Cards](../quick-diagnosis-cards.md) when you need one fast discriminator.
3. Use the matching [Lab Guide](../lab-guides/index.md) after remediation to practice the scenario and prevent recurrence.

## See Also

- [Troubleshooting Hub](../index.md)
- [Decision Tree](../decision-tree.md)
- [Cloud Logging Query Library](../cloud-logging/index.md)
- [Lab Guides](../lab-guides/index.md)

## Sources

- [cloud.google.com/appengine/docs/an-overview-of-app-engine](https://cloud.google.com/appengine/docs/an-overview-of-app-engine)
- [cloud.google.com/appengine/docs/the-appengine-environments](https://cloud.google.com/appengine/docs/the-appengine-environments)
- [cloud.google.com/appengine/docs/managing-services-and-versions](https://cloud.google.com/appengine/docs/managing-services-and-versions)
- [cloud.google.com/appengine/docs/standard/troubleshooting](https://cloud.google.com/appengine/docs/standard/troubleshooting)
- [cloud.google.com/appengine/docs/monitoring](https://cloud.google.com/appengine/docs/monitoring)
- [cloud.google.com/monitoring/docs](https://cloud.google.com/monitoring/docs)
- [cloud.google.com/trace/docs](https://cloud.google.com/trace/docs)
- [cloud.google.com/logging/docs](https://cloud.google.com/logging/docs)
